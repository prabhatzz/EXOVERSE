package com.exoverse.topics.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.AbstractDatabaseTest;
import com.exoverse.support.SchemaFixture;
import com.exoverse.support.SchemaFixture.Base;
import com.exoverse.topics.domain.EvidenceLabel;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.PublicationStatus;
import com.exoverse.topics.domain.TopicMeasurement;
import com.exoverse.topics.domain.ValueKind;
import com.exoverse.topics.domain.ValueType;
import com.exoverse.topics.domain.VerificationStatus;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class TopicMeasurementRepositoryTest extends AbstractDatabaseTest {

    @Autowired
    private TopicMeasurementRepository measurements;

    private List<TopicMeasurement> current(Base base) {
        return measurements.findCurrentPublishedByTopicId(base.topicId());
    }

    @Test
    void returnsPublishedNonSupersededRowsOnly() {
        SchemaFixture db = db();
        Base base = db.base();
        long primary = db.measurement(base, "is_primary", true);
        long alternate = db.measurement(base);
        long replacement = db.measurement(base);
        db.measurement(base, "publication_status", "DRAFT", "verification_status", "UNVERIFIED", "published_at", null);
        db.measurement(base, "publication_status", "RETIRED");
        db.measurement(base, "superseded_by_id", replacement);

        List<TopicMeasurement> rows = current(base);

        assertThat(rows).extracting(TopicMeasurement::getId).containsExactlyInAnyOrder(primary, alternate, replacement);
        assertThat(rows).allSatisfy(row -> {
            assertThat(row.getPublicationStatus()).isEqualTo(PublicationStatus.PUBLISHED);
            assertThat(row.getVerificationStatus()).isEqualTo(VerificationStatus.VERIFIED);
        });
    }

    @Test
    void excludesRowsOfOtherTopics() {
        SchemaFixture db = db();
        Base mine = db.base();
        Base other = db.base();
        long own = db.measurement(mine);
        db.measurement(other);

        assertThat(current(mine)).extracting(TopicMeasurement::getId).containsExactly(own);
    }

    @Test
    void aTopicWithoutMeasurementsHasAnEmptyResult() {
        assertThat(current(db().base())).isEmpty();
    }

    @Test
    void mapsNumbersAndKeepsAbsentValuesNull() {
        SchemaFixture db = db();
        Base base = db.base();
        db.measurement(base, "value_number", new BigDecimal("6.09956479"), "unit", "days",
                "uncertainty_plus", new BigDecimal("0.00000178"), "uncertainty_minus", null,
                "original_value", "6.09956479", "original_unit", "days",
                "value_kind", "DERIVED", "evidence_label", "ESTABLISHED", "selection_note", "chosen by reviewer",
                "is_primary", true);

        TopicMeasurement row = current(base).get(0);

        assertThat(row.getValueNumber()).isEqualByComparingTo("6.09956479");
        assertThat(row.getValueText()).isNull();
        assertThat(row.getUnit()).isEqualTo("days");
        assertThat(row.getUncertaintyPlus()).isEqualByComparingTo("0.00000178");
        assertThat(row.getUncertaintyMinus()).isNull();
        assertThat(row.getOriginalValue()).isEqualTo("6.09956479");
        assertThat(row.getOriginalUnit()).isEqualTo("days");
        assertThat(row.getLimitFlag()).isEqualTo(LimitFlag.NONE);
        assertThat(row.getValueKind()).isEqualTo(ValueKind.DERIVED);
        assertThat(row.getEvidenceLabel()).isEqualTo(EvidenceLabel.ESTABLISHED);
        assertThat(row.isPrimary()).isTrue();
        assertThat(row.getSelectionNote()).isEqualTo("chosen by reviewer");
    }

    @Test
    void anUpperLimitHasNoUncertaintyAndAbsentValuesAreNotZero() {
        SchemaFixture db = db();
        Base base = db.base();
        db.measurement(base, "value_number", new BigDecimal("0.085"), "limit_flag", "UPPER",
                "uncertainty_plus", null, "uncertainty_minus", null, "is_primary", true);

        TopicMeasurement row = current(base).get(0);

        assertThat(row.getLimitFlag()).isEqualTo(LimitFlag.UPPER);
        assertThat(row.getUncertaintyPlus()).isNull();
        assertThat(row.getUncertaintyMinus()).isNull();
    }

    @Test
    void aTextValueKeepsItsNumberNull() {
        SchemaFixture db = db();
        Base base = db.base();
        db.measurement(base, "value_number", null, "value_text", "Mass", "unit", null, "is_primary", true);

        TopicMeasurement row = current(base).get(0);

        assertThat(row.getValueNumber()).isNull();
        assertThat(row.getValueText()).isEqualTo("Mass");
        assertThat(row.getUnit()).isNull();
    }

    @Test
    void loadsThePropertyDefinitionAndTheSource() {
        SchemaFixture db = db();
        Base base = db.base();
        db.jdbc.update("UPDATE property_definition SET label = ?, canonical_unit = ?, description = ? WHERE id = ?",
                "Planet radius", "Earth radii", "Radius from centre to surface", base.propertyId());
        db.jdbc.update("UPDATE source SET reference_label = ?, doi = ? WHERE id = ?",
                "Agol et al. 2021", "10.3847/psj/abd022", base.sourceId());
        db.measurement(base, "is_primary", true);

        TopicMeasurement row = current(base).get(0);

        assertThat(row.getProperty().getLabel()).isEqualTo("Planet radius");
        assertThat(row.getProperty().getCanonicalUnit()).isEqualTo("Earth radii");
        assertThat(row.getProperty().getValueType()).isEqualTo(ValueType.NUMBER);
        assertThat(row.getProperty().getKey()).startsWith("property_");
        assertThat(row.getSource().getReferenceLabel()).isEqualTo("Agol et al. 2021");
        assertThat(row.getSource().getDoi()).isEqualTo("10.3847/psj/abd022");
    }

    @Test
    void primaryGuardIsReadFromTheDatabaseNotComputedInJava() {
        SchemaFixture db = db();
        Base base = db.base();
        db.measurement(base, "is_primary", true);
        db.measurement(base);

        List<TopicMeasurement> rows = current(base);

        assertThat(rows).filteredOn(TopicMeasurement::isPrimary).extracting(TopicMeasurement::getPrimaryGuard)
                .containsExactly((byte) 1);
        assertThat(rows).filteredOn(row -> !row.isPrimary()).extracting(TopicMeasurement::getPrimaryGuard)
                .containsOnlyNulls();
    }

    @Test
    void ordersByPropertyDisplayOrderThenPropertyThenId() {
        SchemaFixture db = db();
        Base base = db.base();
        long late = db.insert("property_definition", "property_key", db.unique("late").replace('-', '_'),
                "label", "Late", "canonical_unit", "u", "display_order", 20);
        long early = db.insert("property_definition", "property_key", db.unique("early").replace('-', '_'),
                "label", "Early", "canonical_unit", "u", "display_order", 10);
        db.jdbc.update("UPDATE property_definition SET display_order = 30 WHERE id = ?", base.propertyId());
        long onLate = db.measurement(new Base(base.topicId(), late, base.sourceId()));
        long onEarly = db.measurement(new Base(base.topicId(), early, base.sourceId()));
        long onBase = db.measurement(base);

        assertThat(current(base)).extracting(TopicMeasurement::getId).containsExactly(onEarly, onLate, onBase);
    }

    @Test
    void loadingManyPropertiesAndSourcesUsesASingleStatement() {
        SchemaFixture db = db();
        Base base = db.base();
        for (int i = 0; i < 5; i++) {
            long property = db.property("u");
            for (int j = 0; j < 3; j++) {
                db.measurement(new Base(base.topicId(), property, db.source()));
            }
        }
        statistics().clear();

        List<TopicMeasurement> rows = current(base);
        rows.forEach(row -> {
            assertThat(row.getProperty().getLabel()).isNotNull();
            assertThat(row.getSource().getTitle()).isNotNull();
        });

        assertThat(rows).hasSize(15);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(1);
    }
}
