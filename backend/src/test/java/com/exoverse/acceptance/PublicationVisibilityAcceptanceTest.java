package com.exoverse.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import org.springframework.web.util.UriComponentsBuilder;

/**
 * M4 acceptance check "no DRAFT topic reachable" (Technical Blueprint v0.3 section 11, M4 acceptance;
 * Visitor plan M4 checks). Each endpoint has its own visibility tests; this class proves the gate across
 * every public endpoint against one mixed dataset, over real HTTP and Flyway-migrated MySQL 8.4.
 *
 * <p>The dataset wires a DRAFT topic and a RETIRED topic into a PUBLISHED one in every way the schema
 * allows: the same category, a shared name term and a shared alias, relationships in both directions
 * backed by a VERIFIED source (so only publication status can hide them), a published topic reachable
 * only through the draft one, and published experiences linked to them. Published topics act as positive
 * controls, so no assertion can pass on an empty response.
 *
 * <p>All rows are synthetic (slugs start with {@code acc-vis-}, no scientific content), are committed
 * because the server runs in its own thread, and are deleted after each test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PublicationVisibilityAcceptanceTest {

    private static final String PREFIX = "acc-vis-";
    private static final String DOI_PREFIX = "10.9999/acc-vis.";
    private static final String CATEGORY = PREFIX + "cat";

    /** P: the published topic everything hidden is wired into. */
    private static final String PUBLISHED = PREFIX + "published";
    /** P2: published, related to P (depth 1). */
    private static final String SECOND = PREFIX + "second";
    /** P3: published, related to P2 only (reached from P at depth 2). */
    private static final String THIRD = PREFIX + "third";
    /** Q: published, related only to the draft and retired topics, so never reachable from P's graph. */
    private static final String ISOLATED = PREFIX + "isolated";
    private static final String DRAFT = PREFIX + "draft";
    private static final String RETIRED = PREFIX + "retired";

    private static final String PUBLISHED_NAME = "Zyxquor Synthetic Published Topic";
    private static final String DRAFT_NAME = "Zyxquor Synthetic Draft Topic";
    private static final String RETIRED_NAME = "Zyxquor Synthetic Retired Topic";
    /** Name term shared by P, D and R. */
    private static final String SHARED_TERM = "Zyxquor";
    /** Alias stored on P, D and R. */
    private static final String SHARED_ALIAS = "Qorvath Shared Alias";
    /** Alias stored only on D and R. */
    private static final String HIDDEN_ALIAS = "Velmorrant";

    private static final String EXPERIENCE_HIDDEN_ONLY = PREFIX + "exp-hidden-only";
    private static final String EXPERIENCE_SHARED = PREFIX + "exp-shared";

    /** Text that must never appear in a 200 response body: the hidden topics' slugs, names and alias. */
    private static final List<String> HIDDEN_MARKERS = List.of(DRAFT, RETIRED, DRAFT_NAME, RETIRED_NAME, HIDDEN_ALIAS);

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
    private long relationshipType;

    @BeforeEach
    void insertMixedDataset() {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM topic WHERE slug LIKE 'acc-vis-%'", Integer.class))
                .isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM experience WHERE slug LIKE 'acc-vis-%'", Integer.class))
                .isZero();

        categoryId = db().insert("category", "slug", CATEGORY, "name", "Synthetic acceptance category");
        verifiedSource = db().insert("source", "reference_label", "Synthetic acc-vis source",
                "title", "Synthetic acceptance source", "source_type", "JOURNAL_ARTICLE",
                "doi", DOI_PREFIX + "verified", "verification_status", "VERIFIED");
        relationshipType = db().insert("relationship_type", "code", "ACC_VIS_TYPE", "label", "synthetic forward",
                "inverse_label", "synthetic inverse");

        long p = topic(PUBLISHED, PUBLISHED_NAME, "HYPOTHESIS", "PUBLISHED");
        long p2 = topic(SECOND, "Synthetic Second Published Topic", "OBSERVED", "PUBLISHED");
        long p3 = topic(THIRD, "Synthetic Third Published Topic", "OBSERVED", "PUBLISHED");
        long q = topic(ISOLATED, "Synthetic Isolated Published Topic", "OBSERVED", "PUBLISHED");
        // Same evidence label as P, so the evidence filter would return them if publication were ignored.
        long d = topic(DRAFT, DRAFT_NAME, "HYPOTHESIS", "DRAFT");
        long r = topic(RETIRED, RETIRED_NAME, "HYPOTHESIS", "RETIRED");

        for (long topic : List.of(p, d, r)) {
            db().insert("topic_alias", "topic_id", topic, "alias", SHARED_ALIAS);
            db().insert("topic_source", "topic_id", topic, "source_id", verifiedSource);
        }
        for (long topic : List.of(d, r)) {
            db().insert("topic_alias", "topic_id", topic, "alias", HIDDEN_ALIAS);
        }

        edge(p, d);
        edge(d, p);
        edge(p, r);
        edge(r, p);
        edge(d, q); // P -> D -> Q: Q must not appear at depth 2, because D is never in the frontier
        edge(q, r);
        edge(p, p2); // positive controls
        edge(p2, p3);

        // A published experience whose only topic is DRAFT, and one shared by P and the RETIRED topic.
        // Each topic keeps at most one published experience (the seed invariant).
        link(experience(EXPERIENCE_HIDDEN_ONLY), d);
        long shared = experience(EXPERIENCE_SHARED);
        link(shared, p);
        link(shared, r);
    }

    @AfterEach
    void cleanUp() {
        // Deleting an experience cascades to experience_topic; aliases and topic sources cascade with topics.
        jdbc.update("DELETE FROM experience WHERE slug LIKE 'acc-vis-%'");
        jdbc.update("DELETE FROM topic_relationship WHERE source_topic_id IN "
                + "(SELECT id FROM topic WHERE slug LIKE 'acc-vis-%') OR target_topic_id IN "
                + "(SELECT id FROM topic WHERE slug LIKE 'acc-vis-%')");
        jdbc.update("DELETE FROM relationship_type WHERE code LIKE 'ACC_VIS_%'");
        jdbc.update("DELETE FROM topic WHERE slug LIKE 'acc-vis-%'");
        jdbc.update("DELETE FROM source WHERE doi LIKE '" + DOI_PREFIX + "%'");
        jdbc.update("DELETE FROM category WHERE slug LIKE 'acc-vis-%'");
    }

    // ---- topic-rooted endpoints --------------------------------------------------------------

    @Test
    void draftAndRetiredSlugsAreNotFoundOnEveryTopicRootedEndpoint() {
        for (String slug : List.of(DRAFT, RETIRED)) {
            for (String path : List.of("/api/v1/topics/" + slug, "/api/v1/topics/" + slug + "/related",
                    "/api/v1/graph/" + slug, "/api/v1/graph/" + slug + "?depth=2")) {
                client().get().uri(path)
                        .exchange()
                        .expectStatus().isNotFound()
                        .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                        .expectBody()
                        .jsonPath("$.type").isEqualTo("urn:exoverse:error:topic-not-found");
            }
        }
        // Positive control: the same endpoints serve the published topic.
        for (String path : List.of("/api/v1/topics/" + PUBLISHED, "/api/v1/topics/" + PUBLISHED + "/related",
                "/api/v1/graph/" + PUBLISHED)) {
            client().get().uri(path).exchange().expectStatus().isOk();
        }
    }

    @Test
    void thePublishedTopicsDetailNamesNoHiddenTopicAndOffersItsPublishedExperience() {
        String body = ok("/api/v1/topics/" + PUBLISHED);

        assertNoHiddenTopic(body, "topic detail of P");
        assertThat((String) JsonPath.read(body, "$.slug")).isEqualTo(PUBLISHED);
        assertThat((String) JsonPath.read(body, "$.experience.slug")).isEqualTo(EXPERIENCE_SHARED);
        assertThat(strings(body, "$.sources[*].doi")).containsExactly(DOI_PREFIX + "verified");
    }

    // ---- lists, search and categories --------------------------------------------------------

    @Test
    void topicListsContainOnlyPublishedTopicsAndTheirTotalsCountOnlyThose() {
        String byCategory = ok("/api/v1/topics?category=" + CATEGORY + "&size=50");
        assertNoHiddenTopic(byCategory, "list by category");
        assertThat(slugs(byCategory)).containsExactlyInAnyOrder(PUBLISHED, SECOND, THIRD, ISOLATED);
        assertThat(((Number) JsonPath.read(byCategory, "$.totalItems")).longValue()).isEqualTo(4);

        String byCategoryAndEvidence = ok("/api/v1/topics?category=" + CATEGORY + "&evidence=HYPOTHESIS");
        assertNoHiddenTopic(byCategoryAndEvidence, "list by category and evidence");
        assertThat(slugs(byCategoryAndEvidence)).containsExactly(PUBLISHED);
        assertThat(((Number) JsonPath.read(byCategoryAndEvidence, "$.totalItems")).longValue()).isEqualTo(1);

        // Other test classes share this database, so the unfiltered lists are read page by page.
        assertThat(ownSlugsOnEveryPage("/api/v1/topics?size=50"))
                .containsExactlyInAnyOrder(PUBLISHED, SECOND, THIRD, ISOLATED);
        assertThat(ownSlugsOnEveryPage("/api/v1/topics?evidence=HYPOTHESIS&size=50"))
                .containsExactly(PUBLISHED);

        // Full-stack check of the list's page bounds (until now only covered by the @WebMvcTest).
        for (String query : List.of("size=51", "size=0", "page=-1")) {
            client().get().uri("/api/v1/topics?" + query).exchange()
                    .expectStatus().isBadRequest()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        }
    }

    @Test
    void searchReturnsOnlyThePublishedTopicForTheSharedNameTermAndAliases() {
        for (String query : List.of(SHARED_TERM, SHARED_ALIAS)) {
            String body = ok(search(query));
            assertNoHiddenTopic(body, "search '" + query + "'");
            assertThat(slugs(body)).as("search '%s'", query).containsExactly(PUBLISHED);
            assertThat(((Number) JsonPath.read(body, "$.totalItems")).longValue()).isEqualTo(1);
        }

        // The hidden topics' exact names: FULLTEXT also matches the published topics' shared words, so
        // only P being found and D and R being absent is asserted.
        for (String query : List.of(DRAFT_NAME, RETIRED_NAME)) {
            String body = ok(search(query));
            assertNoHiddenTopic(body, "search '" + query + "'");
            assertThat(slugs(body)).as("search '%s'", query).contains(PUBLISHED);
        }

        String hiddenAlias = ok(search(HIDDEN_ALIAS));
        assertNoHiddenTopic(hiddenAlias, "search by the hidden alias");
        assertThat(slugs(hiddenAlias)).isEmpty();
        assertThat(((Number) JsonPath.read(hiddenAlias, "$.totalItems")).longValue()).isZero();
    }

    @Test
    void theCategoryCountsOnlyItsPublishedTopics() {
        String body = ok("/api/v1/categories");

        assertNoHiddenTopic(body, "categories");
        List<Map<String, Object>> ours = JsonPath.read(body, "$.items[?(@.slug == '" + CATEGORY + "')]");
        assertThat(ours).hasSize(1);
        assertThat(((Number) ours.getFirst().get("publishedTopicCount")).longValue()).isEqualTo(4);
    }

    // ---- relationships -----------------------------------------------------------------------

    @Test
    void relatedTopicsAndTheGraphNeverReachOrPassThroughHiddenTopics() {
        String related = ok("/api/v1/topics/" + PUBLISHED + "/related?limit=25");
        assertNoHiddenTopic(related, "related of P");
        assertThat(slugs(related)).containsExactly(SECOND);

        String depthOne = ok("/api/v1/graph/" + PUBLISHED);
        assertNoHiddenTopic(depthOne, "graph of P, depth 1");
        assertThat(nodeSlugs(depthOne)).containsExactly(PUBLISHED, SECOND);
        assertThat((List<?>) JsonPath.read(depthOne, "$.edges")).hasSize(1);

        String depthTwo = ok("/api/v1/graph/" + PUBLISHED + "?depth=2");
        assertNoHiddenTopic(depthTwo, "graph of P, depth 2");
        // P3 proves depth 2 expands; Q, linked only through D and R, is never reached.
        assertThat(nodeSlugs(depthTwo)).containsExactly(PUBLISHED, SECOND, THIRD);
        assertThat(strings(depthTwo, "$.edges[*].from")).doesNotContain(ISOLATED);
        assertThat(strings(depthTwo, "$.edges[*].to")).doesNotContain(ISOLATED);
        assertThat((List<?>) JsonPath.read(depthTwo, "$.edges")).hasSize(2);
        assertThat((Boolean) JsonPath.read(depthTwo, "$.truncated")).isFalse();

        // Q itself is published, and its own neighbourhood holds only hidden topics.
        String isolated = ok("/api/v1/graph/" + ISOLATED + "?depth=2");
        assertNoHiddenTopic(isolated, "graph of Q, depth 2");
        assertThat(nodeSlugs(isolated)).containsExactly(ISOLATED);
        String isolatedRelated = ok("/api/v1/topics/" + ISOLATED + "/related");
        assertNoHiddenTopic(isolatedRelated, "related of Q");
        assertThat(slugs(isolatedRelated)).isEmpty();
    }

    // ---- experiences -------------------------------------------------------------------------

    @Test
    void experiencesLinkedToHiddenTopicsNeverNameThem() {
        // Published experience whose only linked topic is DRAFT. The docs do not say whether it should be
        // served (today it is, and its response carries no linked topics); only the absence of the hidden
        // topic is asserted, whatever the status.
        String hiddenOnly = client().get().uri("/api/v1/experiences/" + EXPERIENCE_HIDDEN_ONLY)
                .exchange()
                .expectBody(String.class)
                .returnResult().getResponseBody();
        assertThat(hiddenOnly).isNotNull();
        assertNoHiddenTopic(hiddenOnly, "experience linked only to D");

        String shared = ok("/api/v1/experiences/" + EXPERIENCE_SHARED);
        assertNoHiddenTopic(shared, "experience linked to P and R");
        assertThat((String) JsonPath.read(shared, "$.slug")).isEqualTo(EXPERIENCE_SHARED);
    }

    // ---- helpers -----------------------------------------------------------------------------

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    private SchemaFixture db() {
        return SchemaFixture.on(jdbc);
    }

    private long topic(String slug, String name, String evidence, String status) {
        return db().insert("topic", "slug", slug, "name", name, "category_id", categoryId,
                "short_description", "Synthetic acceptance-test row (not scientific data).",
                "evidence_label", evidence, "research_status", "NONE", "publication_status", status);
    }

    private void edge(long from, long to) {
        db().insert("topic_relationship", "source_topic_id", from, "target_topic_id", to,
                "relationship_type_id", relationshipType, "explanation", "Synthetic explanation.",
                "source_id", verifiedSource, "display_priority", 1);
    }

    private long experience(String slug) {
        return db().insert("experience", "slug", slug, "title", "Synthetic experience " + slug,
                "experience_type", "SYNTHETIC_TYPE", "evidence_label", "SPECULATIVE",
                "description", "Synthetic description.", "publication_status", "PUBLISHED");
    }

    private void link(long experience, long topic) {
        db().insert("experience_topic", "experience_id", experience, "topic_id", topic);
    }

    private URI search(String query) {
        return UriComponentsBuilder.fromUriString("http://localhost:" + port + "/api/v1/topics/search")
                .queryParam("q", query).queryParam("size", 50).build().encode().toUri();
    }

    private String ok(String path) {
        return ok(URI.create("http://localhost:" + port + path));
    }

    private String ok(URI uri) {
        String body = client().get().uri(uri).accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult().getResponseBody();
        assertThat(body).as("body of %s", uri).isNotNull();
        return body;
    }

    private static void assertNoHiddenTopic(String body, String what) {
        for (String marker : HIDDEN_MARKERS) {
            assertThat(body).as("%s must not mention '%s'", what, marker).doesNotContain(marker);
        }
    }

    /** A JSON path that selects strings; the target type is inferred, so no unchecked cast is needed. */
    private static List<String> strings(String body, String path) {
        return JsonPath.read(body, path);
    }

    private static List<String> slugs(String body) {
        return strings(body, "$.items[*].slug");
    }

    private static List<String> nodeSlugs(String body) {
        return strings(body, "$.nodes[*].slug");
    }

    /** This class's slugs from every page of a list, checking each page for hidden topics. */
    private List<String> ownSlugsOnEveryPage(String path) {
        List<String> own = new ArrayList<>();
        int totalPages;
        int page = 0;
        do {
            String body = ok(path + "&page=" + page);
            assertNoHiddenTopic(body, path + " page " + page);
            slugs(body).stream().filter(slug -> slug.startsWith(PREFIX)).forEach(own::add);
            totalPages = JsonPath.read(body, "$.totalPages");
            page++;
        } while (page < totalPages);
        return own;
    }
}
