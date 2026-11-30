package com.exoverse.db;

import static com.exoverse.support.SchemaFixture.assertRejected;
import static com.exoverse.support.SchemaFixture.assertRejectedBy;
import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.SchemaFixture;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Database rules for every M3 table other than topic_measurement. */
class ReferenceDataConstraintsTest {

    private static SchemaFixture db;

    @BeforeAll
    static void migrate() {
        db = SchemaFixture.migrated();
    }

    // ---- slugs -------------------------------------------------------------------------------

    @Test
    void slugsMustBeLowercaseLettersDigitsAndHyphens() {
        long category = db.category();
        assertRejectedBy("ck_topic_slug", () -> db.topic("Trappist-1e", category, "DRAFT"));
        assertRejectedBy("ck_topic_slug", () -> db.topic("trappist 1e", category, "DRAFT"));
        assertRejectedBy("ck_topic_slug", () -> db.topic("trappist_1e", category, "DRAFT"));
        assertRejectedBy("ck_topic_slug", () -> db.topic("", category, "DRAFT"));
        db.topic(db.unique("trappist-1e"), category, "DRAFT");
    }

    @Test
    void categoryAndExperienceSlugsFollowTheSameRule() {
        assertRejectedBy("ck_category_slug", () -> db.insert("category", "slug", "Stars", "name", "Stars"));
        assertRejectedBy("ck_experience_slug", () -> db.insert("experience", "slug", "Planet Viewer",
                "title", "t", "experience_type", "X", "evidence_label", "OBSERVED"));
    }

    @Test
    void topicSlugMustBeUnique() {
        long category = db.category();
        String slug = db.unique("duplicate");
        db.topic(slug, category, "DRAFT");
        assertRejectedBy("uk_topic_slug", () -> db.topic(slug, category, "DRAFT"));
    }

    // ---- topic -------------------------------------------------------------------------------

    @Test
    void topicDefaultsToNoResearchStatusAndDraft() {
        long id = db.insert("topic", "slug", db.unique("defaults"), "name", "n", "category_id", db.category(),
                "evidence_label", "OBSERVED");
        Map<String, Object> row = db.jdbc.queryForMap(
                "SELECT research_status, research_status_note, publication_status, hero_media_id FROM topic WHERE id = ?", id);
        assertThat(row.get("research_status")).isEqualTo("NONE");
        assertThat(row.get("research_status_note")).isNull();
        assertThat(row.get("publication_status")).isEqualTo("DRAFT");
        assertThat(row.get("hero_media_id")).isNull();
    }

    @Test
    void topicAndExperienceEvidenceLabelMustBeSetExplicitlyNeverDefaulted() {
        long category = db.category();
        assertRejectedBy("ck_topic_evidence_required", () -> db.insert("topic", "slug", db.unique("no-label"),
                "name", "n", "category_id", category));
        assertRejectedBy("ck_topic_evidence_required", () -> db.insert("topic", "slug", db.unique("null-label"),
                "name", "n", "category_id", category, "evidence_label", null));
        assertRejectedBy("ck_experience_evidence_required", () -> db.insert("experience",
                "slug", db.unique("exp-no-label"), "title", "t", "experience_type", "X"));
    }

    @Test
    void anExplicitNullExperienceEvidenceLabelIsRejected() {
        assertRejectedBy("ck_experience_evidence_required", () -> db.insert("experience",
                "slug", db.unique("exp-null-label"), "title", "t", "experience_type", "X",
                "evidence_label", null));
    }

    @Test
    void obsoleteEvidenceValueUnderInvestigationIsNotAnEvidenceLabel() {
        assertRejected(() -> db.insert("topic", "slug", db.unique("old"), "name", "n",
                "category_id", db.category(), "evidence_label", "UNDER_INVESTIGATION"));
    }

    @Test
    void researchStatusNoteRequiresARealStatus() {
        long category = db.category();
        assertRejectedBy("ck_topic_note_requires_status", () -> db.insert("topic",
                "slug", db.unique("note"), "name", "n", "category_id", category, "evidence_label", "OBSERVED",
                "research_status_note", "A note without a status"));
        db.insert("topic", "slug", db.unique("note-ok"), "name", "n", "category_id", category,
                "evidence_label", "OBSERVED", "research_status", "UNDER_INVESTIGATION",
                "research_status_note", "Follow-up observations are ongoing");
    }

    @Test
    void aReferencedCategoryCannotBeDeleted() {
        long category = db.category();
        db.topic(db.unique("t"), category, "DRAFT");
        assertRejectedBy("fk_topic_category", () -> db.jdbc.update("DELETE FROM category WHERE id = ?", category));
    }

    @Test
    void deletingHeroMediaClearsTheTopicReferenceInsteadOfBlocking() {
        long media = db.insert("media_asset", "storage_key", db.unique("hero.png"), "media_type", "IMAGE",
                "image_class", "ARTIST_IMPRESSION", "license", "test");
        long topic = db.insert("topic", "slug", db.unique("hero"), "name", "n", "category_id", db.category(),
                "evidence_label", "OBSERVED", "hero_media_id", media);
        db.jdbc.update("DELETE FROM media_asset WHERE id = ?", media);
        assertThat(db.jdbc.queryForObject("SELECT hero_media_id FROM topic WHERE id = ?", Long.class, topic)).isNull();
    }

    @Test
    void aliasesAreRemovedWithTheirTopicAndCannotDuplicate() {
        long topic = db.topic();
        db.insert("topic_alias", "topic_id", topic, "alias", "trappist 1e");
        assertRejectedBy("uk_alias_topic_alias", () -> db.insert("topic_alias", "topic_id", topic, "alias", "trappist 1e"));
        db.jdbc.update("DELETE FROM topic WHERE id = ?", topic);
        assertThat(db.jdbc.queryForObject("SELECT COUNT(*) FROM topic_alias WHERE topic_id = ?", Integer.class, topic))
                .isZero();
    }

    // ---- property definition -----------------------------------------------------------------

    @Test
    void propertyKeyMustBeLowercaseWithUnderscores() {
        assertRejectedBy("ck_property_key", () -> db.insert("property_definition", "property_key", "Planet-Radius",
                "label", "l", "canonical_unit", "u", "value_type", "NUMBER"));
        db.insert("property_definition", "property_key", db.unique("planet_radius").replace('-', '_'),
                "label", "l", "canonical_unit", "Earth radii", "value_type", "NUMBER");
    }

    @Test
    void aNumberPropertyNeedsARealCanonicalUnit() {
        assertRejectedBy("ck_property_number_unit", () -> db.insert("property_definition",
                "property_key", "no_unit_a", "label", "l", "value_type", "NUMBER"));
        assertRejectedBy("ck_property_number_unit", () -> db.insert("property_definition",
                "property_key", "blank_unit", "label", "l", "canonical_unit", "  ", "value_type", "NUMBER"));
        db.insert("property_definition", "property_key", "eccentricity_like", "label", "l",
                "canonical_unit", "dimensionless", "value_type", "NUMBER");
        db.insert("property_definition", "property_key", "text_property", "label", "l", "value_type", "TEXT");
    }

    // ---- source ------------------------------------------------------------------------------

    private long source(Object... extra) {
        Object[] base = {"reference_label", "Author et al. 2020", "title", "A paper", "source_type", "JOURNAL_ARTICLE"};
        Object[] all = new Object[base.length + extra.length];
        System.arraycopy(base, 0, all, 0, base.length);
        System.arraycopy(extra, 0, all, base.length, extra.length);
        return db.insert("source", all);
    }

    @Test
    void aSourceNeedsADoiAnArxivIdOrAUrl() {
        assertRejectedBy("ck_source_identity", () -> source());
        source("doi", "10.1000/identity.doi");
        source("arxiv_id", "1702.01234");
        source("url", "https://example.org/dataset");
    }

    @Test
    void doiAndArxivIdMustBeUnique() {
        source("doi", "10.1000/dup");
        assertRejectedBy("uk_source_doi", () -> source("doi", "10.1000/dup"));
        source("arxiv_id", "1801.00001");
        assertRejectedBy("uk_source_arxiv", () -> source("arxiv_id", "1801.00001"));
    }

    @Test
    void sourceVerificationDefaultsToUnverified() {
        long id = source("doi", "10.1000/default.status");
        assertThat(db.jdbc.queryForObject("SELECT verification_status FROM source WHERE id = ?",
                String.class, id)).isEqualTo("UNVERIFIED");
    }

    @Test
    void publicationDateAndItsPrecisionAreStoredTogether() {
        assertRejectedBy("ck_source_precision_pair",
                () -> source("doi", "10.1000/p1", "published_on", Date.valueOf("2017-02-01")));
        assertRejectedBy("ck_source_precision_pair",
                () -> source("doi", "10.1000/p2", "published_on_precision", "MONTH"));
        source("doi", "10.1000/p3");
    }

    @Test
    void monthPrecisionMustStoreTheFirstOfTheMonth() {
        assertRejectedBy("ck_source_precision_month", () -> source("doi", "10.1000/m1",
                "published_on", Date.valueOf("2017-02-15"), "published_on_precision", "MONTH"));
        source("doi", "10.1000/m2", "published_on", Date.valueOf("2017-02-01"), "published_on_precision", "MONTH");
    }

    @Test
    void yearPrecisionMustStoreJanuaryFirst() {
        assertRejectedBy("ck_source_precision_year", () -> source("doi", "10.1000/y1",
                "published_on", Date.valueOf("2017-06-01"), "published_on_precision", "YEAR"));
        assertRejectedBy("ck_source_precision_year", () -> source("doi", "10.1000/y2",
                "published_on", Date.valueOf("2017-01-15"), "published_on_precision", "YEAR"));
        source("doi", "10.1000/y3", "published_on", Date.valueOf("2017-01-01"), "published_on_precision", "YEAR");
    }

    @Test
    void dayPrecisionAcceptsAnyRealDate() {
        long id = source("doi", "10.1000/d1", "published_on", Date.valueOf("2021-01-22"),
                "published_on_precision", "DAY");
        assertThat(db.jdbc.queryForObject("SELECT published_on FROM source WHERE id = ?", Date.class, id)
                .toLocalDate()).isEqualTo(LocalDate.of(2021, 1, 22));
    }

    @Test
    void unknownPrecisionAndSourceTypesAreRejected() {
        assertRejected(() -> source("doi", "10.1000/bad1", "published_on", Date.valueOf("2017-01-01"),
                "published_on_precision", "DECADE"));
        assertRejected(() -> db.insert("source", "reference_label", "x", "title", "t",
                "source_type", "BLOG_POST", "doi", "10.1000/bad2"));
    }

    // ---- media -------------------------------------------------------------------------------

    private long media(Object... keyValues) {
        Object[] base = {"storage_key", db.unique("asset"), "license", "test licence"};
        Object[] all = new Object[base.length + keyValues.length];
        System.arraycopy(base, 0, all, 0, base.length);
        System.arraycopy(keyValues, 0, all, base.length, keyValues.length);
        return db.insert("media_asset", all);
    }

    @Test
    void anImageMustHaveAnImageClass() {
        assertRejectedBy("ck_media_image_class", () -> media("media_type", "IMAGE"));
        media("media_type", "IMAGE", "image_class", "OBSERVATION");
        media("media_type", "IMAGE", "image_class", "SCIENTIFIC_VISUALIZATION");
        media("media_type", "IMAGE", "image_class", "ARTIST_IMPRESSION");
    }

    @Test
    void aVideoOrA3dModelMustNotHaveAnImageClass() {
        assertRejectedBy("ck_media_image_class", () -> media("media_type", "VIDEO", "image_class", "OBSERVATION"));
        assertRejectedBy("ck_media_image_class", () -> media("media_type", "MODEL_3D", "image_class", "ARTIST_IMPRESSION"));
        media("media_type", "VIDEO");
        media("media_type", "MODEL_3D");
    }

    @Test
    void hypotheticalSimulationIsNotAnImageClass() {
        assertRejected(() -> media("media_type", "IMAGE", "image_class", "HYPOTHETICAL_SIMULATION"));
    }

    @Test
    void mediaDimensionsAndSizeMustBeSensible() {
        assertRejectedBy("ck_media_width_positive", () -> media("media_type", "VIDEO", "width", 0));
        assertRejectedBy("ck_media_height_positive", () -> media("media_type", "VIDEO", "height", -5));
        assertRejectedBy("ck_media_size_nonneg", () -> media("media_type", "VIDEO", "file_size_bytes", -1));
    }

    @Test
    void mediaStorageKeysAreCaseSensitiveAndMustBeUnique() {
        String lower = db.unique("case") + ".png";
        media("storage_key", lower, "media_type", "VIDEO");
        media("storage_key", lower.toUpperCase(), "media_type", "VIDEO");
        assertRejectedBy("uk_media_storage_key", () -> media("storage_key", lower, "media_type", "VIDEO"));
    }

    @Test
    void mediaLicenceIsRequired() {
        assertRejected(() -> db.insert("media_asset", "storage_key", db.unique("nolicence"), "media_type", "VIDEO"));
    }

    // ---- discovery events --------------------------------------------------------------------

    private long event(long topic, Object... keyValues) {
        Object[] base = {"topic_id", topic, "event_type", "DETECTION", "description", "Transit detected"};
        Object[] all = new Object[base.length + keyValues.length];
        System.arraycopy(base, 0, all, 0, base.length);
        System.arraycopy(keyValues, 0, all, base.length, keyValues.length);
        return db.insert("discovery_event", all);
    }

    @Test
    void anEventNeedsAYearOrADate() {
        long topic = db.topic();
        assertRejectedBy("ck_event_has_when", () -> event(topic));
        event(topic, "event_year", 2017);
        event(topic, "event_date", Date.valueOf("2017-02-22"));
    }

    @Test
    void whenBothYearAndDateExistTheirYearsMustAgree() {
        long topic = db.topic();
        assertRejectedBy("ck_event_year_agrees",
                () -> event(topic, "event_year", 2016, "event_date", Date.valueOf("2017-02-22")));
        event(topic, "event_year", 2017, "event_date", Date.valueOf("2017-02-22"));
    }

    @Test
    void onlyDocumentedEventTypesAreAccepted() {
        long topic = db.topic();
        for (String type : new String[] {"PROPOSAL", "PREDICTION", "DETECTION", "OBSERVATION", "MISSION_MILESTONE"}) {
            event(topic, "event_type", type, "event_year", 2017);
        }
        assertRejected(() -> event(topic, "event_type", "RUMOUR", "event_year", 2017));
    }

    // ---- relationships -----------------------------------------------------------------------

    @Test
    void aTopicCannotRelateToItselfAndEdgesCannotRepeat() {
        long a = db.topic();
        long b = db.topic();
        long type = db.insert("relationship_type", "code", db.unique("ORBITS").toUpperCase().replace('-', '_'),
                "label", "orbits");
        assertRejectedBy("ck_rel_not_self", () -> db.insert("topic_relationship", "source_topic_id", a,
                "target_topic_id", a, "relationship_type_id", type));
        db.insert("topic_relationship", "source_topic_id", a, "target_topic_id", b, "relationship_type_id", type);
        assertRejectedBy("uk_rel_edge", () -> db.insert("topic_relationship", "source_topic_id", a,
                "target_topic_id", b, "relationship_type_id", type));
        db.insert("topic_relationship", "source_topic_id", b, "target_topic_id", a, "relationship_type_id", type);
    }

    // ---- join tables -------------------------------------------------------------------------

    @Test
    void joinRowsFollowTheirTopicButProtectSourcesAndMedia() {
        long topic = db.topic();
        long source = db.source();
        long media = media("media_type", "VIDEO");
        db.insert("topic_source", "topic_id", topic, "source_id", source);
        db.insert("topic_media", "topic_id", topic, "media_id", media);

        assertRejectedBy("fk_topic_source_source", () -> db.jdbc.update("DELETE FROM source WHERE id = ?", source));
        assertRejectedBy("fk_topic_media_media", () -> db.jdbc.update("DELETE FROM media_asset WHERE id = ?", media));

        db.jdbc.update("DELETE FROM topic WHERE id = ?", topic);
        assertThat(db.jdbc.queryForObject("SELECT COUNT(*) FROM topic_source WHERE topic_id = ?", Integer.class, topic)).isZero();
        assertThat(db.jdbc.queryForObject("SELECT COUNT(*) FROM topic_media WHERE topic_id = ?", Integer.class, topic)).isZero();
    }

    @Test
    void joinRowsCannotBeDuplicated() {
        long topic = db.topic();
        long source = db.source();
        db.insert("topic_source", "topic_id", topic, "source_id", source);
        assertRejected(() -> db.insert("topic_source", "topic_id", topic, "source_id", source));
    }

    // ---- experience --------------------------------------------------------------------------

    @Test
    void experienceTypeIsFreeTextUpToFortyCharactersAndDefaultsToDraft() {
        long id = db.insert("experience", "slug", db.unique("viewer"), "title", "Planet viewer",
                "experience_type", "ANYTHING_UNTIL_F3_6", "evidence_label", "THEORETICAL");
        assertThat(db.jdbc.queryForObject("SELECT publication_status FROM experience WHERE id = ?",
                String.class, id)).isEqualTo("DRAFT");
        assertRejected(() -> db.insert("experience", "slug", db.unique("long"), "title", "t",
                "experience_type", "X".repeat(41), "evidence_label", "OBSERVED"));
    }

    @Test
    void experienceJoinsFollowTheExperienceButProtectTopics() {
        long experience = db.insert("experience", "slug", db.unique("exp"), "title", "t",
                "experience_type", "X", "evidence_label", "OBSERVED");
        long topic = db.topic();
        db.insert("experience_topic", "experience_id", experience, "topic_id", topic);
        assertRejectedBy("fk_exp_topic_topic", () -> db.jdbc.update("DELETE FROM topic WHERE id = ?", topic));
        db.jdbc.update("DELETE FROM experience WHERE id = ?", experience);
        assertThat(db.jdbc.queryForObject("SELECT COUNT(*) FROM experience_topic WHERE experience_id = ?",
                Integer.class, experience)).isZero();
    }
}
