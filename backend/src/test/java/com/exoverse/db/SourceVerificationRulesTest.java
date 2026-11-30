package com.exoverse.db;

import static com.exoverse.support.SchemaFixture.assertRejectedBy;
import static com.exoverse.support.SeedInvariants.PUBLISHED_MEASUREMENT_NOT_VERIFIED;
import static com.exoverse.support.SeedInvariants.PUBLISHED_MEASUREMENT_SOURCE_NOT_VERIFIED;
import static com.exoverse.support.SeedInvariants.PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED;
import static com.exoverse.support.SeedInvariants.PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED;
import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.AbstractDatabaseTest;
import com.exoverse.support.SchemaFixture;
import com.exoverse.support.SchemaFixture.Base;
import com.exoverse.support.SeedInvariants;
import org.junit.jupiter.api.Test;

/**
 * F3.1 source-verification rules, settled for the seed (the GET API does not filter by
 * verification status; M5's publishing service enforces the same rules before publishing):
 *
 * <ol>
 *   <li>every PUBLISHED measurement is VERIFIED;
 *   <li>the source of every PUBLISHED measurement is VERIFIED;
 *   <li>every source listed on a PUBLISHED topic is VERIFIED.
 * </ol>
 *
 * <p>A fourth rule covers the other place a source is shown publicly: every source cited by a
 * discovery event on a PUBLISHED topic is VERIFIED.
 *
 * <p>The scratch-database tests prove {@link SeedInvariants} detects each violation, for both
 * UNVERIFIED and DISPUTED sources, and that DRAFT and RETIRED records are out of scope. The last
 * test applies the same rules to the application database as migrated, so it fails the moment a
 * seed migration (V2) breaks one.
 */
class SourceVerificationRulesTest extends AbstractDatabaseTest {

    private static long source(SchemaFixture db, String verification) {
        return db.insert("source", "reference_label", "Author et al. 2020", "title", "A paper",
                "source_type", "JOURNAL_ARTICLE", "doi", "10.1000/" + db.unique("v"),
                "verification_status", verification);
    }

    // ---- the checks detect violations --------------------------------------------------------

    @Test
    void aFullyVerifiedPublishedTopicHasNoViolations() {
        SchemaFixture db = SchemaFixture.migrated();
        long category = db.category();
        long topic = db.topic(db.unique("clean"), category, "PUBLISHED");
        long source = source(db, "VERIFIED");
        db.insert("topic_source", "topic_id", topic, "source_id", source);
        db.measurement(new Base(topic, db.property("Earth radii"), source), "is_primary", true);

        assertThat(SeedInvariants.violations(db.jdbc)).isEmpty();
    }

    @Test
    void aPublishedMeasurementWhoseSourceIsNotVerifiedIsReported() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("bad-measurement-source"), db.category(), "PUBLISHED");
        db.measurement(new Base(topic, db.property("Earth radii"), source(db, "UNVERIFIED")));

        assertThat(SeedInvariants.violations(db.jdbc)).containsOnlyKeys(PUBLISHED_MEASUREMENT_SOURCE_NOT_VERIFIED);
        assertThat(SeedInvariants.violations(db.jdbc).get(PUBLISHED_MEASUREMENT_SOURCE_NOT_VERIFIED).get(0))
                .contains("bad-measurement-source");
    }

    @Test
    void aDisputedSourceBehindAPublishedMeasurementIsAlsoReported() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("disputed-source"), db.category(), "PUBLISHED");
        db.measurement(new Base(topic, db.property("Earth radii"), source(db, "DISPUTED")));

        assertThat(SeedInvariants.violations(db.jdbc)).containsOnlyKeys(PUBLISHED_MEASUREMENT_SOURCE_NOT_VERIFIED);
    }

    @Test
    void aSourceListedOnAPublishedTopicMustBeVerified() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("bad-listed-source"), db.category(), "PUBLISHED");
        db.insert("topic_source", "topic_id", topic, "source_id", source(db, "UNVERIFIED"));

        assertThat(SeedInvariants.violations(db.jdbc)).containsOnlyKeys(PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED);
        assertThat(SeedInvariants.violations(db.jdbc).get(PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED).get(0))
                .contains("bad-listed-source");
    }

    @Test
    void anUnverifiedSourceOnADraftTopicIsNotExposedSoItIsNotReported() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("draft-topic"), db.category(), "DRAFT");
        db.insert("topic_source", "topic_id", topic, "source_id", source(db, "UNVERIFIED"));

        assertThat(SeedInvariants.violations(db.jdbc)).isEmpty();
    }

    @Test
    void aPublishedMeasurementThatIsNotVerifiedIsReportedEvenIfTheDatabaseCheckWereMissing() {
        SchemaFixture db = SchemaFixture.migrated();
        Base base = db.base();
        // The schema already forbids this row; prove the seed check would catch it independently.
        assertRejectedBy("ck_tm_published_verified",
                () -> db.measurement(base, "verification_status", "UNVERIFIED"));
        db.jdbc.execute("ALTER TABLE topic_measurement DROP CHECK ck_tm_published_verified");
        db.measurement(base, "verification_status", "UNVERIFIED");

        assertThat(SeedInvariants.violations(db.jdbc)).containsKey(PUBLISHED_MEASUREMENT_NOT_VERIFIED);
    }

    @Test
    void draftMeasurementsAndTheirSourcesAreOutOfScope() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("draft-measurement"), db.category(), "PUBLISHED");
        db.measurement(new Base(topic, db.property("Earth radii"), source(db, "UNVERIFIED")),
                "publication_status", "DRAFT", "verification_status", "UNVERIFIED", "published_at", null);

        assertThat(SeedInvariants.violations(db.jdbc)).isEmpty();
    }

    // ---- DISPUTED sources are caught by every rule that checks sources -----------------------

    @Test
    void aDisputedSourceListedOnAPublishedTopicIsReported() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("disputed-listed"), db.category(), "PUBLISHED");
        db.insert("topic_source", "topic_id", topic, "source_id", source(db, "DISPUTED"));

        assertThat(SeedInvariants.violations(db.jdbc)).containsOnlyKeys(PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED);
        assertThat(SeedInvariants.violations(db.jdbc).get(PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED).get(0))
                .contains("DISPUTED");
    }

    @Test
    void aPublishedMeasurementThatIsDisputedIsReportedEvenIfTheDatabaseCheckWereMissing() {
        SchemaFixture db = SchemaFixture.migrated();
        Base base = db.base();
        db.jdbc.execute("ALTER TABLE topic_measurement DROP CHECK ck_tm_published_verified");
        db.measurement(base, "verification_status", "DISPUTED");

        assertThat(SeedInvariants.violations(db.jdbc)).containsKey(PUBLISHED_MEASUREMENT_NOT_VERIFIED);
        assertThat(SeedInvariants.violations(db.jdbc).get(PUBLISHED_MEASUREMENT_NOT_VERIFIED).get(0))
                .contains("DISPUTED");
    }

    // ---- RETIRED records are not exposed, so they are out of scope ---------------------------

    @Test
    void anUnverifiedSourceOnARetiredTopicIsNotReported() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("retired-topic"), db.category(), "RETIRED");
        long unverified = source(db, "UNVERIFIED");
        db.insert("topic_source", "topic_id", topic, "source_id", unverified);
        db.insert("discovery_event", "topic_id", topic, "event_type", "DETECTION", "description", "Event",
                "event_year", 2017, "source_id", unverified);

        assertThat(SeedInvariants.violations(db.jdbc)).isEmpty();
    }

    @Test
    void aRetiredMeasurementWithAnUnverifiedSourceIsNotReported() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("retired-measurement"), db.category(), "PUBLISHED");
        db.measurement(new Base(topic, db.property("Earth radii"), source(db, "UNVERIFIED")),
                "publication_status", "RETIRED");

        assertThat(SeedInvariants.violations(db.jdbc)).isEmpty();
    }

    // ---- sources cited by discovery events are public too ------------------------------------

    @Test
    void aDiscoveryEventSourceOnAPublishedTopicMustBeVerified() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("bad-event-source"), db.category(), "PUBLISHED");
        db.insert("discovery_event", "topic_id", topic, "event_type", "DETECTION", "description", "Announced",
                "event_year", 2017, "source_id", source(db, "UNVERIFIED"));

        assertThat(SeedInvariants.violations(db.jdbc)).containsOnlyKeys(PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED);
        assertThat(SeedInvariants.violations(db.jdbc).get(PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED).get(0))
                .contains("bad-event-source");
    }

    @Test
    void aDisputedDiscoveryEventSourceIsReportedAndAVerifiedOrAbsentOneIsNot() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("event-sources"), db.category(), "PUBLISHED");
        db.insert("discovery_event", "topic_id", topic, "event_type", "DETECTION", "description", "Verified",
                "event_year", 2016, "source_id", source(db, "VERIFIED"));
        db.insert("discovery_event", "topic_id", topic, "event_type", "OBSERVATION", "description", "No source",
                "event_year", 2017);
        assertThat(SeedInvariants.violations(db.jdbc)).isEmpty();

        db.insert("discovery_event", "topic_id", topic, "event_type", "PREDICTION", "description", "Contested",
                "event_year", 2018, "source_id", source(db, "DISPUTED"));

        assertThat(SeedInvariants.violations(db.jdbc)).containsOnlyKeys(PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED);
        assertThat(SeedInvariants.violations(db.jdbc).get(PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED).get(0))
                .contains("DISPUTED");
    }

    @Test
    void aDiscoveryEventSourceOnADraftTopicIsNotReported() {
        SchemaFixture db = SchemaFixture.migrated();
        long topic = db.topic(db.unique("draft-event"), db.category(), "DRAFT");
        db.insert("discovery_event", "topic_id", topic, "event_type", "DETECTION", "description", "Announced",
                "event_year", 2017, "source_id", source(db, "UNVERIFIED"));

        assertThat(SeedInvariants.violations(db.jdbc)).isEmpty();
    }

    // ---- the guard over the migrated application database ------------------------------------

    @Test
    void theMigratedApplicationDatabaseSatisfiesEveryVerificationRule() {
        assertThat(SeedInvariants.violations(jdbc))
                .as("Seed data must publish only VERIFIED measurements from VERIFIED sources, and list only "
                        + "VERIFIED sources on published topics")
                .isEmpty();
    }
}
