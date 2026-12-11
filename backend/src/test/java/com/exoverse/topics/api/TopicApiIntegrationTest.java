package com.exoverse.topics.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.support.SchemaFixture.Base;
import java.math.BigDecimal;
import java.sql.Date;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * The whole slice over real HTTP: server, Flyway-migrated MySQL, JPA, service, mapper and JSON.
 * Rows are committed (the server runs in its own thread), so every test removes what it
 * inserted. Sample values are illustrative and are not approved seed data.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TopicApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        MySqlTestDatabase.registerSpringProperties(registry);
    }

    /** Deterministic check that the previous test cleaned up after itself. */
    @BeforeEach
    void startFromACleanDatabase() {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM topic WHERE slug LIKE 'it-%'", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM experience WHERE slug LIKE 'it-exp-%'", Integer.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM source WHERE reference_label LIKE 'IT %'", Integer.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM property_definition WHERE property_key LIKE 'it\\_%'",
                Integer.class)).isZero();
    }

    @AfterEach
    void removeInsertedRows() {
        // A superseding link would block deleting the referenced row, so clear the links first.
        jdbc.update("UPDATE topic_measurement SET superseded_by_id = NULL "
                + "WHERE topic_id IN (SELECT id FROM topic WHERE slug LIKE 'it-%')");
        jdbc.update("DELETE FROM topic_measurement WHERE topic_id IN (SELECT id FROM topic WHERE slug LIKE 'it-%')");
        jdbc.update("DELETE FROM discovery_event WHERE topic_id IN (SELECT id FROM topic WHERE slug LIKE 'it-%')");
        // Deleting an experience cascades to its topic link; a topic with a link cannot be deleted.
        jdbc.update("DELETE FROM experience WHERE slug LIKE 'it-exp-%'");
        jdbc.update("DELETE FROM topic WHERE slug LIKE 'it-%'");
        jdbc.update("DELETE FROM category WHERE slug LIKE 'it-%'");
        jdbc.update("DELETE FROM source WHERE reference_label LIKE 'IT %'");
        jdbc.update("DELETE FROM property_definition WHERE property_key LIKE 'it\\_%'");
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    private SchemaFixture db() {
        return SchemaFixture.on(jdbc);
    }

    private long topic(String slug, String status, long category) {
        return db().insert("topic", "slug", slug, "name", "Topic " + slug, "category_id", category,
                "evidence_label", "OBSERVED", "publication_status", status);
    }

    @Test
    void returnsAPublishedTopicWithItsPrimaryMeasurementOverRealHttp() {
        SchemaFixture db = db();
        long category = db.insert("category", "slug", "it-category", "name", "IT Category");
        long topic = topic("it-published", "PUBLISHED", category);
        long property = db.insert("property_definition", "property_key", "it_radius", "label", "Radius",
                "canonical_unit", "Earth radii", "value_type", "NUMBER", "display_order", 1);
        long source = db.insert("source", "reference_label", "IT Author 2021", "title", "A paper",
                "source_type", "JOURNAL_ARTICLE", "doi", "10.1000/it.published",
                "published_on", Date.valueOf("2021-01-01"), "published_on_precision", "MONTH");
        Base base = new Base(topic, property, source);
        db.measurement(base, "value_number", new BigDecimal("0.9200000000"),
                "uncertainty_plus", new BigDecimal("0.0130000000"), "uncertainty_minus", new BigDecimal("0.0120000000"),
                "is_primary", true);
        db.measurement(base, "value_number", new BigDecimal("0.9100000000"));

        client().get().uri("/api/v1/topics/it-published").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.slug").isEqualTo("it-published")
                .jsonPath("$.evidenceLabel").isEqualTo("OBSERVED")
                .jsonPath("$.researchStatus").isEqualTo("NONE")
                .jsonPath("$.keyProperties.length()").isEqualTo(1)
                .jsonPath("$.keyProperties[0].key").isEqualTo("it_radius")
                .jsonPath("$.keyProperties[0].value").isEqualTo(0.92)
                .jsonPath("$.keyProperties[0].unit").isEqualTo("Earth radii")
                .jsonPath("$.keyProperties[0].uncertainty.plus").isEqualTo(0.013)
                .jsonPath("$.keyProperties[0].uncertainty.minus").isEqualTo(0.012)
                .jsonPath("$.keyProperties[0].measurementCount").isEqualTo(2)
                .jsonPath("$.keyProperties[0].reference.referenceLabel").isEqualTo("IT Author 2021")
                .jsonPath("$.keyProperties[0].reference.publishedOn").isEqualTo("2021-01")
                .jsonPath("$.keyProperties[0].reference.publishedOnPrecision").isEqualTo("MONTH")
                .jsonPath("$.media.length()").isEqualTo(0);
    }

    @Test
    void aTopicWithoutMeasurementsHasNoKeyPropertiesAndNothingIsInvented() {
        long category = db().insert("category", "slug", "it-empty-category", "name", "IT Empty");
        topic("it-no-measurements", "PUBLISHED", category);

        client().get().uri("/api/v1/topics/it-no-measurements").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.keyProperties.length()").isEqualTo(0)
                .jsonPath("$.discoveryTimeline.length()").isEqualTo(0)
                .jsonPath("$.sources.length()").isEqualTo(0);
    }

    @Test
    void aDraftTopicIsNotFoundWithTheStandardErrorBody() {
        long category = db().insert("category", "slug", "it-draft-category", "name", "IT Draft");
        topic("it-draft", "DRAFT", category);

        client().get().uri("/api/v1/topics/it-draft").exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentTypeCompatibleWith("application/problem+json")
                .expectBody()
                .jsonPath("$.type").isEqualTo("urn:exoverse:error:topic-not-found")
                .jsonPath("$.code").isEqualTo("TOPIC_NOT_FOUND")
                .jsonPath("$.detail").isEqualTo("No published topic with slug 'it-draft'.");
    }

    @Test
    void anUnknownSlugIsNotFound() {
        client().get().uri("/api/v1/topics/it-unknown-slug").exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("TOPIC_NOT_FOUND");
    }

    @Test
    void anInvalidSlugIsABadRequest() {
        client().get().uri("/api/v1/topics/Not_Valid").exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.type").isEqualTo("urn:exoverse:error:validation-failed")
                .jsonPath("$.errors[0].field").isEqualTo("slug");
    }

    @Test
    void measurementCountIgnoresSupersededDraftAndRetiredRowsAndTheValueShownIsThePrimary() {
        SchemaFixture db = db();
        long category = db.insert("category", "slug", "it-count-category", "name", "IT Count");
        long topic = topic("it-count", "PUBLISHED", category);
        long property = db.insert("property_definition", "property_key", "it_count_radius", "label", "Radius",
                "canonical_unit", "Earth radii", "value_type", "NUMBER");
        long source = db.insert("source", "reference_label", "IT Count Author", "title", "A paper",
                "source_type", "JOURNAL_ARTICLE", "doi", "10.1000/it.count");
        Base base = new Base(topic, property, source);
        long primary = db.measurement(base, "value_number", new BigDecimal("0.92"), "is_primary", true);
        db.measurement(base, "value_number", new BigDecimal("0.91"));
        db.measurement(base, "value_number", new BigDecimal("0.90"), "superseded_by_id", primary);
        db.measurement(base, "value_number", new BigDecimal("0.89"), "publication_status", "DRAFT",
                "verification_status", "UNVERIFIED", "published_at", null);
        db.measurement(base, "value_number", new BigDecimal("0.88"), "publication_status", "RETIRED");

        client().get().uri("/api/v1/topics/it-count").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.keyProperties.length()").isEqualTo(1)
                .jsonPath("$.keyProperties[0].value").isEqualTo(0.92)
                .jsonPath("$.keyProperties[0].measurementCount").isEqualTo(2);
    }

    @Test
    void sourcesAndTimelineAreServedWithDatesAtTheirTruePrecision() {
        SchemaFixture db = db();
        long category = db.insert("category", "slug", "it-timeline-category", "name", "IT Timeline");
        long topic = topic("it-timeline", "PUBLISHED", category);
        long source = db.insert("source", "reference_label", "IT Gillon 2017", "title", "Seven planets",
                "source_type", "JOURNAL_ARTICLE", "doi", "10.1000/it.timeline",
                "url", "https://doi.org/10.1000/it.timeline",
                "published_on", Date.valueOf("2017-02-01"), "published_on_precision", "MONTH",
                "verification_status", "VERIFIED");
        db.insert("topic_source", "topic_id", topic, "source_id", source);
        db.insert("discovery_event", "topic_id", topic, "event_type", "DETECTION",
                "description", "Announced", "event_year", 2017, "source_id", source);
        db.insert("discovery_event", "topic_id", topic, "event_type", "OBSERVATION",
                "description", "First look", "event_date", Date.valueOf("2016-06-15"));

        client().get().uri("/api/v1/topics/it-timeline").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.sources.length()").isEqualTo(1)
                .jsonPath("$.sources[0].referenceLabel").isEqualTo("IT Gillon 2017")
                .jsonPath("$.sources[0].doi").isEqualTo("10.1000/it.timeline")
                .jsonPath("$.sources[0].publishedOn").isEqualTo("2017-02")
                .jsonPath("$.sources[0].publishedOnPrecision").isEqualTo("MONTH")
                .jsonPath("$.sources[0].verificationStatus").isEqualTo("VERIFIED")
                .jsonPath("$.discoveryTimeline.length()").isEqualTo(2)
                .jsonPath("$.discoveryTimeline[0].year").isEqualTo(2016)
                .jsonPath("$.discoveryTimeline[0].date").isEqualTo("2016-06-15")
                .jsonPath("$.discoveryTimeline[0].type").isEqualTo("OBSERVATION")
                .jsonPath("$.discoveryTimeline[1].year").isEqualTo(2017)
                .jsonPath("$.discoveryTimeline[1].source.referenceLabel").isEqualTo("IT Gillon 2017");
    }

    @Test
    void aTextValuedMeasurementKeepsItsNumberUnitAndUncertaintyNull() {
        SchemaFixture db = db();
        long category = db.insert("category", "slug", "it-text-category", "name", "IT Text");
        long topic = topic("it-text", "PUBLISHED", category);
        long property = db.insert("property_definition", "property_key", "it_text_note", "label", "Note",
                "value_type", "TEXT");
        long source = db.insert("source", "reference_label", "IT Text Author", "title", "A paper",
                "source_type", "JOURNAL_ARTICLE", "doi", "10.1000/it.text");
        db.measurement(new Base(topic, property, source), "value_number", null, "value_text", "Mass",
                "unit", null, "is_primary", true);

        client().get().uri("/api/v1/topics/it-text").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.keyProperties[0].valueText").isEqualTo("Mass")
                .jsonPath("$.keyProperties[0].value").isEmpty()
                .jsonPath("$.keyProperties[0].unit").isEmpty()
                .jsonPath("$.keyProperties[0].uncertainty").isEmpty()
                .jsonPath("$.keyProperties[0].valueKind").isEqualTo("MEASURED");
    }

    @Test
    void noFutureFieldIsInventedForRelatedTopicsOrProviders() {
        long category = db().insert("category", "slug", "it-future-category", "name", "IT Future");
        topic("it-future", "PUBLISHED", category);

        client().get().uri("/api/v1/topics/it-future").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.relatedPreview").doesNotExist()
                .jsonPath("$.provider").doesNotExist()
                .jsonPath("$.whatWeKnow").doesNotExist()
                .jsonPath("$.evidenceStatus").doesNotExist();
    }

    // ---- experience summary ------------------------------------------------------------------

    private void linkedExperience(long topic, String slug, String status) {
        long experience = db().insert("experience", "slug", slug, "title", "Title " + slug,
                "experience_type", "SYNTHETIC_TYPE", "evidence_label", "THEORETICAL", "publication_status", status);
        db().insert("experience_topic", "experience_id", experience, "topic_id", topic);
    }

    private long publishedTopic(String slug) {
        return topic(slug, "PUBLISHED", db().insert("category", "slug", slug, "name", "IT " + slug));
    }

    @Test
    void aPublishedLinkedExperienceIsReturnedAsASummaryAndTheOtherFieldsAreUnchanged() {
        long topic = publishedTopic("it-exp-one");
        linkedExperience(topic, "it-exp-one-viewer", "PUBLISHED");

        client().get().uri("/api/v1/topics/it-exp-one").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.experience.slug").isEqualTo("it-exp-one-viewer")
                .jsonPath("$.experience.title").isEqualTo("Title it-exp-one-viewer")
                .jsonPath("$.experience.experienceType").isEqualTo("SYNTHETIC_TYPE")
                .jsonPath("$.experience.evidenceLabel").doesNotExist()
                .jsonPath("$.slug").isEqualTo("it-exp-one")
                .jsonPath("$.evidenceLabel").isEqualTo("OBSERVED")
                .jsonPath("$.researchStatus").isEqualTo("NONE")
                .jsonPath("$.keyProperties.length()").isEqualTo(0)
                .jsonPath("$.media.length()").isEqualTo(0);
    }

    @Test
    void aTopicWithNoLinkedExperienceHasAnExplicitNullExperience() {
        publishedTopic("it-exp-none");

        client().get().uri("/api/v1/topics/it-exp-none").exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("\"experience\":null"));
    }

    @Test
    void draftAndRetiredLinkedExperiencesAreNotExposed() {
        long draftTopic = publishedTopic("it-exp-draft");
        linkedExperience(draftTopic, "it-exp-draft-viewer", "DRAFT");
        long retiredTopic = publishedTopic("it-exp-retired");
        linkedExperience(retiredTopic, "it-exp-retired-viewer", "RETIRED");

        for (String slug : new String[] {"it-exp-draft", "it-exp-retired"}) {
            client().get().uri("/api/v1/topics/" + slug).exchange()
                    .expectStatus().isOk()
                    .expectBody(String.class)
                    .value(body -> assertThat(body).contains("\"experience\":null"));
        }
    }

    @Test
    void aDraftNextToAPublishedExperienceDoesNotCountAsASecondOne() {
        long topic = publishedTopic("it-exp-mixed");
        linkedExperience(topic, "it-exp-mixed-draft", "DRAFT");
        linkedExperience(topic, "it-exp-mixed-live", "PUBLISHED");

        client().get().uri("/api/v1/topics/it-exp-mixed").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.experience.slug").isEqualTo("it-exp-mixed-live");
    }

    @Test
    void twoPublishedExperiencesOnOneTopicAreAServerErrorThatLeaksNothing() {
        long topic = publishedTopic("it-exp-many");
        linkedExperience(topic, "it-exp-many-a", "PUBLISHED");
        linkedExperience(topic, "it-exp-many-b", "PUBLISHED");

        client().get().uri("/api/v1/topics/it-exp-many").exchange()
                .expectStatus().is5xxServerError()
                .expectHeader().contentTypeCompatibleWith("application/problem+json")
                .expectBody()
                .jsonPath("$.type").isEqualTo("urn:exoverse:error:internal-error")
                .jsonPath("$.detail").isEqualTo("An unexpected error occurred.")
                .jsonPath("$.experience").doesNotExist()
                .jsonPath("$.code").doesNotExist();
    }
}
