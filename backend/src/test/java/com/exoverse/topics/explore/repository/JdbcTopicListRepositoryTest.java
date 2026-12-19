package com.exoverse.topics.explore.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Verifies the topic list SQL against real MySQL 8.4 (a private Flyway-migrated database): published
 * topics only, deterministic order, the category filter, paging, counts and the index plan. All data is
 * synthetic.
 */
class JdbcTopicListRepositoryTest {

    private static final Logger log = LoggerFactory.getLogger(JdbcTopicListRepositoryTest.class);

    private static JdbcTemplate jdbc;
    private static NamedParameterJdbcTemplate namedJdbc;
    private static SchemaFixture db;
    private static JdbcTopicListRepository repository;

    private long rocky;
    private long gaseous;

    @BeforeAll
    static void migrateOnce() {
        DataSource dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        namedJdbc = new NamedParameterJdbcTemplate(jdbc);
        db = SchemaFixture.on(jdbc);
        repository = new JdbcTopicListRepository(namedJdbc);
    }

    @BeforeEach
    void resetTables() {
        jdbc.update("DELETE FROM topic");
        jdbc.update("DELETE FROM category");
        rocky = db.insert("category", "slug", "syn-rocky", "name", "Synthetic rocky");
        gaseous = db.insert("category", "slug", "syn-gaseous", "name", "Synthetic gaseous");
    }

    private void topic(long categoryId, String slug, String name, String status) {
        topic(categoryId, slug, name, status, EvidenceLabel.THEORETICAL);
    }

    private void topic(long categoryId, String slug, String name, String status, EvidenceLabel evidence) {
        db.insert("topic", "slug", slug, "name", name, "category_id", categoryId,
                "short_description", "Synthetic hook of " + slug,
                "evidence_label", evidence.name(), "research_status", "UNDER_INVESTIGATION",
                "publication_status", status);
    }

    private static List<String> slugs(List<TopicSearchItemDto> items) {
        return items.stream().map(TopicSearchItemDto::slug).toList();
    }

    @Test
    void mapsEveryFieldOfAPublishedTopic() {
        topic(rocky, "syn-a", "Synthetic A", "PUBLISHED");

        assertThat(repository.findPublishedPage(null, null, 20, 0)).containsExactly(new TopicSearchItemDto(
                "syn-a", "Synthetic A", new CategoryDto("syn-rocky", "Synthetic rocky"), "Synthetic hook of syn-a",
                EvidenceLabel.THEORETICAL, ResearchStatus.UNDER_INVESTIGATION));
    }

    @Test
    void listsOnlyPublishedTopicsOrderedByNameThenSlug() {
        topic(rocky, "syn-b2", "Beta", "PUBLISHED");
        topic(gaseous, "syn-a", "Alpha", "PUBLISHED");
        topic(rocky, "syn-b1", "Beta", "PUBLISHED");
        topic(rocky, "syn-draft", "Aardvark draft", "DRAFT");
        topic(gaseous, "syn-retired", "Aardvark retired", "RETIRED");

        assertThat(slugs(repository.findPublishedPage(null, null, 20, 0))).containsExactly("syn-a", "syn-b1", "syn-b2");
        assertThat(repository.countPublished(null, null)).isEqualTo(3);
    }

    @Test
    void filtersByCategory() {
        topic(rocky, "syn-r1", "Rocky one", "PUBLISHED");
        topic(rocky, "syn-r2", "Rocky two", "PUBLISHED");
        topic(rocky, "syn-r-draft", "Rocky draft", "DRAFT");
        topic(gaseous, "syn-g1", "Gaseous one", "PUBLISHED");

        assertThat(slugs(repository.findPublishedPage("syn-rocky", null, 20, 0))).containsExactly("syn-r1", "syn-r2");
        assertThat(repository.countPublished("syn-rocky", null)).isEqualTo(2);
        assertThat(slugs(repository.findPublishedPage("syn-gaseous", null, 20, 0))).containsExactly("syn-g1");
        assertThat(repository.findPublishedPage("syn-unknown", null, 20, 0)).isEmpty();
        assertThat(repository.countPublished("syn-unknown", null)).isZero();
    }

    @Test
    void pagesWithLimitAndOffset() {
        for (int i = 1; i <= 5; i++) {
            topic(rocky, "syn-" + i, "Synthetic " + i, "PUBLISHED");
        }

        assertThat(slugs(repository.findPublishedPage("syn-rocky", null, 2, 0))).containsExactly("syn-1", "syn-2");
        assertThat(slugs(repository.findPublishedPage("syn-rocky", null, 2, 2))).containsExactly("syn-3", "syn-4");
        assertThat(slugs(repository.findPublishedPage("syn-rocky", null, 2, 4))).containsExactly("syn-5");
        assertThat(repository.findPublishedPage("syn-rocky", null, 2, 6)).isEmpty();
    }

    @Test
    void knowsWhichCategoriesExistWhetherOrNotTheyHaveTopics() {
        assertThat(repository.categoryExists("syn-rocky")).isTrue();
        assertThat(repository.categoryExists("syn-unknown")).isFalse();
    }

    @Test
    void theCategoryListUsesTheCategoryStatusNameIndex() {
        for (int c = 1; c <= 6; c++) {
            long category = db.insert("category", "slug", "syn-explain-" + c, "name", "Synthetic explain " + c);
            for (int i = 1; i <= 20; i++) {
                topic(category, "syn-explain-" + c + "-" + i, "Synthetic body " + c + "-" + i, i % 4 == 0 ? "DRAFT" : "PUBLISHED");
            }
        }
        jdbc.execute("ANALYZE TABLE topic, category");
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("category", "syn-explain-3").addValue("size", 20).addValue("offset", 0L);

        List<String> pageKeys = keys(JdbcTopicListRepository.PAGE_IN_CATEGORY_SQL, params);
        List<String> countKeys = keys(JdbcTopicListRepository.COUNT_IN_CATEGORY_SQL, params);
        log.info("M4 topic list EXPLAIN keys (category page): {}", pageKeys);
        log.info("M4 topic list EXPLAIN keys (category count): {}", countKeys);
        log.info("M4 topic list EXPLAIN keys (all page): {}", keys(JdbcTopicListRepository.PAGE_ALL_SQL, params));

        assertThat(pageKeys).contains("const:uk_category_slug", "ref:idx_topic_category_status_name");
        assertThat(countKeys).contains("const:uk_category_slug", "ref:idx_topic_category_status_name");
    }

    // ---- the evidence filter ----------------------------------------------------------------

    @Test
    void filtersByEachEvidenceLabelAndCountsTheSameSet() {
        for (EvidenceLabel evidence : EvidenceLabel.values()) {
            String slug = "syn-" + evidence.name().toLowerCase();
            topic(rocky, slug, "Synthetic A " + evidence.name(), "PUBLISHED", evidence);
            topic(gaseous, slug + "-g", "Synthetic B " + evidence.name(), "PUBLISHED", evidence);
            topic(rocky, slug + "-draft", "Synthetic draft " + evidence.name(), "DRAFT", evidence);
            topic(rocky, slug + "-retired", "Synthetic retired " + evidence.name(), "RETIRED", evidence);
        }

        for (EvidenceLabel evidence : EvidenceLabel.values()) {
            String slug = "syn-" + evidence.name().toLowerCase();
            List<TopicSearchItemDto> page = repository.findPublishedPage(null, evidence, 20, 0);
            assertThat(slugs(page)).as(evidence.name()).containsExactly(slug, slug + "-g");
            assertThat(page).allSatisfy(item -> assertThat(item.evidenceLabel()).isEqualTo(evidence));
            assertThat(repository.countPublished(null, evidence)).isEqualTo(2);
        }
        assertThat(repository.countPublished(null, null)).isEqualTo(10);
    }

    @Test
    void combinesTheCategoryAndTheEvidenceLabel() {
        topic(rocky, "syn-r-obs", "Rocky observed", "PUBLISHED", EvidenceLabel.OBSERVED);
        topic(rocky, "syn-r-hyp", "Rocky hypothesis", "PUBLISHED", EvidenceLabel.HYPOTHESIS);
        topic(rocky, "syn-r-hyp-draft", "Rocky hypothesis draft", "DRAFT", EvidenceLabel.HYPOTHESIS);
        topic(gaseous, "syn-g-hyp", "Gaseous hypothesis", "PUBLISHED", EvidenceLabel.HYPOTHESIS);

        assertThat(slugs(repository.findPublishedPage("syn-rocky", EvidenceLabel.HYPOTHESIS, 20, 0)))
                .containsExactly("syn-r-hyp");
        assertThat(repository.countPublished("syn-rocky", EvidenceLabel.HYPOTHESIS)).isEqualTo(1);
        assertThat(slugs(repository.findPublishedPage(null, EvidenceLabel.HYPOTHESIS, 20, 0)))
                .containsExactly("syn-g-hyp", "syn-r-hyp");
        assertThat(repository.findPublishedPage("syn-gaseous", EvidenceLabel.OBSERVED, 20, 0)).isEmpty();
        assertThat(repository.countPublished("syn-gaseous", EvidenceLabel.OBSERVED)).isZero();
        assertThat(repository.findPublishedPage("syn-unknown", EvidenceLabel.HYPOTHESIS, 20, 0)).isEmpty();
    }

    @Test
    void pagesThroughAnEvidenceFilteredListWithTheSameTotalOnEveryPage() {
        for (int i = 1; i <= 5; i++) {
            topic(rocky, "syn-s" + i, "Speculative " + i, "PUBLISHED", EvidenceLabel.SPECULATIVE);
            topic(rocky, "syn-o" + i, "Observed " + i, "PUBLISHED", EvidenceLabel.OBSERVED);
        }

        assertThat(slugs(repository.findPublishedPage("syn-rocky", EvidenceLabel.SPECULATIVE, 2, 0)))
                .containsExactly("syn-s1", "syn-s2");
        assertThat(slugs(repository.findPublishedPage("syn-rocky", EvidenceLabel.SPECULATIVE, 2, 2)))
                .containsExactly("syn-s3", "syn-s4");
        assertThat(slugs(repository.findPublishedPage(null, EvidenceLabel.SPECULATIVE, 2, 4))).containsExactly("syn-s5");
        assertThat(repository.findPublishedPage(null, EvidenceLabel.SPECULATIVE, 2, 6)).isEmpty();
        assertThat(repository.countPublished("syn-rocky", EvidenceLabel.SPECULATIVE)).isEqualTo(5);
        assertThat(repository.countPublished(null, EvidenceLabel.SPECULATIVE)).isEqualTo(5);
    }

    /**
     * Records the plans of the filtered statements beside the unfiltered ones. With a category, adding
     * the evidence label keeps the same index access (the label is checked on the category's rows); the
     * evidence-only statements scan the topic table like the unfiltered list does.
     */
    @Test
    void theEvidenceFilterKeepsTheCategoryIndexPlan() {
        EvidenceLabel[] labels = EvidenceLabel.values();
        for (int c = 1; c <= 6; c++) {
            long category = db.insert("category", "slug", "syn-explain-" + c, "name", "Synthetic explain " + c);
            for (int i = 1; i <= 20; i++) {
                topic(category, "syn-explain-" + c + "-" + i, "Synthetic body " + c + "-" + i,
                        i % 4 == 0 ? "DRAFT" : "PUBLISHED", labels[i % labels.length]);
            }
        }
        jdbc.execute("ANALYZE TABLE topic, category");
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("category", "syn-explain-3").addValue("evidence", "HYPOTHESIS")
                .addValue("size", 20).addValue("offset", 0L);

        Map<String, String> statements = new java.util.LinkedHashMap<>();
        statements.put("all page", JdbcTopicListRepository.PAGE_ALL_SQL);
        statements.put("all + evidence page", JdbcTopicListRepository.PAGE_ALL_WITH_EVIDENCE_SQL);
        statements.put("all count", JdbcTopicListRepository.COUNT_ALL_SQL);
        statements.put("all + evidence count", JdbcTopicListRepository.COUNT_ALL_WITH_EVIDENCE_SQL);
        statements.put("category page", JdbcTopicListRepository.PAGE_IN_CATEGORY_SQL);
        statements.put("category + evidence page", JdbcTopicListRepository.PAGE_IN_CATEGORY_WITH_EVIDENCE_SQL);
        statements.put("category count", JdbcTopicListRepository.COUNT_IN_CATEGORY_SQL);
        statements.put("category + evidence count", JdbcTopicListRepository.COUNT_IN_CATEGORY_WITH_EVIDENCE_SQL);
        statements.forEach((name, sql) -> log.info("M4 topic list EXPLAIN ({}): {}", name, plan(sql, params)));

        assertThat(keys(JdbcTopicListRepository.PAGE_IN_CATEGORY_WITH_EVIDENCE_SQL, params))
                .isEqualTo(keys(JdbcTopicListRepository.PAGE_IN_CATEGORY_SQL, params))
                .contains("const:uk_category_slug", "ref:idx_topic_category_status_name");
        assertThat(keys(JdbcTopicListRepository.COUNT_IN_CATEGORY_WITH_EVIDENCE_SQL, params))
                .isEqualTo(keys(JdbcTopicListRepository.COUNT_IN_CATEGORY_SQL, params))
                .contains("const:uk_category_slug", "ref:idx_topic_category_status_name");
    }

    private static List<String> plan(String sql, MapSqlParameterSource params) {
        return namedJdbc.queryForList("EXPLAIN " + sql, params).stream()
                .map(row -> row.get("table") + "[type=" + row.get("type") + ", key=" + row.get("key") + ", rows="
                        + row.get("rows") + ", filtered=" + row.get("filtered") + ", extra=" + row.get("Extra") + "]")
                .toList();
    }

    private static List<String> keys(String sql, MapSqlParameterSource params) {
        List<Map<String, Object>> plan = namedJdbc.queryForList("EXPLAIN " + sql, params);
        return plan.stream().map(row -> row.get("type") + ":" + row.get("key")).toList();
    }
}
