package com.exoverse.topics.performance;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.RealisticDataset;
import com.exoverse.support.RealisticDataset.Executed;
import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * The public read API over real HTTP on {@link RealisticDataset} (performance document, section 12: M4
 * "pagination" and "realistic dataset tests"): paging loses and repeats nothing, every response stays
 * bounded, and the number of queries does not grow with the data. The database is private to this class.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class RealisticVolumeApiTest {

    private static final RealisticDataset DATA = RealisticDataset.create();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        DriverManagerDataSource dataSource = (DriverManagerDataSource) DATA.dataSource;
        registry.add("spring.datasource.url", dataSource::getUrl);
        registry.add("spring.datasource.username", dataSource::getUsername);
        registry.add("spring.datasource.password", dataSource::getPassword);
    }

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

    // ---- pagination --------------------------------------------------------------------------

    /**
     * Every name is shared by two topics, so an order by name alone could repeat one across a page boundary
     * and lose the other. An odd page size makes boundaries fall between the two.
     */
    @ParameterizedTest(name = "{0} by {2}")
    @CsvSource(delimiter = '|', textBlock = """
            /topics?                                               | TRUE                                                    | 50
            /topics?                                               | TRUE                                                    | 37
            /topics?category=syn-collection-1                      | c.slug = 'syn-collection-1'                             | 49
            /topics?category=syn-collection-5                      | c.slug = 'syn-collection-5'                             | 7
            /topics?evidence=HYPOTHESIS                            | t.evidence_label = 'HYPOTHESIS'                         | 33
            /topics?category=syn-collection-1&evidence=SPECULATIVE | c.slug = 'syn-collection-1' AND t.evidence_label = 'SPECULATIVE' | 9
            """)
    void everyPageTogetherIsTheWholeListInOrder(String path, String condition, int size) {
        List<String> expected = DATA.jdbc.queryForList("SELECT t.slug FROM topic t JOIN category c ON c.id = t.category_id "
                + "WHERE t.publication_status = 'PUBLISHED' AND " + condition + " ORDER BY t.name, t.slug", String.class);
        assertThat(expected).hasSizeGreaterThan(2 * size); // or there is nothing to page through

        assertThat(allPages(path, size, expected.size())).containsExactlyElementsOf(expected);
    }

    @Test
    void everyPageOfASearchTogetherIsEveryMatchOnce() {
        List<String> expected = DATA.jdbc.queryForList("SELECT slug FROM topic WHERE publication_status = 'PUBLISHED' "
                + "AND short_description LIKE ?", String.class, "%" + RealisticDataset.COMMON_WORD + "%");
        assertThat(expected).hasSizeGreaterThan(100);

        assertThat(allPages("/topics/search?q=" + RealisticDataset.COMMON_WORD, 27, expected.size()))
                .doesNotHaveDuplicates().containsExactlyInAnyOrderElementsOf(expected);
    }

    private List<String> allPages(String path, int size, int total) {
        int pages = (total + size - 1) / size;
        List<String> slugs = new ArrayList<>();
        for (int page = 0; page <= pages; page++) { // one past the end
            String body = get(path + (path.endsWith("?") ? "" : "&") + "size=" + size + "&page=" + page);
            List<String> items = strings(body, "$.items[*].slug");
            assertThat(items).as("page %d", page)
                    .hasSize(page < pages - 1 ? size : page == pages ? 0 : total - size * (pages - 1));
            assertThat(number(body, "$.totalItems")).as("total on page %d", page).isEqualTo(total);
            assertThat(number(body, "$.totalPages")).as("pages on page %d", page).isEqualTo(pages);
            slugs.addAll(items);
        }
        return slugs;
    }

    @Test
    void collectionCountsAgreeWithTheListsTheyLeadTo() {
        String categories = get("/categories");
        List<String> slugs = strings(categories, "$.items[*].slug");
        assertThat(slugs).hasSize(8);
        for (int i = 0; i < slugs.size(); i++) {
            assertThat(number(get("/topics?size=1&category=" + slugs.get(i)), "$.totalItems")).as(slugs.get(i))
                    .isEqualTo(number(categories, "$.items[" + i + "].publishedTopicCount"));
        }
        assertThat(number(get("/topics?category=" + RealisticDataset.EMPTY_CATEGORY), "$.totalItems")).isZero();
    }

    // ---- bounds ------------------------------------------------------------------------------

    @Test
    void aTopicWithHundredsOfConnectionsStillGetsABoundedAnswer() {
        assertThat(strings(get("/topics/" + RealisticDataset.HUB + "/related"), "$.items[*].slug")).hasSize(10);
        assertThat(strings(get("/topics/" + RealisticDataset.HUB + "/related?limit=25"), "$.items[*].slug")).hasSize(25);
        for (int depth = 1; depth <= 2; depth++) {
            String graph = get("/graph/" + RealisticDataset.HUB + "?depth=" + depth);
            List<String> nodes = strings(graph, "$.nodes[*].slug");
            assertThat(nodes).hasSize(25).doesNotHaveDuplicates();
            assertThat(JsonPath.<Boolean>read(graph, "$.truncated")).as("says that some are left out").isTrue();
            assertThat(nodes).containsAll(strings(graph, "$.edges[*].from")).containsAll(strings(graph, "$.edges[*].to"));
        }
        assertThat(JsonPath.<Boolean>read(get("/graph/" + RealisticDataset.ORDINARY), "$.truncated")).isFalse();
    }

    // ---- query counts ------------------------------------------------------------------------

    /** The same few queries whether a response holds one row or its most, and for the hub as for any topic. */
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
        "/categories, 1",
        "/topics?size=1, 2",
        "/topics?size=50, 2",
        "/topics?size=50&page=30, 2",
        "/topics/search?q=lanternlike&size=1, 2",
        "/topics/search?q=lanternlike&size=50, 2",
        "/topics/syn-topic-1003/related?limit=1, 2",
        "/topics/syn-topic-1003/related?limit=25, 2",
        "/topics/syn-topic-0002/related?limit=25, 2",
        "/graph/syn-topic-1003?depth=1, 2",
        "/graph/syn-topic-1003?depth=2, 3",
        "/graph/syn-topic-0002?depth=2, 3",
    })
    void theNumberOfQueriesDoesNotGrowWithTheData(String path, int queries) {
        assertThat(queries(path)).as(path).isEqualTo(queries);
    }

    @Test
    void aTopicPageTakesTheSameQueriesHoweverManyValuesItHas() {
        String bare = "syn-topic-1005";
        assertThat(DATA.jdbc.update("DELETE m FROM topic_measurement m JOIN topic t ON t.id = m.topic_id "
                + "WHERE t.slug = ? AND m.value_number > t.id + 0.1", bare)).isEqualTo(4);
        assertThat(strings(get("/topics/" + bare), "$.keyProperties[*].key")).hasSize(1);
        assertThat(strings(get("/topics/" + RealisticDataset.ORDINARY), "$.keyProperties[*].key")).hasSize(5);

        assertThat(queries("/topics/" + RealisticDataset.ORDINARY)).isEqualTo(queries("/topics/" + bare)).isPositive();
    }

    private long queries(String path) {
        List<Executed> selects = DATA.selectsOf(() -> get(path));
        return selects.stream().mapToLong(Executed::times).sum();
    }
}
