package com.exoverse.topics.search.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.domain.EvidenceLabel;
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
 * Verifies SQL matching, deterministic ranking, duplicate-alias collapsing, publication filtering,
 * LIKE wildcard escaping, and EXPLAIN FULLTEXT index plans against real MySQL 8.4.
 *
 * <p>Uses a private migrated database with auto-commit enabled because InnoDB FULLTEXT index
 * entries become visible to {@code MATCH ... AGAINST} only when rows are committed. All test data
 * is synthetic; no real scientific values are seeded.
 */
class JdbcTopicSearchRepositoryTest {

    private static final Logger log = LoggerFactory.getLogger(JdbcTopicSearchRepositoryTest.class);

    private static JdbcTemplate jdbc;
    private static NamedParameterJdbcTemplate namedJdbc;
    private static SchemaFixture db;
    private static JdbcTopicSearchRepository repository;

    private long categoryId;

    @BeforeAll
    static void migrateOnce() {
        DataSource dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        namedJdbc = new NamedParameterJdbcTemplate(jdbc);
        db = SchemaFixture.on(jdbc);
        repository = new JdbcTopicSearchRepository(namedJdbc);
    }

    @BeforeEach
    void resetTables() {
        jdbc.update("DELETE FROM topic");
        jdbc.update("DELETE FROM category");
        categoryId = db.insert("category", "slug", "syn-exoplanets", "name", "Synthetic Exoplanets");
    }

    private long publishedTopic(String slug, String name, String shortDesc, String longDesc) {
        return db.insert("topic",
                "slug", slug,
                "name", name,
                "category_id", categoryId,
                "short_description", shortDesc,
                "long_description", longDesc,
                "evidence_label", "ESTABLISHED",
                "research_status", "UNDER_INVESTIGATION",
                "research_status_note", "Synthetic note",
                "publication_status", "PUBLISHED");
    }

    private void alias(long topicId, String aliasText) {
        db.insert("topic_alias", "topic_id", topicId, "alias", aliasText);
    }

    @Test
    void matchesAcceptanceQueriesViaNameAliasesFulltextAndPrefix() {
        long target = publishedTopic(
                "syn-trappist-1e",
                "TRAPPIST-1e",
                "Synthetic rocky world fixture for search verification.",
                null);
        alias(target, "TRAPPIST-1 e");
        alias(target, "trappist 1e");
        publishedTopic("syn-other-1", "Kepler Synthetic Alpha", "Unrelated synthetic planet.", null);
        publishedTopic("syn-other-2", "Proxima Synthetic Beta", "Another unrelated world.", null);

        for (String query : List.of("trappist", "TRAPPIST-1 e", "trappist-1e", "trappist 1e", "trapp")) {
            String prefix = query + "%";
            List<TopicSearchItemDto> hits = repository.findPage(query, prefix, 20, 0L);
            assertThat(hits).as("query=%s", query)
                    .extracting(TopicSearchItemDto::slug)
                    .containsExactly("syn-trappist-1e");
            assertThat(repository.countMatching(query, prefix)).as("count for %s", query).isEqualTo(1L);
        }

        TopicSearchItemDto dto = repository.findPage("trappist-1e", "trappist-1e%", 20, 0L).getFirst();
        assertThat(dto.name()).isEqualTo("TRAPPIST-1e");
        assertThat(dto.category().slug()).isEqualTo("syn-exoplanets");
        assertThat(dto.category().name()).isEqualTo("Synthetic Exoplanets");
        assertThat(dto.hook()).isEqualTo("Synthetic rocky world fixture for search verification.");
        assertThat(dto.evidenceLabel()).isEqualTo(EvidenceLabel.ESTABLISHED);
        assertThat(dto.researchStatus()).isEqualTo(ResearchStatus.UNDER_INVESTIGATION);
    }

    @Test
    void searchesShortDescriptionViaFulltextButNeverSearchesLongDescription() {
        publishedTopic(
                "syn-short-match",
                "Synthetic World One",
                "Features an ultracool host star in synthetic text.",
                "Ordinary long body.");
        publishedTopic(
                "syn-long-only",
                "Synthetic World Two",
                "Ordinary short hook.",
                "Contains unique magnetospherepalabra only in long_description.");
        publishedTopic("syn-filler", "Filler Topic", "Unrelated filler row.", null);

        assertThat(repository.findPage("ultracool", "ultracool%", 20, 0L))
                .extracting(TopicSearchItemDto::slug)
                .containsExactly("syn-short-match");

        assertThat(repository.findPage("magnetospherepalabra", "magnetospherepalabra%", 20, 0L))
                .isEmpty();
        assertThat(repository.countMatching("magnetospherepalabra", "magnetospherepalabra%"))
                .isZero();
    }

    @Test
    void twoCharacterQueryMatchesViaExactAndLikePrefixBelowFulltextTokenMinimum() {
        long io = publishedTopic("syn-io", "Io", "Volcanic moon synthetic entry.", null);
        alias(io, "Jupiter I");
        publishedTopic("syn-ionia", "Ionia Concept", "Starts with io prefix.", null);
        publishedTopic("syn-mars", "Mars", "Fourth planet synthetic entry.", null);

        List<TopicSearchItemDto> hits = repository.findPage("io", "io%", 20, 0L);

        // "Io" is an exact name match (tier 3); "Ionia Concept" is a LIKE prefix match (tier 1)
        assertThat(hits).extracting(TopicSearchItemDto::slug)
                .containsExactly("syn-io", "syn-ionia");
    }

    @Test
    void ordersDeterministicallyAcrossAllFourTiersAndNameSlugTieBreakers() {
        // Query will be "nova"
        // 1. Exact alias match (Tier 4): topic named "Zeta Object" with alias "nova"
        long exactAlias = publishedTopic("syn-exact-alias", "Zeta Object", "Unrelated hook.", null);
        alias(exactAlias, "nova");

        // 2. Exact name match (Tier 3): topic named "Nova"
        publishedTopic("syn-exact-name", "Nova", "Cataclysmic variable synthetic hook.", null);

        // 3. FULLTEXT match only (Tier 2): "nova" appears as a non-prefix word in name/short_description
        publishedTopic(
                "syn-ft-high",
                "Dwarf Nova Outburst",
                "A nova phenomenon with repeated nova brightenings.",
                null);
        publishedTopic(
                "syn-ft-low",
                "Classical Event",
                "Mentions a single nova in its synthetic summary.",
                null);

        // 4. Escaped LIKE prefix match only (Tier 1): starts with "nova" as part of a longer word "Novaeform"
        publishedTopic("syn-prefix-b", "Novaeform Beta", "Unrelated description.", null);
        publishedTopic("syn-prefix-a", "Novaeform Alpha", "Unrelated description.", null);

        // Noise topics so InnoDB BM25 IDF > 0
        for (int i = 1; i <= 6; i++) {
            publishedTopic("syn-noise-" + i, "Unrelated Filler " + i, "Background catalogue entry.", null);
        }

        List<TopicSearchItemDto> results = repository.findPage("nova", "nova%", 20, 0L);

        assertThat(results).extracting(TopicSearchItemDto::slug)
                .containsExactly(
                        "syn-exact-alias",
                        "syn-exact-name",
                        "syn-ft-high",
                        "syn-ft-low",
                        "syn-prefix-a",
                        "syn-prefix-b");
    }

    @Test
    void fulltextScoreNeverReordersTopicsWithinTier3ExactName() {
        // Same exact name; the later slug has far higher FULLTEXT relevance. Order must follow slug.
        publishedTopic("syn-a-low-ft", "Nova", "Plain unrelated hook.", null);
        publishedTopic("syn-z-high-ft", "Nova", "nova nova nova nova nova nova nova nova", null);
        addNoise(6);

        assertThat(repository.findPage("nova", "nova%", 20, 0L))
                .extracting(TopicSearchItemDto::slug)
                .containsExactly("syn-a-low-ft", "syn-z-high-ft");
    }

    @Test
    void fulltextScoreNeverReordersTopicsWithinTier4ExactAliasAndTiersStayAbove() {
        long low = publishedTopic("syn-a-low", "Zeta Alpha", "Plain unrelated hook.", null);
        alias(low, "nova");
        long high = publishedTopic(
                "syn-b-high", "Zeta Beta nova nova", "nova nova nova nova nova nova", null);
        alias(high, "nova");
        // Tier 3 with an extremely high FULLTEXT score must still rank below both tier 4 topics.
        publishedTopic("syn-c-exact-name", "Nova", "nova nova nova nova nova nova nova nova", null);
        addNoise(6);

        assertThat(repository.findPage("nova", "nova%", 20, 0L))
                .extracting(TopicSearchItemDto::slug)
                .containsExactly("syn-a-low", "syn-b-high", "syn-c-exact-name");
    }

    @Test
    void shortDescriptionIsSearchedOnlyThroughFulltextNotThroughLikePrefix() {
        // "zq" is below the FULLTEXT minimum token size (3), so a short_description-only term is not
        // matched (owner-approved: short_description is FULLTEXT-only; no prefix LIKE). Regression
        // guard against silently adding description LIKE fallback in F3.2.
        publishedTopic("syn-zq-desc", "Synthetic Subject", "zq begins this synthetic hook.", null);
        addNoise(3);

        assertThat(repository.findPage("zq", "zq%", 20, 0L)).isEmpty();
        assertThat(repository.countMatching("zq", "zq%")).isZero();
    }

    private void addNoise(int count) {
        for (int i = 1; i <= count; i++) {
            publishedTopic("syn-noise-" + i, "Unrelated Filler " + i, "Background catalogue entry.", null);
        }
    }

    @Test
    void collapsesMultipleMatchingAliasesIntoOneTopicInBothItemsAndCount() {
        long target = publishedTopic(
                "syn-multi-alias",
                "Gliese Synthetic Planet",
                "Gliese synthetic description.",
                null);
        alias(target, "Gliese");
        alias(target, "Gliese Prime");
        alias(target, "Gliese Candidate");
        alias(target, "Gliese World");
        publishedTopic("syn-filler-a", "Unrelated Alpha", "Nothing matching.", null);

        List<TopicSearchItemDto> items = repository.findPage("Gliese", "Gliese%", 20, 0L);

        assertThat(items).hasSize(1);
        assertThat(items.getFirst().slug()).isEqualTo("syn-multi-alias");
        assertThat(repository.countMatching("Gliese", "Gliese%")).isEqualTo(1L);
    }

    @Test
    void excludesDraftAndRetiredTopicsEvenWhenNameOrAliasMatchesExactly() {
        long draft = db.insert("topic",
                "slug", "syn-draft",
                "name", "Pulsar",
                "category_id", categoryId,
                "short_description", "Pulsar draft description",
                "evidence_label", "OBSERVED",
                "publication_status", "DRAFT");
        alias(draft, "Pulsar");

        long retired = db.insert("topic",
                "slug", "syn-retired",
                "name", "Pulsar Retired",
                "category_id", categoryId,
                "short_description", "Pulsar retired description",
                "evidence_label", "OBSERVED",
                "publication_status", "RETIRED");
        alias(retired, "Pulsar");

        assertThat(repository.findPage("Pulsar", "Pulsar%", 20, 0L)).isEmpty();
        assertThat(repository.countMatching("Pulsar", "Pulsar%")).isZero();
    }

    @Test
    void escapedWildcardsDoNotBroadenLikeMatching() {
        publishedTopic("syn-percent", "100% Synthetic", "Literal percent name.", null);
        publishedTopic("syn-other-num", "1000 Synthetic", "Different digits fixture.", null);
        publishedTopic("syn-underscore", "A_B Object", "Literal underscore name.", null);
        publishedTopic("syn-axb", "AXB Object", "Different letters fixture.", null);

        assertThat(repository.findPage("%%", "!%!%%", 20, 0L)).isEmpty();
        assertThat(repository.findPage("__", "!_!_%", 20, 0L)).isEmpty();

        assertThat(repository.findPage("100%", "100!%%", 20, 0L))
                .extracting(TopicSearchItemDto::slug)
                .containsExactly("syn-percent");

        assertThat(repository.findPage("A_B", "A!_B%", 20, 0L))
                .extracting(TopicSearchItemDto::slug)
                .containsExactly("syn-underscore");
    }

    @Test
    void explainShowsFulltextIndexesAreUsedOnRepresentativeSyntheticDataset() {
        for (int i = 1; i <= 60; i++) {
            long topicId = publishedTopic(
                    "syn-cat-" + i,
                    "Synthetic Body " + i,
                    "Catalogue synthetic entry number " + i + " around a main-sequence star.",
                    null);
            alias(topicId, "SYN-" + i);
            alias(topicId, "Catalogue Object " + i);
        }
        long target = publishedTopic(
                "syn-explain-trappist",
                "TRAPPIST-1e",
                "Temperate terrestrial exoplanet in synthetic dataset.",
                null);
        alias(target, "TRAPPIST-1 e");
        alias(target, "trappist 1e");
        // Ensure InnoDB optimizer statistics reflect the committed rows
        jdbc.execute("ANALYZE TABLE topic, topic_alias, category");

        MapSqlParameterSource searchParams = new MapSqlParameterSource()
                .addValue("query", "trappist")
                .addValue("prefix", "trappist%")
                .addValue("size", 20)
                .addValue("offset", 0L);

        List<Map<String, Object>> searchPlan = namedJdbc.queryForList(
                "EXPLAIN " + JdbcTopicSearchRepository.SEARCH_PAGE_SQL, searchParams);
        List<String> searchKeys = searchPlan.stream()
                .map(row -> String.valueOf(row.get("type")) + ":" + String.valueOf(row.get("key")))
                .toList();

        List<Map<String, Object>> countPlan = namedJdbc.queryForList(
                "EXPLAIN " + JdbcTopicSearchRepository.COUNT_MATCHING_SQL, searchParams);
        List<String> countKeys = countPlan.stream()
                .map(row -> String.valueOf(row.get("type")) + ":" + String.valueOf(row.get("key")))
                .toList();

        String treePlan = namedJdbc.queryForObject(
                "EXPLAIN FORMAT=TREE " + JdbcTopicSearchRepository.SEARCH_PAGE_SQL,
                searchParams,
                String.class);
        log.info("F3.2 EXPLAIN keys (search): {}", searchKeys);
        log.info("F3.2 EXPLAIN keys (count): {}", countKeys);
        log.info("F3.2 EXPLAIN FORMAT=TREE (search):\n{}", treePlan);

        assertThat(searchKeys).contains(
                "fulltext:ft_topic_name_short_desc",
                "fulltext:ft_topic_alias_alias");
        assertThat(countKeys).contains(
                "fulltext:ft_topic_name_short_desc",
                "fulltext:ft_topic_alias_alias");
    }
}
