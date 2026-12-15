package com.exoverse.topics.explore.repository;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * MySQL 8.4 implementation of {@link TopicListRepository}.
 *
 * <p>The filtered and unfiltered lists are separate statements rather than one with
 * {@code (:category IS NULL OR c.slug = :category)}, which would stop MySQL choosing an index for
 * the filtered case. With a category, the category row is found by {@code uk_category_slug} and its
 * topics by {@code idx_topic_category_status_name (category_id, publication_status, name)}, already in
 * name order. The unfiltered list sorts every published topic; that is fine at atlas scale (tens to
 * hundreds of topics) and needs no new index unless measurement says otherwise.
 */
@Repository
public class JdbcTopicListRepository implements TopicListRepository {

    private static final String SELECT_ITEMS = """
            SELECT t.slug AS slug,
                   t.name AS name,
                   c.slug AS category_slug,
                   c.name AS category_name,
                   t.short_description AS hook,
                   t.evidence_label AS evidence_label,
                   t.research_status AS research_status
            FROM topic t
            JOIN category c ON c.id = t.category_id
            """;

    public static final String PAGE_ALL_SQL = SELECT_ITEMS + """
            WHERE t.publication_status = 'PUBLISHED'
            ORDER BY t.name ASC, t.slug ASC
            LIMIT :size OFFSET :offset
            """;

    public static final String PAGE_IN_CATEGORY_SQL = SELECT_ITEMS + """
            WHERE c.slug = :category
              AND t.publication_status = 'PUBLISHED'
            ORDER BY t.name ASC, t.slug ASC
            LIMIT :size OFFSET :offset
            """;

    public static final String COUNT_ALL_SQL = """
            SELECT COUNT(*) FROM topic t WHERE t.publication_status = 'PUBLISHED'
            """;

    public static final String COUNT_IN_CATEGORY_SQL = """
            SELECT COUNT(*)
            FROM topic t
            JOIN category c ON c.id = t.category_id
            WHERE c.slug = :category
              AND t.publication_status = 'PUBLISHED'
            """;

    public static final String CATEGORY_EXISTS_SQL = """
            SELECT EXISTS (SELECT 1 FROM category WHERE slug = :category)
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcTopicListRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<TopicSearchItemDto> findPublishedPage(@Nullable String categorySlug, int size, long offset) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("category", categorySlug)
                .addValue("size", size)
                .addValue("offset", offset);
        String sql = categorySlug == null ? PAGE_ALL_SQL : PAGE_IN_CATEGORY_SQL;
        return jdbc.query(sql, params, JdbcTopicListRepository::mapRow);
    }

    @Override
    public long countPublished(@Nullable String categorySlug) {
        String sql = categorySlug == null ? COUNT_ALL_SQL : COUNT_IN_CATEGORY_SQL;
        Long count = jdbc.queryForObject(sql, new MapSqlParameterSource("category", categorySlug), Long.class);
        return count != null ? count : 0L;
    }

    @Override
    public boolean categoryExists(String categorySlug) {
        Boolean exists = jdbc.queryForObject(CATEGORY_EXISTS_SQL,
                new MapSqlParameterSource("category", categorySlug), Boolean.class);
        return Boolean.TRUE.equals(exists);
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
