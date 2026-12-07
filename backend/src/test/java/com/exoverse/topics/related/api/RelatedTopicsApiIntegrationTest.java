package com.exoverse.topics.related.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Full-stack HTTP tests for {@code GET /api/v1/topics/{slug}/related} against Flyway-migrated MySQL
 * 8.4. All rows use the {@code it-related-} prefix, are synthetic, and are deleted after each test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class RelatedTopicsApiIntegrationTest {

    private static final String DOI_PREFIX = "10.9999/it-related.";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        MySqlTestDatabase.registerSpringProperties(registry);
    }

    private long categoryId;
    private long verifiedSource;
    private long type;

    @BeforeEach
    void startClean() {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM topic WHERE slug LIKE 'it-related-%'", Integer.class))
                .isZero();
        categoryId = db().insert("category", "slug", "it-related-cat", "name", "IT related category");
        verifiedSource = source("verified", "VERIFIED");
        type = db().insert("relationship_type", "code", "IT_RELATED_TYPE", "label", "synthetic forward",
                "inverse_label", "synthetic inverse");
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM topic_relationship WHERE source_topic_id IN "
                + "(SELECT id FROM topic WHERE slug LIKE 'it-related-%')");
        jdbc.update("DELETE FROM relationship_type WHERE code LIKE 'IT_RELATED_%'");
        jdbc.update("DELETE FROM source WHERE doi LIKE '" + DOI_PREFIX + "%'");
        jdbc.update("DELETE FROM topic WHERE slug LIKE 'it-related-%'");
        jdbc.update("DELETE FROM category WHERE slug LIKE 'it-related-%'");
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    private SchemaFixture db() {
        return SchemaFixture.on(jdbc);
    }

    private long topic(String slug, String status) {
        return db().insert("topic", "slug", slug, "name", "Name " + slug, "category_id", categoryId,
                "evidence_label", "ESTABLISHED", "research_status", "NONE", "publication_status", status);
    }

    private long source(String suffix, String verification) {
        return db().insert("source", "reference_label", "Synthetic " + suffix, "title", "Synthetic title " + suffix,
                "source_type", "JOURNAL_ARTICLE", "doi", DOI_PREFIX + suffix, "verification_status", verification);
    }

    private void edge(long from, long to, int priority) {
        db().insert("topic_relationship", "source_topic_id", from, "target_topic_id", to,
                "relationship_type_id", type, "explanation", "Synthetic explanation.", "source_id", verifiedSource,
                "display_priority", priority);
    }

    @Test
    void returnsBothDirectionsOrderedWithLabelExplanationAndSource() {
        long a = topic("it-related-a", "PUBLISHED");
        long b = topic("it-related-b", "PUBLISHED");
        long c = topic("it-related-c", "PUBLISHED");
        edge(a, b, 2);
        edge(c, a, 1);

        client().get().uri("/api/v1/topics/it-related-a/related")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.items.length()").isEqualTo(2)
                .jsonPath("$.items[0].slug").isEqualTo("it-related-c")
                .jsonPath("$.items[0].name").isEqualTo("Name it-related-c")
                .jsonPath("$.items[0].relationshipType").isEqualTo("IT_RELATED_TYPE")
                .jsonPath("$.items[0].relationshipLabel").isEqualTo("synthetic inverse")
                .jsonPath("$.items[0].explanation").isEqualTo("Synthetic explanation.")
                .jsonPath("$.items[0].source.referenceLabel").isEqualTo("Synthetic verified")
                .jsonPath("$.items[0].source.title").isEqualTo("Synthetic title verified")
                .jsonPath("$.items[0].source.doi").isEqualTo(DOI_PREFIX + "verified")
                .jsonPath("$.items[0].source.id").doesNotExist()
                .jsonPath("$.items[1].slug").isEqualTo("it-related-b")
                .jsonPath("$.items[1].relationshipLabel").isEqualTo("synthetic forward");
    }

    @Test
    void returns200WithEmptyItemsWhenThereAreNoVisibleRelationships() {
        long a = topic("it-related-a", "PUBLISHED");
        long draft = topic("it-related-draft", "DRAFT");
        edge(a, draft, 1);

        client().get().uri("/api/v1/topics/it-related-a/related")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items.length()").isEqualTo(0);
    }

    @Test
    void aMissingOrUnpublishedSourceTopicReturnsTheExisting404() {
        topic("it-related-draft", "DRAFT");

        for (String slug : List.of("it-related-unknown", "it-related-draft")) {
            client().get().uri("/api/v1/topics/" + slug + "/related")
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        }
    }

    @Test
    void theLimitBoundsTheResultAndInvalidLimitsReturn400() {
        long a = topic("it-related-a", "PUBLISHED");
        for (int i = 0; i < 30; i++) {
            edge(a, topic(String.format("it-related-t-%02d", i), "PUBLISHED"), i);
        }

        client().get().uri("/api/v1/topics/it-related-a/related").exchange()
                .expectStatus().isOk().expectBody().jsonPath("$.items.length()").isEqualTo(10);
        client().get().uri("/api/v1/topics/it-related-a/related?limit=25").exchange()
                .expectStatus().isOk().expectBody().jsonPath("$.items.length()").isEqualTo(25);
        client().get().uri("/api/v1/topics/it-related-a/related?limit=1").exchange()
                .expectStatus().isOk().expectBody().jsonPath("$.items.length()").isEqualTo(1);

        for (String bad : List.of("0", "-1", "26", "abc")) {
            client().get().uri("/api/v1/topics/it-related-a/related?limit=" + bad).exchange()
                    .expectStatus().isBadRequest();
        }
    }

    @Test
    void existingEndpointsAreUnaffected() {
        topic("it-related-a", "PUBLISHED");

        client().get().uri("/api/v1/topics/it-related-a").exchange()
                .expectStatus().isOk().expectBody().jsonPath("$.slug").isEqualTo("it-related-a");
        client().get().uri("/api/v1/topics/search?q=zzzznomatch").exchange()
                .expectStatus().isOk().expectBody().jsonPath("$.items.length()").isEqualTo(0);
    }
}
