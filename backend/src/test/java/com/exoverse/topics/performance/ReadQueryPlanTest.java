package com.exoverse.topics.performance;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.RealisticDataset;
import com.exoverse.topics.category.repository.JdbcCategorySummaryRepository;
import com.exoverse.topics.graph.repository.JdbcGraphRepository;
import com.exoverse.topics.related.repository.JdbcRelatedTopicsRepository;
import com.exoverse.topics.search.repository.JdbcTopicSearchRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * The M4 query plans at realistic volume (performance document, section 12: "relationship query plans").
 * Each repository's own test checks its results on a few rows; this one checks what the queries cost on
 * {@link RealisticDataset}: the index MySQL chooses, and how many rows it examines to answer.
 */
class ReadQueryPlanTest {

    private static final Logger log = LoggerFactory.getLogger(ReadQueryPlanTest.class);

    private static RealisticDataset data;
    private static NamedParameterJdbcTemplate jdbc;

    @BeforeAll
    static void load() {
        data = RealisticDataset.create();
        jdbc = new NamedParameterJdbcTemplate(data.jdbc);
    }

    private static long id(String slug) {
        return data.jdbc.queryForObject("SELECT id FROM topic WHERE slug = ?", Long.class, slug);
    }

    private static List<Map<String, Object>> plan(String name, String sql, MapSqlParameterSource params) {
        List<Map<String, Object>> plan = jdbc.queryForList("EXPLAIN " + sql, params);
        log.info("M4 plan ({}): {}", name, plan.stream().map(row -> row.get("table") + "=" + access(row)
                + " rows " + row.get("rows") + " [" + row.get("Extra") + "]").toList());
        return plan;
    }

    private static String access(Map<String, Object> row) {
        return row.get("type") + ":" + row.get("key");
    }

    private static List<String> accessTo(String table, List<Map<String, Object>> plan) {
        return plan.stream().filter(row -> table.equals(row.get("table"))).map(ReadQueryPlanTest::access).toList();
    }

    private static long rowsRead(String name, String sql, MapSqlParameterSource params) {
        long read = data.rowsReadBy(session -> session.queryForList(sql, params));
        log.info("M4 cost ({}): {} rows read", name, read);
        return read;
    }

    @Test
    void relatedTopicsReadOnlyTheTopicsOwnRelationshipsInBothDirections() {
        MapSqlParameterSource ordinary = new MapSqlParameterSource("topicId", id(RealisticDataset.ORDINARY)).addValue("limit", 25);
        List<Map<String, Object>> plan = plan("related", JdbcRelatedTopicsRepository.RELATED_SQL, ordinary);

        assertThat(accessTo("tr", plan)).hasSize(2).allMatch(access -> access.startsWith("ref:"))
                .anyMatch(access -> access.equals("ref:idx_rel_target"))
                .anyMatch(access -> access.equals("ref:idx_rel_source_priority") || access.equals("ref:uk_rel_edge"));
        // Everything joined to a relationship is one row, by primary key.
        for (String joined : List.of("t", "s")) {
            assertThat(accessTo(joined, plan)).as(joined).containsExactly("eq_ref:PRIMARY", "eq_ref:PRIMARY");
        }

        // Six relationships of 6,300; each costs a few rows, the hub's 300 cost in proportion.
        assertThat(rowsRead("related, 6 connections", JdbcRelatedTopicsRepository.RELATED_SQL, ordinary)).isLessThan(100);
        assertThat(rowsRead("related, hub", JdbcRelatedTopicsRepository.RELATED_SQL,
                new MapSqlParameterSource("topicId", id(RealisticDataset.HUB)).addValue("limit", 25)))
                .isLessThan(RealisticDataset.HUB_LINKS * 10L);
    }

    @Test
    void theGraphsSecondLevelReadsOnlyItsFrontiersRelationships() {
        List<Long> frontier = data.jdbc.queryForList("SELECT id FROM topic WHERE slug > ? AND publication_status = 'PUBLISHED' "
                + "ORDER BY slug LIMIT 24", Long.class, RealisticDataset.ORDINARY); // the most the service asks for
        MapSqlParameterSource params = new MapSqlParameterSource("topicIds", frontier);
        List<Map<String, Object>> plan = plan("graph, 24 topics", JdbcGraphRepository.VISIBLE_RELATIONSHIPS_SQL, params);

        assertThat(accessTo("tr", plan)).hasSize(2).allMatch(access -> access.startsWith("range:"));
        assertThat(rowsRead("graph, 24 topics", JdbcGraphRepository.VISIBLE_RELATIONSHIPS_SQL, params)).isLessThan(24 * 6 * 10L);
    }

    @Test
    void collectionCountsAreReadFromTheIndexAlone() {
        List<Map<String, Object>> plan = plan("collections", JdbcCategorySummaryRepository.CATEGORY_SUMMARIES_SQL, new MapSqlParameterSource());

        assertThat(accessTo("t", plan)).containsExactly("ref:idx_topic_category_status_name");
        assertThat(plan.stream().filter(row -> "t".equals(row.get("table"))).map(row -> String.valueOf(row.get("Extra"))))
                .allMatch(extra -> extra.contains("Using index"));
        // Each published topic once in the index and at most once more while grouping.
        assertThat(rowsRead("collections", JdbcCategorySummaryRepository.CATEGORY_SUMMARIES_SQL, new MapSqlParameterSource()))
                .isLessThan(2L * RealisticDataset.TOPICS + 100);
    }

    /**
     * The exact and the prefix match each read every name and every alias once, from an index and never from
     * the table. JdbcTopicSearchRepository records why there is still no index on the alias alone.
     */
    @Test
    void searchUsesTheFulltextIndexesAndReadsAliasesFromAnIndex() {
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("query", RealisticDataset.COMMON_WORD)
                .addValue("prefix", RealisticDataset.COMMON_WORD + "%").addValue("size", 20).addValue("offset", 0L);
        for (String sql : List.of(JdbcTopicSearchRepository.SEARCH_PAGE_SQL, JdbcTopicSearchRepository.COUNT_MATCHING_SQL)) {
            List<Map<String, Object>> plan = plan("search", sql, params);
            assertThat(plan.stream().map(ReadQueryPlanTest::access))
                    .contains("fulltext:ft_topic_name_short_desc", "fulltext:ft_topic_alias_alias");
            assertThat(accessTo("ta", plan)).noneMatch(access -> access.startsWith("ALL:"));
            long scans = 2L * (RealisticDataset.TOPICS + RealisticDataset.ALIASES);
            // The lower bound proves that the counter sees what the UNION's branches read.
            assertThat(rowsRead("search", sql, params)).isBetween(scans, scans + RealisticDataset.TOPICS);
        }
    }
}
