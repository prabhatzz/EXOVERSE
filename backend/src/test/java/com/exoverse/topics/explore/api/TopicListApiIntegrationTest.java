package com.exoverse.topics.explore.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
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
 * Full-stack HTTP test for {@code GET /api/v1/topics} against Flyway-migrated MySQL 8.4. All rows use
 * the {@code it-topic-list-} prefix, are synthetic, and are deleted after each test. Other test classes
 * share this database, so the assertions filter by this class's own category or slugs.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TopicListApiIntegrationTest {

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
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM category WHERE slug LIKE 'it-topic-list-%'",
                Integer.class)).isZero();
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM topic WHERE slug LIKE 'it-topic-list-%'");
        jdbc.update("DELETE FROM category WHERE slug LIKE 'it-topic-list-%'");
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    private long category(String slug) {
        return SchemaFixture.on(jdbc).insert("category", "slug", slug, "name", "IT " + slug);
    }

    private void topic(long categoryId, String slug, String name, String status) {
        topic(categoryId, slug, name, status, "OBSERVED");
    }

    private void topic(long categoryId, String slug, String name, String status, String evidence) {
        SchemaFixture.on(jdbc).insert("topic", "slug", slug, "name", name, "category_id", categoryId,
                "evidence_label", evidence, "publication_status", status);
    }

    private TopicSearchPageDto get(String uri) {
        return client().get().uri(uri).accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody(TopicSearchPageDto.class)
                .returnResult().getResponseBody();
    }

    @Test
    void pagesThroughOneCategorysPublishedTopicsInNameOrder() {
        long listed = category("it-topic-list-cat");
        long other = category("it-topic-list-other");
        topic(listed, "it-topic-list-c", "IT Gamma", "PUBLISHED");
        topic(listed, "it-topic-list-a", "IT Alpha", "PUBLISHED");
        topic(listed, "it-topic-list-b", "IT Beta", "PUBLISHED");
        topic(listed, "it-topic-list-draft", "IT Aardvark", "DRAFT");
        topic(other, "it-topic-list-elsewhere", "IT Elsewhere", "PUBLISHED");

        TopicSearchPageDto first = get("/api/v1/topics?category=it-topic-list-cat&size=2");
        assertThat(first).isNotNull();
        assertThat(first.items()).extracting(TopicSearchItemDto::slug).containsExactly("it-topic-list-a", "it-topic-list-b");
        assertThat(first.items().getFirst().category().slug()).isEqualTo("it-topic-list-cat");
        assertThat(first.totalItems()).isEqualTo(3);
        assertThat(first.totalPages()).isEqualTo(2);

        TopicSearchPageDto second = get("/api/v1/topics?category=it-topic-list-cat&size=2&page=1");
        assertThat(second).isNotNull();
        assertThat(second.items()).extracting(TopicSearchItemDto::slug).containsExactly("it-topic-list-c");
        assertThat(second.page()).isEqualTo(1);
    }

    @Test
    void theUnfilteredListIncludesPublishedTopicsOfEveryCategoryOnly() {
        long first = category("it-topic-list-one");
        long second = category("it-topic-list-two");
        topic(first, "it-topic-list-p1", "IT P1", "PUBLISHED");
        topic(second, "it-topic-list-p2", "IT P2", "PUBLISHED");
        topic(second, "it-topic-list-retired", "IT R", "RETIRED");

        TopicSearchPageDto page = get("/api/v1/topics?size=50");
        assertThat(page).isNotNull();
        assertThat(page.items()).extracting(TopicSearchItemDto::slug).filteredOn(slug -> slug.startsWith("it-topic-list-"))
                .containsExactly("it-topic-list-p1", "it-topic-list-p2");
    }

    @Test
    void aKnownCategoryWithoutPublishedTopicsIsAnEmptyPage() {
        long empty = category("it-topic-list-empty");
        topic(empty, "it-topic-list-only-draft", "IT Draft", "DRAFT");

        TopicSearchPageDto page = get("/api/v1/topics?category=it-topic-list-empty");
        assertThat(page).isNotNull();
        assertThat(page.items()).isEmpty();
        assertThat(page.totalItems()).isZero();
    }

    /** Blueprint v0.3 section 7: category must be a known code, else 400, whether unknown or malformed. */
    @Test
    void anUnknownCategoryAndAMalformedOneAreBoth400ValidationProblems() {
        for (String query : new String[] {"category=it-topic-list-missing",
                "category=it-topic-list-missing&evidence=OBSERVED",
                "category=it-topic-list-missing&page=3",
                "category=it-topic-list-missing&evidence=HYPOTHESIS&page=2&size=5"}) {
            client().get().uri("/api/v1/topics?" + query).exchange()
                    .expectStatus().isBadRequest()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                    .expectBody()
                    .jsonPath("$.type").isEqualTo("urn:exoverse:error:validation-failed")
                    .jsonPath("$.title").isEqualTo("Validation Failed")
                    .jsonPath("$.status").isEqualTo(400)
                    .jsonPath("$.errors[0].field").isEqualTo("category")
                    .jsonPath("$.errors[0].message").isEqualTo("must be the slug of an existing collection");
        }

        client().get().uri("/api/v1/topics?category=Not_A_Slug").exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.type").isEqualTo("urn:exoverse:error:validation-failed")
                .jsonPath("$.errors[0].field").isEqualTo("category");
    }

    @Test
    void coexistsWithTheSearchAndTopicEndpoints() {
        long listed = category("it-topic-list-routes");
        topic(listed, "it-topic-list-route", "IT Route World", "PUBLISHED");

        client().get().uri("/api/v1/topics/it-topic-list-route").exchange().expectStatus().isOk()
                .expectBody().jsonPath("$.slug").isEqualTo("it-topic-list-route");
        client().get().uri("/api/v1/topics/search?q=IT Route World").exchange().expectStatus().isOk();
    }

    @Test
    void filtersByEvidenceAloneAndWithACategoryAcrossPagesWithMatchingTotals() {
        long listed = category("it-topic-list-ev");
        long other = category("it-topic-list-ev-other");
        topic(listed, "it-topic-list-ev-h1", "IT Ev H1", "PUBLISHED", "HYPOTHESIS");
        topic(listed, "it-topic-list-ev-h2", "IT Ev H2", "PUBLISHED", "HYPOTHESIS");
        topic(listed, "it-topic-list-ev-h3", "IT Ev H3", "PUBLISHED", "HYPOTHESIS");
        topic(listed, "it-topic-list-ev-hd", "IT Ev H0 draft", "DRAFT", "HYPOTHESIS");
        topic(listed, "it-topic-list-ev-o1", "IT Ev O1", "PUBLISHED", "OBSERVED");
        topic(other, "it-topic-list-ev-h4", "IT Ev H4", "PUBLISHED", "HYPOTHESIS");

        TopicSearchPageDto first = get("/api/v1/topics?category=it-topic-list-ev&evidence=HYPOTHESIS&size=2");
        assertThat(first).isNotNull();
        assertThat(first.items()).extracting(TopicSearchItemDto::slug)
                .containsExactly("it-topic-list-ev-h1", "it-topic-list-ev-h2");
        assertThat(first.totalItems()).isEqualTo(3);
        assertThat(first.totalPages()).isEqualTo(2);

        TopicSearchPageDto second = get("/api/v1/topics?category=it-topic-list-ev&evidence=HYPOTHESIS&size=2&page=1");
        assertThat(second).isNotNull();
        assertThat(second.items()).extracting(TopicSearchItemDto::slug).containsExactly("it-topic-list-ev-h3");
        assertThat(second.totalItems()).isEqualTo(3);

        TopicSearchPageDto evidenceOnly = get("/api/v1/topics?evidence=HYPOTHESIS&size=50");
        assertThat(evidenceOnly).isNotNull();
        assertThat(evidenceOnly.items()).allSatisfy(item -> assertThat(item.evidenceLabel().name()).isEqualTo("HYPOTHESIS"));
        assertThat(evidenceOnly.items()).extracting(TopicSearchItemDto::slug)
                .filteredOn(slug -> slug.startsWith("it-topic-list-ev-"))
                .containsExactly("it-topic-list-ev-h1", "it-topic-list-ev-h2", "it-topic-list-ev-h3", "it-topic-list-ev-h4");

        TopicSearchPageDto none = get("/api/v1/topics?category=it-topic-list-ev-other&evidence=OBSERVED");
        assertThat(none).isNotNull();
        assertThat(none.items()).isEmpty();
        assertThat(none.totalItems()).isZero();

        TopicSearchPageDto unfiltered = get("/api/v1/topics?category=it-topic-list-ev");
        assertThat(unfiltered).isNotNull();
        assertThat(unfiltered.totalItems()).isEqualTo(4);
    }

    @Test
    void anUnknownEvidenceLabelIsA400AndSoIsAnUnknownCategory() {
        client().get().uri("/api/v1/topics?evidence=PROVEN").exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.type").isEqualTo("urn:exoverse:error:validation-failed")
                .jsonPath("$.errors[0].field").isEqualTo("evidence");

        client().get().uri("/api/v1/topics?category=it-topic-list-missing&evidence=OBSERVED").exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.type").isEqualTo("urn:exoverse:error:validation-failed")
                .jsonPath("$.errors[0].field").isEqualTo("category");
    }
}
