package com.exoverse.seed;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.jayway.jsonpath.JsonPath;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * A rehearsal of the M4 exit gate, "10 topics published; every measurement sourced; no DRAFT topic
 * reachable" (Technical Blueprint v0.3 section 11), on the path the approved content will take: a topic
 * bundle and a relationship bundle, through the two seed loaders, read back over real HTTP.
 *
 * <p>It proves that the software can meet the gate. It does <b>not</b> meet it: the ten topics are
 * synthetic, and the gate needs ten that the owner has approved. That a DRAFT topic stays hidden is proved
 * by {@code PublicationVisibilityAcceptanceTest}; here every topic is published, as the loader requires.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class M4ExitGateRehearsalTest {

    private static final int TOPICS = 10;
    private static final int COLLECTIONS = 3;

    private static SeedReport topicsReport;
    private static SeedReport topicsAgainReport;
    private static SeedReport relationshipsReport;
    private static SeedReport relationshipsAgainReport;

    private static final DriverManagerDataSource DATABASE = seededDatabase();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", DATABASE::getUrl);
        registry.add("spring.datasource.username", DATABASE::getUsername);
        registry.add("spring.datasource.password", DATABASE::getPassword);
    }

    // ---- the synthetic content ---------------------------------------------------------------

    private static String slug(int i) {
        return i == 1 ? "synthetic-world" : "synthetic-world-" + i;
    }

    /** {@link SeedTestBundles#valid()}, grown to ten topics in three collections. */
    private static SeedTestBundles.Bundle tenTopics() {
        SeedTestBundles.Bundle bundle = SeedTestBundles.valid();
        for (int i = 2; i <= COLLECTIONS; i++) {
            bundle.list("categories").add(SeedTestBundles.map("slug", "synthetic-category-" + i,
                    "name", "Synthetic category " + i, "displayOrder", i));
        }
        for (int i = 2; i <= TOPICS; i++) {
            int collection = 1 + (i - 1) % COLLECTIONS;
            bundle.list("topics").add(SeedTestBundles.map("slug", slug(i), "name", "Synthetic World " + i,
                    "categorySlug", collection == 1 ? "synthetic-category" : "synthetic-category-" + collection,
                    "shortDescription", "A synthetic topic used only in tests.", "longDescription", null,
                    "evidenceLabel", i % 2 == 0 ? "THEORETICAL" : "HYPOTHESIS", "researchStatus", "NONE",
                    "researchStatusNote", null, "publicationStatus", "PUBLISHED",
                    "aliases", new ArrayList<>(List.of("synthetic designation " + i)),
                    "sourceIdentities", new ArrayList<>(List.of(SeedTestBundles.ID_A)),
                    "events", new ArrayList<>(), "approval", SeedTestBundles.approval()));
            if (i % 2 == 0) { // a topic may be published without measurements (curation checklist, section 6)
                Map<String, Object> measurement = SeedTestBundles.paperMeasurement("synthetic_radius",
                        SeedTestBundles.ID_B, "9" + i + "0.5", "Earth radii", true);
                measurement.put("topicSlug", slug(i));
                bundle.rehash(measurement);
                bundle.addMeasurement(measurement);
            }
        }
        return bundle;
    }

    /** A ring: each topic is linked to the next, and the last to the first. */
    private static Map<String, Object> ring() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        List<Map<String, Object>> edges = RelationshipTestBundles.edges(bundle);
        edges.clear();
        for (int i = 1; i <= TOPICS; i++) {
            Map<String, Object> edge = RelationshipTestBundles.edge(slug(i), slug(i % TOPICS + 1), "SYN_ORBITS",
                    "Synthetic explanation.", i);
            edge.put("sourceIdentity", SeedTestBundles.ID_A);
            edges.add(edge);
        }
        return bundle;
    }

    private static DriverManagerDataSource seededDatabase() {
        try {
            DriverManagerDataSource dataSource = (DriverManagerDataSource) MySqlTestDatabase.freshMigratedDataSource();
            Path directory = Files.createTempDirectory("synthetic-gate");
            Path fixtures = SeedTestFixtures.write(directory.resolve("fixtures"));
            SeedBundle topics = tenTopics().read(directory.resolve("topics"));
            RelationshipBundle relationships = RelationshipTestBundles.read(ring(), directory.resolve("relationships"));
            try (Connection connection = dataSource.getConnection()) {
                topicsReport = new SeedLoader(connection, fixtures).apply(topics);
                relationshipsReport = new RelationshipSeedLoader(connection).apply(relationships);
                // Again, as when a run is repeated because nobody is sure that it finished.
                topicsAgainReport = new SeedLoader(connection, fixtures).apply(topics);
                relationshipsAgainReport = new RelationshipSeedLoader(connection).apply(relationships);
            }
            return dataSource;
        } catch (Exception e) {
            throw new IllegalStateException("Could not seed the synthetic database", e);
        }
    }

    // ---- helpers -----------------------------------------------------------------------------

    private String get(String path) {
        String body = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build()
                .get().uri("/api/v1" + path).exchange()
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();
        assertThat(body).as(path).isNotNull();
        return body;
    }

    private static List<String> strings(String body, String path) {
        return JsonPath.read(body, path);
    }

    private static int number(String body, String path) {
        return JsonPath.<Number>read(body, path).intValue();
    }

    private List<String> published() {
        return strings(get("/topics"), "$.items[*].slug");
    }

    private static void assertNamesASource(Map<String, Object> source, String what) {
        assertThat(source).as("source of %s", what).isNotNull();
        assertThat((String) source.get("referenceLabel")).as("source label of %s", what).isNotBlank();
        assertThat(new Object[] {source.get("doi"), source.get("arxivId"), source.get("url")})
                .as("identifier of the source of %s", what).anyMatch(id -> id instanceof String text && !text.isBlank());
    }

    // ---- the gate ----------------------------------------------------------------------------

    @Test
    void tenTopicsArePublishedAndCanBeFoundInExploreByCollectionAndBySearch() {
        assertThat(published()).hasSize(TOPICS).doesNotHaveDuplicates();

        String categories = get("/categories");
        List<String> collections = strings(categories, "$.items[*].slug");
        assertThat(collections).hasSize(COLLECTIONS);
        Set<String> inCollections = new LinkedHashSet<>();
        for (int i = 0; i < COLLECTIONS; i++) {
            List<String> topics = strings(get("/topics?category=" + collections.get(i)), "$.items[*].slug");
            assertThat(topics).hasSize(number(categories, "$.items[" + i + "].publishedTopicCount")).isNotEmpty();
            inCollections.addAll(topics);
        }
        assertThat(inCollections).containsExactlyInAnyOrderElementsOf(published());

        // An alias that only one topic has leads to that topic first.
        assertThat(strings(get("/topics/search?q=synthetic designation 7"), "$.items[*].slug")).first().isEqualTo(slug(7));
    }

    @Test
    void everyTopicAndEveryMeasurementNamesItsSource() {
        int values = 0;
        for (String topic : published()) {
            String detail = get("/topics/" + topic);
            List<Map<String, Object>> sources = JsonPath.read(detail, "$.sources");
            assertThat(sources).as("sources of %s", topic).isNotEmpty();
            for (Map<String, Object> source : sources) {
                assertNamesASource(source, topic);
                assertThat(source.get("verificationStatus")).as("source of %s", topic).isEqualTo("VERIFIED");
            }
            List<Map<String, Object>> properties = JsonPath.read(detail, "$.keyProperties");
            for (Map<String, Object> property : properties) {
                String what = topic + " / " + property.get("key");
                @SuppressWarnings("unchecked")
                Map<String, Object> reference = (Map<String, Object>) property.get("reference");
                assertNamesASource(reference, what);
                assertThat((String) property.get("unit")).as("unit of %s", what).isNotBlank();
                assertThat(property.get("valueKind")).as("value kind of %s", what).isNotNull();
                assertThat(property.get("evidenceLabel")).as("evidence label of %s", what).isNotNull();
                values++;
            }
        }
        assertThat(values).as("values shown, so that the loop above checked something").isEqualTo(7);
    }

    @Test
    void theConnectionsJoinAllTenTopicsAndEachNamesItsSource() {
        for (String topic : published()) {
            List<Map<String, Object>> related = JsonPath.read(get("/topics/" + topic + "/related"), "$.items");
            assertThat(related).as("related topics of %s", topic).hasSize(2);
            for (Map<String, Object> item : related) {
                assertThat((String) item.get("explanation")).isNotBlank();
                @SuppressWarnings("unchecked")
                Map<String, Object> source = (Map<String, Object>) item.get("source");
                assertNamesASource(source, topic + " to " + item.get("slug"));
            }
        }
        String graph = get("/graph/" + slug(1) + "?depth=2");
        assertThat(strings(graph, "$.nodes[*].slug"))
                .containsExactlyInAnyOrder(slug(1), slug(2), slug(3), slug(9), slug(10));
        assertThat(JsonPath.<Boolean>read(graph, "$.truncated")).isFalse();
    }

    @Test
    void loadingTheSameBundlesAgainChangesNothing() {
        assertThat(topicsReport.inserted("topic")).isEqualTo(TOPICS);
        assertThat(relationshipsReport.inserted("topic_relationship")).isEqualTo(TOPICS);

        assertThat(topicsAgainReport.inserted()).isZero();
        assertThat(topicsAgainReport.unchanged()).isEqualTo(topicsReport.inserted());
        assertThat(relationshipsAgainReport.inserted()).isZero();
        assertThat(relationshipsAgainReport.unchanged()).isEqualTo(relationshipsReport.inserted());
    }
}
