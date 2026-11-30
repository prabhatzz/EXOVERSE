package com.exoverse.db;

import static com.exoverse.support.SchemaFixture.assertRejected;
import static com.exoverse.support.SchemaFixture.assertRejectedBy;
import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.SchemaFixture;
import com.exoverse.support.SchemaFixture.Base;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Database rules on topic_measurement (v0.3 section 23, pp.67-71; F3.1 final schema).
 * Each test names the constraint it expects MySQL to report, so a different failure cannot
 * make a test pass by accident.
 */
class MeasurementConstraintsTest {

    private static SchemaFixture db;

    @BeforeAll
    static void migrate() {
        db = SchemaFixture.migrated();
    }

    // ---- one current published primary -------------------------------------------------------

    @Test
    void secondCurrentPublishedPrimaryForTheSameTopicAndPropertyIsRejected() {
        Base base = db.base();
        db.measurement(base, "is_primary", true);
        assertRejectedBy("uk_tm_primary_guard", () -> db.measurement(base, "is_primary", true));
    }

    @Test
    void nonPrimaryPublishedRowsCoexistWithOnePrimary() {
        Base base = db.base();
        db.measurement(base, "is_primary", true);
        db.measurement(base);
        db.measurement(base);
        Integer rows = db.jdbc.queryForObject(
                "SELECT COUNT(*) FROM topic_measurement WHERE topic_id = ? AND property_id = ?",
                Integer.class, base.topicId(), base.propertyId());
        assertThat(rows).isEqualTo(3);
    }

    @Test
    void eachTopicAndPropertyPairMayHaveItsOwnPrimary() {
        Base first = db.base();
        long otherProperty = db.property("days");
        db.measurement(first, "is_primary", true);
        db.measurement(new Base(first.topicId(), otherProperty, first.sourceId()), "is_primary", true);
        Base otherTopic = new Base(db.topic(), first.propertyId(), first.sourceId());
        db.measurement(otherTopic, "is_primary", true);
    }

    @Test
    void aSupersededPrimaryMayGiveWayToANewPrimary() {
        Base base = db.base();
        long old = db.measurement(base, "is_primary", true);
        long replacement = db.measurement(base);

        db.jdbc.update("UPDATE topic_measurement SET is_primary = FALSE, superseded_by_id = ? WHERE id = ?",
                replacement, old);
        db.jdbc.update("UPDATE topic_measurement SET is_primary = TRUE WHERE id = ?", replacement);

        List<Map<String, Object>> primaries = db.jdbc.queryForList(
                "SELECT id FROM topic_measurement WHERE topic_id = ? AND property_id = ? AND is_primary",
                base.topicId(), base.propertyId());
        assertThat(primaries).hasSize(1);
    }

    @Test
    void aSupersededRowCannotStayPrimary() {
        Base base = db.base();
        long replacement = db.measurement(base);
        assertRejectedBy("ck_tm_primary_published",
                () -> db.measurement(base, "is_primary", true, "superseded_by_id", replacement));
    }

    @Test
    void draftAndRetiredRowsCannotBePrimary() {
        Base base = db.base();
        assertRejectedBy("ck_tm_primary_published", () -> db.measurement(base, "is_primary", true,
                "publication_status", "DRAFT", "verification_status", "UNVERIFIED", "published_at", null));
        assertRejectedBy("ck_tm_primary_published", () -> db.measurement(base, "is_primary", true,
                "publication_status", "RETIRED"));
    }

    @Test
    void primaryGuardIsOneOnlyForACurrentPublishedPrimary() {
        Base base = db.base();
        long primary = db.measurement(base, "is_primary", true);
        long alternate = db.measurement(base);
        assertThat(guard(primary)).isEqualTo(1);
        assertThat(guard(alternate)).isNull();
    }

    private Integer guard(long id) {
        return db.jdbc.queryForObject("SELECT primary_guard FROM topic_measurement WHERE id = ?",
                Integer.class, id);
    }

    // ---- value shape -------------------------------------------------------------------------

    @Test
    void aRowCannotHoldBothANumberAndText() {
        Base base = db.base();
        assertRejectedBy("ck_tm_value_exclusive", () -> db.measurement(base, "value_text", "about one",
                "publication_status", "DRAFT", "verification_status", "UNVERIFIED", "published_at", null));
    }

    @Test
    void aPublishedRowMustHaveExactlyOneValue() {
        Base base = db.base();
        assertRejectedBy("ck_tm_pub_one_value", () -> db.measurement(base, "value_number", null));
        // Both set on a published row violates two checks; MySQL may report either one first.
        assertRejected(() -> db.measurement(base, "value_text", "text"));
    }

    @Test
    void aPublishedTextValueWithoutAUnitIsAllowedButANumberNeedsOne() {
        Base base = db.base();
        db.measurement(base, "value_number", null, "value_text", "Hot Jupiter", "unit", null);
        assertRejectedBy("ck_tm_pub_unit", () -> db.measurement(base, "unit", null));
    }

    @Test
    void aPublishedRowMustBeVerified() {
        Base base = db.base();
        assertRejectedBy("ck_tm_published_verified",
                () -> db.measurement(base, "verification_status", "UNVERIFIED"));
        assertRejectedBy("ck_tm_published_verified",
                () -> db.measurement(base, "verification_status", "DISPUTED"));
    }

    @Test
    void anUnpublishedRowMayBeUnverified() {
        Base base = db.base();
        db.measurement(base, "verification_status", "UNVERIFIED", "publication_status", "DRAFT",
                "published_at", null);
    }

    @Test
    void aPublishedRowNeedsAPublicationTimestamp() {
        Base base = db.base();
        assertRejectedBy("ck_tm_pub_date", () -> db.measurement(base, "published_at", null));
    }

    // ---- uncertainty and limits --------------------------------------------------------------

    @Test
    void uncertaintiesCannotBeNegative() {
        Base base = db.base();
        assertRejectedBy("ck_tm_unc_plus_nonneg", () -> db.measurement(base, "uncertainty_plus", new BigDecimal("-0.1")));
        assertRejectedBy("ck_tm_unc_minus_nonneg", () -> db.measurement(base, "uncertainty_minus", new BigDecimal("-0.1")));
    }

    @Test
    void zeroAndPositiveUncertaintiesAreAllowed() {
        Base base = db.base();
        db.measurement(base, "uncertainty_plus", BigDecimal.ZERO, "uncertainty_minus", new BigDecimal("0.012"));
    }

    @Test
    void aLimitCarriesNoUncertainty() {
        Base base = db.base();
        assertRejectedBy("ck_tm_limit_no_uncertainty", () -> db.measurement(base, "limit_flag", "UPPER",
                "uncertainty_plus", new BigDecimal("0.1")));
        assertRejectedBy("ck_tm_limit_no_uncertainty", () -> db.measurement(base, "limit_flag", "LOWER",
                "uncertainty_minus", new BigDecimal("0.1")));
        db.measurement(base, "limit_flag", "UPPER");
        db.measurement(base, "limit_flag", "NONE", "uncertainty_plus", new BigDecimal("0.1"),
                "uncertainty_minus", new BigDecimal("0.2"));
    }

    // ---- hashes ------------------------------------------------------------------------------

    @Test
    void measurementHashMustBeUnique() {
        Base base = db.base();
        String hash = db.nextHash();
        db.measurement(base, "measurement_hash", hash);
        assertRejectedBy("uk_tm_hash", () -> db.measurement(base, "measurement_hash", hash));
    }

    @Test
    void measurementHashMustBeSixtyFourLowercaseHexCharacters() {
        Base base = db.base();
        assertRejectedBy("ck_tm_hash_hex", () -> db.measurement(base, "measurement_hash", "A".repeat(64)));
        assertRejectedBy("ck_tm_hash_hex", () -> db.measurement(base, "measurement_hash", "g".repeat(64)));
        assertRejected(() -> db.measurement(base, "measurement_hash", "a".repeat(63)));
    }

    @Test
    void rawChecksumIsOptionalButMustBeLowercaseHexWhenPresent() {
        Base base = db.base();
        db.measurement(base, "raw_sha256", null);
        db.measurement(base, "raw_sha256", "b717c41148591d9e4847161a1ac8ac0225071775b851b2ac4d5ab90629706ec5");
        assertRejectedBy("ck_tm_raw_sha_hex", () -> db.measurement(base, "raw_sha256", "B".repeat(64)));
    }

    // ---- defaults and missing values ---------------------------------------------------------

    @Test
    void omittedNumericColumnsStayNullAndNeverBecomeZero() {
        long id = db.minimalMeasurement(db.base());
        Map<String, Object> row = db.jdbc.queryForMap(
                "SELECT value_number, value_text, uncertainty_plus, uncertainty_minus, unit, original_value, "
                        + "original_unit FROM topic_measurement WHERE id = ?", id);
        assertThat(row.values()).containsOnlyNulls();
    }

    @Test
    void statusDefaultsAreTheSafeOnes() {
        long id = db.minimalMeasurement(db.base());
        Map<String, Object> row = db.jdbc.queryForMap(
                "SELECT limit_flag, verification_status, publication_status, is_primary "
                        + "FROM topic_measurement WHERE id = ?", id);
        assertThat(row.get("limit_flag")).isEqualTo("NONE");
        assertThat(row.get("verification_status")).isEqualTo("UNVERIFIED");
        assertThat(row.get("publication_status")).isEqualTo("DRAFT");
        assertThat(row.get("is_primary")).isEqualTo(false);
    }

    @Test
    void valueKindAndEvidenceLabelMustBeSetExplicitlyNeverDefaulted() {
        Base base = db.base();
        assertRejectedBy("ck_tm_evidence_required", () -> db.insert("topic_measurement",
                "topic_id", base.topicId(), "property_id", base.propertyId(), "source_id", base.sourceId(),
                "value_kind", "MEASURED", "measurement_hash", db.nextHash()));
        assertRejectedBy("ck_tm_value_kind_required", () -> db.insert("topic_measurement",
                "topic_id", base.topicId(), "property_id", base.propertyId(), "source_id", base.sourceId(),
                "evidence_label", "OBSERVED", "measurement_hash", db.nextHash()));
        assertRejectedBy("ck_tm_evidence_required", () -> db.measurement(base, "evidence_label", null));
        assertRejectedBy("ck_tm_value_kind_required", () -> db.measurement(base, "value_kind", null));
    }

    @Test
    void decimalColumnsKeepTheFixturePrecisionWithoutRounding() {
        Base base = db.base();
        long id = db.measurement(base, "value_number", new BigDecimal("6.09956479"),
                "uncertainty_plus", new BigDecimal("0.00000178"),
                "uncertainty_minus", new BigDecimal("0.00000034"));
        Map<String, Object> row = db.jdbc.queryForMap(
                "SELECT value_number, uncertainty_plus, uncertainty_minus FROM topic_measurement WHERE id = ?", id);
        assertThat((BigDecimal) row.get("value_number")).isEqualByComparingTo("6.09956479");
        assertThat((BigDecimal) row.get("uncertainty_plus")).isEqualByComparingTo("0.00000178");
        assertThat((BigDecimal) row.get("uncertainty_minus")).isEqualByComparingTo("0.00000034");
    }

    @Test
    void excessFractionalDigitsAreRoundedSilentlyByMySqlSoSeedsMustBeComparedExactly() {
        // DECIMAL(24,10) keeps ten fractional digits. A value with more is rounded without an
        // error, so a seed or importer must compare what it stored with what it meant to store.
        Base base = db.base();
        long id = db.measurement(base, "value_number", new BigDecimal("0.123456789012"));

        BigDecimal stored = db.jdbc.queryForObject("SELECT value_number FROM topic_measurement WHERE id = ?",
                BigDecimal.class, id);

        assertThat(stored).isEqualByComparingTo("0.1234567890");
        assertThat(stored).isNotEqualByComparingTo("0.123456789012");
    }

    @Test
    void knownLimitationADatabaseRowCanSupersedeItselfSoThePublishingServiceMustPreventIt() {
        // superseded_by_id <> id cannot be a CHECK (MySQL forbids CHECK on an AUTO_INCREMENT
        // column). This test pins that the database alone does not stop it.
        Base base = db.base();
        long id = db.measurement(base);

        db.jdbc.update("UPDATE topic_measurement SET superseded_by_id = id WHERE id = ?", id);

        assertThat(db.jdbc.queryForObject("SELECT superseded_by_id FROM topic_measurement WHERE id = ?",
                Long.class, id)).isEqualTo(id);
    }

    @Test
    void modelPredictedIsAcceptedByTheEnumButNothingForcesItsUse() {
        Base base = db.base();
        long id = db.measurement(base, "value_kind", "MODEL_PREDICTED");
        assertThat(db.jdbc.queryForObject("SELECT value_kind FROM topic_measurement WHERE id = ?",
                String.class, id)).isEqualTo("MODEL_PREDICTED");
    }

    // ---- references --------------------------------------------------------------------------

    @Test
    void referencedTopicPropertyAndSourceCannotBeDeleted() {
        Base base = db.base();
        db.measurement(base);
        assertRejectedBy("fk_tm_topic", () -> db.jdbc.update("DELETE FROM topic WHERE id = ?", base.topicId()));
        assertRejectedBy("fk_tm_property",
                () -> db.jdbc.update("DELETE FROM property_definition WHERE id = ?", base.propertyId()));
        assertRejectedBy("fk_tm_source", () -> db.jdbc.update("DELETE FROM source WHERE id = ?", base.sourceId()));
    }

    @Test
    void aMeasurementCannotReferenceAMissingOrDeletedSupersedingRow() {
        Base base = db.base();
        assertRejectedBy("fk_tm_superseded_by", () -> db.measurement(base, "superseded_by_id", 999_999_999L,
                "publication_status", "RETIRED"));
    }

    @Test
    void aSupersedingRowCannotBeDeleted() {
        Base base = db.base();
        long replacement = db.measurement(base);
        db.measurement(base, "publication_status", "RETIRED", "superseded_by_id", replacement);
        assertRejectedBy("fk_tm_superseded_by",
                () -> db.jdbc.update("DELETE FROM topic_measurement WHERE id = ?", replacement));
    }

    @Test
    void publishedAtAcceptsTheMillisecondPrecisionTheSeedNeeds() {
        Base base = db.base();
        long id = db.measurement(base, "retrieved_at", java.time.LocalDateTime.of(2026, 11, 27, 9, 38, 1, 67_000_000));
        Timestamp retrieved = db.jdbc.queryForObject(
                "SELECT retrieved_at FROM topic_measurement WHERE id = ?", Timestamp.class, id);
        assertThat(retrieved.toLocalDateTime().getNano()).isEqualTo(67_000_000);
    }
}
