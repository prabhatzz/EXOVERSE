package com.exoverse.topics.search.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Full-stack HTTP integration tests for {@code GET /api/v1/topics/search} against Flyway-migrated
 * MySQL 8.4. All rows use the {@code it-search-} prefix, are synthetic, and are deleted after each
 * test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TopicSearchApiIntegrationTest {

    private static final Logger log = LoggerFactory.getLogger(TopicSearchApiIntegrationTest.class);

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        MySqlTestDatabase.registerSpringProperties(registry);
    }

    @BeforeEach
    void startClean() {
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM topic WHERE slug LIKE 'it-search-%'", Integer.class)).isZero();
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM category WHERE slug LIKE 'it-search-%'", Integer.class)).isZero();
    }

    @AfterEach
    void cleanUp() {
        // topic_alias rows cascade-delete with their parent topic (fk_alias_topic ON DELETE CASCADE)
        jdbc.update("DELETE FROM topic WHERE slug LIKE 'it-search-%'");
        jdbc.update("DELETE FROM category WHERE slug LIKE 'it-search-%'");
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    private URI searchUri(String q, Integer page, Integer size) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString("http://localhost:" + port + "/api/v1/topics/search");
        if (q != null) {
            builder.queryParam("q", q);
        }
        if (page != null) {
            builder.queryParam("page", page);
        }
        if (size != null) {
            builder.queryParam("size", size);
        }
        return builder.build().encode().toUri();
    }

    private SchemaFixture db() {
        return SchemaFixture.on(jdbc);
    }

    private long insertPublishedTopic(long categoryId, String slug, String name, String hook) {
        return db().insert("topic",
                "slug", slug,
                "name", name,
                "category_id", categoryId,
                "short_description", hook,
                "evidence_label", "ESTABLISHED",
                "research_status", "NONE",
                "publication_status", "PUBLISHED");
    }

    @Test
    void findsSyntheticTopicByAllAcceptanceQueriesOverRealHttpAndCoexistsWithSlugEndpoint() {
        long category = db().insert("category", "slug", "it-search-exo", "name", "IT Exoplanets");
        long trappist = insertPublishedTopic(
                category,
                "it-search-trappist-1e",
                "TRAPPIST-1e",
                "Synthetic integration-test hook (not scientific data).");
        db().insert("topic_alias", "topic_id", trappist, "alias", "TRAPPIST-1 e");
        db().insert("topic_alias", "topic_id", trappist, "alias", "trappist 1e");
        insertPublishedTopic(category, "it-search-other", "Kepler Synthetic", "Unrelated world.");

        for (String query : List.of("trappist", "TRAPPIST-1 e", "trappist-1e", "  TRAPPIST-1 e  ", "\u00A0trappist\u00A0")) {
            TopicSearchPageDto body = client().get()
                    .uri(searchUri(query, null, null))
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                    .expectBody(TopicSearchPageDto.class)
                    .returnResult()
                    .getResponseBody();

            assertThat(body).as("response for query '%s'", query).isNotNull();
            assertThat(body.page()).isZero();
            assertThat(body.size()).isEqualTo(20);
            assertThat(body.totalItems()).isEqualTo(1L);
            assertThat(body.totalPages()).isEqualTo(1);
            assertThat(body.items()).extracting(TopicSearchItemDto::slug)
                    .containsExactly("it-search-trappist-1e");
        }

        // Verify F3.1 GET /api/v1/topics/{slug} still works alongside /api/v1/topics/search
        client().get().uri("/api/v1/topics/it-search-trappist-1e")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.slug").isEqualTo("it-search-trappist-1e");
    }

    @Test
    void returns200WithEmptyItemsForNoMatchAnd400ForInvalidQueries() {
        long category = db().insert("category", "slug", "it-search-cat", "name", "IT Category");
        insertPublishedTopic(category, "it-search-mars", "Mars Synthetic", "Synthetic entry.");

        client().get().uri(searchUri("zzzznomatch", null, null))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.items.length()").isEqualTo(0)
                .jsonPath("$.totalItems").isEqualTo(0)
                .jsonPath("$.totalPages").isEqualTo(0);

        // Missing q -> 400
        client().get().uri(searchUri(null, null, null))
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.type").isEqualTo("urn:exoverse:error:validation-failed");

        // Whitespace-only or 1-char after trim -> 400
        for (String invalid : List.of("   ", "\u00A0\u00A0", "a", " a ", "a".repeat(81))) {
            client().get().uri(searchUri(invalid, null, null))
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.type").isEqualTo("urn:exoverse:error:validation-failed");
        }

        // Out-of-bounds page and size -> 400
        client().get().uri(searchUri("mars", -1, 20)).exchange().expectStatus().isBadRequest();
        client().get().uri(searchUri("mars", 0, 0)).exchange().expectStatus().isBadRequest();
        client().get().uri(searchUri("mars", 0, 51)).exchange().expectStatus().isBadRequest();
    }

    @Test
    void paginatesDeterministicallyAcrossMultiplePages() {
        long category = db().insert("category", "slug", "it-search-paging", "name", "IT Paging");
        for (String letter : List.of("Alpha", "Beta", "Delta", "Epsilon", "Gamma")) {
            insertPublishedTopic(
                    category,
                    "it-search-kepler-" + letter.toLowerCase(),
                    "Kepler " + letter,
                    "Synthetic paging fixture " + letter);
        }

        TopicSearchPageDto page0 = client().get().uri(searchUri("Kepler", 0, 2))
                .exchange().expectStatus().isOk()
                .expectBody(TopicSearchPageDto.class).returnResult().getResponseBody();
        TopicSearchPageDto page1 = client().get().uri(searchUri("Kepler", 1, 2))
                .exchange().expectStatus().isOk()
                .expectBody(TopicSearchPageDto.class).returnResult().getResponseBody();
        TopicSearchPageDto page2 = client().get().uri(searchUri("Kepler", 2, 2))
                .exchange().expectStatus().isOk()
                .expectBody(TopicSearchPageDto.class).returnResult().getResponseBody();

        assertThat(page0).isNotNull();
        assertThat(page0.totalItems()).isEqualTo(5L);
        assertThat(page0.totalPages()).isEqualTo(3);
        assertThat(page0.items()).extracting(TopicSearchItemDto::name)
                .containsExactly("Kepler Alpha", "Kepler Beta");

        assertThat(page1).isNotNull();
        assertThat(page1.items()).extracting(TopicSearchItemDto::name)
                .containsExactly("Kepler Delta", "Kepler Epsilon");

        assertThat(page2).isNotNull();
        assertThat(page2.items()).extracting(TopicSearchItemDto::name)
                .containsExactly("Kepler Gamma");
    }

    @Test
    void measuresEndToEndHttpSearchLatencyUnder200MsOnSyntheticDataset() {
        long category = db().insert("category", "slug", "it-search-perf", "name", "IT Performance");
        // Seed 100 synthetic published topics and 202 synthetic aliases (exceeds Release 1's 30-topic
        // target by >3x to give a realistic local baseline)
        for (int i = 1; i <= 99; i++) {
            long topicId = insertPublishedTopic(
                    category,
                    "it-search-body-" + i,
                    "Synthetic Catalogue World " + i,
                    "Syntheticexoplanet entry " + i + " orbiting a synthetic star system.");
            db().insert("topic_alias", "topic_id", topicId, "alias", "SCW-" + i);
            db().insert("topic_alias", "topic_id", topicId, "alias", "Synthetic World " + i);
        }
        long trappist = insertPublishedTopic(
                category,
                "it-search-perf-trappist-1e",
                "TRAPPIST-1e",
                "Synthetic benchmark fixture for TRAPPIST-1e search.");
        db().insert("topic_alias", "topic_id", trappist, "alias", "TRAPPIST-1 e");
        db().insert("topic_alias", "topic_id", trappist, "alias", "trappist 1e");

        List<String> queries = List.of(
                "trappist",
                "TRAPPIST-1 e",
                "trappist-1e",
                "Synthetic Catalogue",
                "SCW-4",
                "zzzznomatch");

        // Warm up JIT, connection pool and HTTP client
        for (int i = 0; i < 12; i++) {
            client().get().uri(searchUri(queries.get(i % queries.size()), 0, 20))
                    .exchange().expectStatus().isOk();
        }

        List<Double> latenciesMs = new ArrayList<>(30);
        for (int i = 0; i < 30; i++) {
            URI uri = searchUri(queries.get(i % queries.size()), 0, 20);
            long startNanos = System.nanoTime();
            client().get().uri(uri).exchange().expectStatus().isOk();
            double elapsedMs = (System.nanoTime() - startNanos) / 1_000_000.0;
            latenciesMs.add(elapsedMs);
        }

        Collections.sort(latenciesMs);
        double minMs = latenciesMs.getFirst();
        double p50Ms = latenciesMs.get(latenciesMs.size() / 2);
        double p95Ms = latenciesMs.get((int) Math.ceil(latenciesMs.size() * 0.95) - 1);
        double maxMs = latenciesMs.getLast();

        log.info("F3.2 local HTTP search latency (100 synthetic topics, 202 aliases, 30 requests): "
                + "min={} ms, p50={} ms, p95={} ms, max={} ms",
                String.format("%.2f", minMs),
                String.format("%.2f", p50Ms),
                String.format("%.2f", p95Ms),
                String.format("%.2f", maxMs));

        assertThat(p50Ms).as("median search latency (ms)").isLessThan(200.0);
        assertThat(p95Ms).as("p95 search latency (ms)").isLessThan(200.0);
    }
}
