package com.exoverse.topics.graph.api;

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
 * Full-stack HTTP tests for {@code GET /api/v1/graph/{slug}} against Flyway-migrated MySQL 8.4. All
 * rows use the {@code it-graph-} prefix, are synthetic, and are deleted after each test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class GraphApiIntegrationTest {

    private static final String DOI_PREFIX = "10.9999/it-graph.";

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
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM topic WHERE slug LIKE 'it-graph-%'", Integer.class))
                .isZero();
        categoryId = db().insert("category", "slug", "it-graph-cat", "name", "IT graph category");
        verifiedSource = source("verified", "VERIFIED");
        type = db().insert("relationship_type", "code", "IT_GRAPH_TYPE", "label", "synthetic forward",
                "inverse_label", "synthetic inverse");
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM topic_relationship WHERE source_topic_id IN "
                + "(SELECT id FROM topic WHERE slug LIKE 'it-graph-%') OR target_topic_id IN "
                + "(SELECT id FROM topic WHERE slug LIKE 'it-graph-%')");
        jdbc.update("DELETE FROM relationship_type WHERE code LIKE 'IT_GRAPH_%'");
        jdbc.update("DELETE FROM source WHERE doi LIKE '" + DOI_PREFIX + "%'");
        jdbc.update("DELETE FROM topic WHERE slug LIKE 'it-graph-%'");
        jdbc.update("DELETE FROM category WHERE slug LIKE 'it-graph-%'");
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
    void depthOneReturnsTheDocumentedShapeWithStoredEdgeDirections() {
        long a = topic("it-graph-a", "PUBLISHED");
        long b = topic("it-graph-b", "PUBLISHED");
        long c = topic("it-graph-c", "PUBLISHED");
        long d = topic("it-graph-d", "PUBLISHED");
        edge(a, b, 2);
        edge(c, a, 1);
        edge(b, d, 1); // two steps away: not reached at depth 1

        client().get().uri("/api/v1/graph/it-graph-a")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.center").isEqualTo("it-graph-a")
                .jsonPath("$.truncated").isEqualTo(false)
                .jsonPath("$.nodes.length()").isEqualTo(3)
                .jsonPath("$.nodes[0].slug").isEqualTo("it-graph-a")
                .jsonPath("$.nodes[0].name").isEqualTo("Name it-graph-a")
                .jsonPath("$.nodes[0].category").isEqualTo("it-graph-cat")
                .jsonPath("$.nodes[1].slug").isEqualTo("it-graph-c")
                .jsonPath("$.nodes[2].slug").isEqualTo("it-graph-b")
                .jsonPath("$.nodes[0].id").doesNotExist()
                .jsonPath("$.edges.length()").isEqualTo(2)
                .jsonPath("$.edges[0].from").isEqualTo("it-graph-c") // stored c -> a, reached from a
                .jsonPath("$.edges[0].to").isEqualTo("it-graph-a")
                .jsonPath("$.edges[0].type").isEqualTo("IT_GRAPH_TYPE")
                .jsonPath("$.edges[0].explanation").isEqualTo("Synthetic explanation.")
                .jsonPath("$.edges[0].id").doesNotExist()
                .jsonPath("$.edges[1].from").isEqualTo("it-graph-a")
                .jsonPath("$.edges[1].to").isEqualTo("it-graph-b");
    }

    @Test
    void depthTwoFollowsACycleOnceAndTheLimitTruncates() {
        long a = topic("it-graph-a", "PUBLISHED");
        long b = topic("it-graph-b", "PUBLISHED");
        long c = topic("it-graph-c", "PUBLISHED");
        long d = topic("it-graph-d", "PUBLISHED");
        edge(a, b, 1);
        edge(b, c, 1);
        edge(c, a, 2); // closes the cycle a -> b -> c -> a
        edge(b, d, 2);

        client().get().uri("/api/v1/graph/it-graph-a?depth=2")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.nodes.length()").isEqualTo(4)
                .jsonPath("$.nodes[3].slug").isEqualTo("it-graph-d")
                .jsonPath("$.edges.length()").isEqualTo(4) // a>b, c>a, b>c, b>d: each stored row once
                .jsonPath("$.truncated").isEqualTo(false);

        client().get().uri("/api/v1/graph/it-graph-a?depth=2&limit=3")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.nodes.length()").isEqualTo(3)
                .jsonPath("$.edges.length()").isEqualTo(3) // b>d is left out with d
                .jsonPath("$.truncated").isEqualTo(true);
    }

    @Test
    void returns200WithTheRootAloneWhenNothingIsVisible() {
        long a = topic("it-graph-a", "PUBLISHED");
        long draft = topic("it-graph-draft", "DRAFT");
        edge(a, draft, 1);

        client().get().uri("/api/v1/graph/it-graph-a?depth=2")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.nodes.length()").isEqualTo(1)
                .jsonPath("$.edges.length()").isEqualTo(0)
                .jsonPath("$.truncated").isEqualTo(false);
    }

    @Test
    void aMissingOrUnpublishedRootIs404AndInvalidInputIs400() {
        topic("it-graph-a", "PUBLISHED");
        topic("it-graph-draft", "DRAFT");

        for (String slug : List.of("it-graph-unknown", "it-graph-draft")) {
            client().get().uri("/api/v1/graph/" + slug)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                    .expectBody().jsonPath("$.type").isEqualTo("urn:exoverse:error:topic-not-found");
        }
        for (String query : List.of("depth=0", "depth=3", "limit=0", "limit=26", "depth=abc", "limit=1.5")) {
            client().get().uri("/api/v1/graph/it-graph-a?" + query)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        }
        client().get().uri("/api/v1/graph/It-Graph-A").exchange().expectStatus().isBadRequest();
    }

    @Test
    void theRelatedEndpointIsUnaffected() {
        long a = topic("it-graph-a", "PUBLISHED");
        long b = topic("it-graph-b", "PUBLISHED");
        edge(b, a, 1);

        client().get().uri("/api/v1/topics/it-graph-a/related")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items.length()").isEqualTo(1)
                .jsonPath("$.items[0].slug").isEqualTo("it-graph-b")
                .jsonPath("$.items[0].relationshipType").isEqualTo("IT_GRAPH_TYPE")
                .jsonPath("$.items[0].relationshipLabel").isEqualTo("synthetic inverse")
                .jsonPath("$.items[0].source.doi").isEqualTo(DOI_PREFIX + "verified")
                .jsonPath("$.nodes").doesNotExist();
        client().get().uri("/api/v1/topics/it-graph-a").exchange()
                .expectStatus().isOk().expectBody().jsonPath("$.slug").isEqualTo("it-graph-a");
    }
}
