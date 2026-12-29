package com.exoverse.topics.search.repository;

import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * MySQL 8.4 implementation of {@link TopicSearchRepository}.
 *
 * <p>Field matching scope (owner-approved F3.2 decision):
 * <ul>
 *   <li>{@code topic.name}: exact equality, {@code NATURAL LANGUAGE MODE} FULLTEXT (composite index
 *       with {@code short_description}), and escaped {@code LIKE '<query>%'} prefix.
 *   <li>{@code topic_alias.alias}: exact equality, FULLTEXT, and escaped prefix {@code LIKE}.
 *   <li>{@code topic.short_description}: FULLTEXT only via {@code ft_topic_name_short_desc}; there is
 *       no prefix {@code LIKE} on this column (not index-friendly and out of the approved scope).
 *   <li>{@code topic.long_description}: excluded entirely.
 * </ul>
 * Queries shorter than MySQL's minimum FULLTEXT token length (3) cannot match text that appears
 * only in {@code short_description}; {@code name} and {@code alias} still match via exact or
 * escaped prefix {@code LIKE} where applicable.
 *
 * <p>Index access on alias-only predicates uses a covering scan of {@code uk_alias_topic_alias
 * (topic_id, alias)}. A dedicated {@code (alias)} B-tree index was measured in M4 (29 December 2026)
 * and not added: with 2,000 topics and 4,000 aliases it saves 8,000 index reads a search, but only about
 * a millisecond, less than the timings vary between runs. {@code ReadQueryPlanTest} records the reads.
 *
 * <p>Ranking formula (owner-approved F3.2 decision; Blueprint v0.3 does not prescribe a formula):
 * <ol>
 *   <li>Tier 4: exact {@code topic_alias.alias} match.
 *   <li>Tier 3: exact {@code topic.name} match.
 *   <li>Tier 2: {@code MATCH ... AGAINST (... IN NATURAL LANGUAGE MODE)} relevance on
 *       {@code topic(name, short_description)} or {@code topic_alias(alias)}, ordered by the best
 *       relevance score descending. The score is used only for topics whose best tier is 2; for
 *       Tier 4 and Tier 3 topics it is ignored (treated as 0) so FULLTEXT relevance can never
 *       reorder exact matches.
 *   <li>Tier 1: escaped {@code LIKE '<query>%'} prefix match on {@code topic.name} or
 *       {@code topic_alias.alias}.
 *   <li>Deterministic tie-breakers: {@code topic.name ASC}, then {@code topic.slug ASC}.
 * </ol>
 *
 * <p>Candidate branches are combined with {@code UNION ALL} rather than a single {@code OR}
 * predicate so MySQL can apply each {@code FULLTEXT} index independently, then collapsed by
 * {@code GROUP BY topic_id} so multiple matching aliases never produce duplicate topic rows or
 * summed relevance inflation.
 */
@Repository
public class JdbcTopicSearchRepository implements TopicSearchRepository {

    public static final char LIKE_ESCAPE_CHAR = '!';

    public static final String SEARCH_PAGE_SQL = """
            SELECT t.slug AS slug,
                   t.name AS name,
                   c.slug AS category_slug,
                   c.name AS category_name,
                   t.short_description AS hook,
                   t.evidence_label AS evidence_label,
                   t.research_status AS research_status
            FROM (
                SELECT candidates.topic_id,
                       MAX(candidates.match_tier) AS best_tier,
                       MAX(CASE WHEN candidates.match_tier = 2 THEN candidates.ft_score ELSE 0.0e0 END) AS best_ft_score
                FROM (
                    SELECT ta.topic_id AS topic_id, 4 AS match_tier, 0.0e0 AS ft_score
                    FROM topic_alias ta
                    WHERE ta.alias = :query
                    UNION ALL
                    SELECT t.id AS topic_id, 3 AS match_tier, 0.0e0 AS ft_score
                    FROM topic t
                    WHERE t.publication_status = 'PUBLISHED'
                      AND t.name = :query
                    UNION ALL
                    SELECT t.id AS topic_id,
                           2 AS match_tier,
                           MATCH(t.name, t.short_description) AGAINST (:query IN NATURAL LANGUAGE MODE) AS ft_score
                    FROM topic t
                    WHERE t.publication_status = 'PUBLISHED'
                      AND MATCH(t.name, t.short_description) AGAINST (:query IN NATURAL LANGUAGE MODE)
                    UNION ALL
                    SELECT ta.topic_id AS topic_id,
                           2 AS match_tier,
                           MATCH(ta.alias) AGAINST (:query IN NATURAL LANGUAGE MODE) AS ft_score
                    FROM topic_alias ta
                    WHERE MATCH(ta.alias) AGAINST (:query IN NATURAL LANGUAGE MODE)
                    UNION ALL
                    SELECT t.id AS topic_id, 1 AS match_tier, 0.0e0 AS ft_score
                    FROM topic t
                    WHERE t.publication_status = 'PUBLISHED'
                      AND t.name LIKE :prefix ESCAPE '!'
                    UNION ALL
                    SELECT ta.topic_id AS topic_id, 1 AS match_tier, 0.0e0 AS ft_score
                    FROM topic_alias ta
                    WHERE ta.alias LIKE :prefix ESCAPE '!'
                ) candidates
                GROUP BY candidates.topic_id
            ) ranked
            JOIN topic t ON t.id = ranked.topic_id
            JOIN category c ON c.id = t.category_id
            WHERE t.publication_status = 'PUBLISHED'
            ORDER BY ranked.best_tier DESC,
                     CASE WHEN ranked.best_tier = 2 THEN ranked.best_ft_score ELSE 0.0e0 END DESC,
                     t.name ASC,
                     t.slug ASC
            LIMIT :size OFFSET :offset
            """;

    public static final String COUNT_MATCHING_SQL = """
            SELECT COUNT(DISTINCT t.id)
            FROM (
                SELECT ta.topic_id AS topic_id
                FROM topic_alias ta
                WHERE ta.alias = :query
                UNION ALL
                SELECT t.id AS topic_id
                FROM topic t
                WHERE t.publication_status = 'PUBLISHED'
                  AND t.name = :query
                UNION ALL
                SELECT t.id AS topic_id
                FROM topic t
                WHERE t.publication_status = 'PUBLISHED'
                  AND MATCH(t.name, t.short_description) AGAINST (:query IN NATURAL LANGUAGE MODE)
                UNION ALL
                SELECT ta.topic_id AS topic_id
                FROM topic_alias ta
                WHERE MATCH(ta.alias) AGAINST (:query IN NATURAL LANGUAGE MODE)
                UNION ALL
                SELECT t.id AS topic_id
                FROM topic t
                WHERE t.publication_status = 'PUBLISHED'
                  AND t.name LIKE :prefix ESCAPE '!'
                UNION ALL
                SELECT ta.topic_id AS topic_id
                FROM topic_alias ta
                WHERE ta.alias LIKE :prefix ESCAPE '!'
            ) candidates
            JOIN topic t ON t.id = candidates.topic_id
            WHERE t.publication_status = 'PUBLISHED'
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcTopicSearchRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<TopicSearchItemDto> findPage(String query, String escapedLikePrefix, int size, long offset) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("query", query)
                .addValue("prefix", escapedLikePrefix)
                .addValue("size", size)
                .addValue("offset", offset);
        return jdbc.query(SEARCH_PAGE_SQL, params, JdbcTopicSearchRepository::mapRow);
    }

    @Override
    public long countMatching(String query, String escapedLikePrefix) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("query", query)
                .addValue("prefix", escapedLikePrefix);
        Long count = jdbc.queryForObject(COUNT_MATCHING_SQL, params, Long.class);
        return count != null ? count : 0L;
    }

    private static TopicSearchItemDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new TopicSearchItemDto(
                rs.getString("slug"),
                rs.getString("name"),
                new CategoryDto(rs.getString("category_slug"), rs.getString("category_name")),
                rs.getString("hook"),
                EvidenceLabel.valueOf(rs.getString("evidence_label")),
                ResearchStatus.valueOf(rs.getString("research_status")));
    }
}
