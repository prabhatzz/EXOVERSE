package com.exoverse.topics.category.repository;

import com.exoverse.topics.category.api.dto.CategorySummaryDto;
import java.util.List;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * MySQL 8.4 implementation of {@link CategorySummaryRepository}: one query for the whole list.
 *
 * <p>The publication filter sits in the {@code LEFT JOIN} condition, not in {@code WHERE}, so a
 * category without published topics still appears with a count of zero. The join reads
 * {@code topic} through {@code idx_topic_category_status_name} (category_id, publication_status),
 * so counting needs no table rows. No index is added.
 */
@Repository
public class JdbcCategorySummaryRepository implements CategorySummaryRepository {

    public static final String CATEGORY_SUMMARIES_SQL = """
            SELECT c.slug AS slug,
                   c.name AS name,
                   COUNT(t.id) AS published_topic_count
            FROM category c
            LEFT JOIN topic t
                   ON t.category_id = c.id
                  AND t.publication_status = 'PUBLISHED'
            GROUP BY c.id, c.slug, c.name, c.display_order
            ORDER BY c.display_order, c.name, c.slug
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcCategorySummaryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CategorySummaryDto> findAllWithPublishedTopicCounts() {
        return jdbc.query(CATEGORY_SUMMARIES_SQL, (rs, rowNum) -> new CategorySummaryDto(
                rs.getString("slug"), rs.getString("name"), rs.getLong("published_topic_count")));
    }
}
