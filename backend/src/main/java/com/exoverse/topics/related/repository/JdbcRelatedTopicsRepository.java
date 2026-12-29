package com.exoverse.topics.related.repository;

import com.exoverse.topics.related.api.dto.RelatedSourceDto;
import com.exoverse.topics.related.api.dto.RelatedTopicDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * MySQL 8.4 implementation of {@link RelatedTopicsRepository}.
 *
 * <p>Two directional branches are combined with {@code UNION ALL} inside a derived table that
 * exposes the ordering columns; the outer query applies the deterministic order and the final
 * bound. Outgoing rows use {@code relationship_type.label}; incoming rows use
 * {@code relationship_type.inverse_label}. A NULL or blank inverse label hides the incoming row:
 * symmetry is never inferred. {@code display_priority} ascending means lower number first.
 *
 * <p>Index use: the outgoing branch reads {@code topic_relationship} through
 * {@code idx_rel_source_priority} / {@code uk_rel_edge}, the incoming branch through
 * {@code idx_rel_target}; the topic and source joins are primary-key lookups. No index is
 * added: measured in M4 ({@code ReadQueryPlanTest}), a topic with 6 of 6,300 relationships costs 33 row
 * reads.
 */
@Repository
public class JdbcRelatedTopicsRepository implements RelatedTopicsRepository {

    public static final String PUBLISHED_TOPIC_ID_SQL = """
            SELECT t.id
            FROM topic t
            WHERE t.slug = :slug
              AND t.publication_status = 'PUBLISHED'
            """;

    public static final String RELATED_SQL = """
            SELECT r.slug AS slug,
                   r.name AS name,
                   r.type_code AS type_code,
                   r.relationship_label AS relationship_label,
                   r.explanation AS explanation,
                   r.source_reference_label AS source_reference_label,
                   r.source_title AS source_title,
                   r.source_doi AS source_doi,
                   r.source_arxiv_id AS source_arxiv_id,
                   r.source_url AS source_url
            FROM (
                SELECT t.slug AS slug,
                       t.name AS name,
                       rt.code AS type_code,
                       rt.label AS relationship_label,
                       tr.explanation AS explanation,
                       s.reference_label AS source_reference_label,
                       s.title AS source_title,
                       s.doi AS source_doi,
                       s.arxiv_id AS source_arxiv_id,
                       s.url AS source_url,
                       tr.display_priority AS display_priority,
                       0 AS direction_order
                FROM topic_relationship tr
                JOIN relationship_type rt ON rt.id = tr.relationship_type_id
                JOIN topic t ON t.id = tr.target_topic_id
                JOIN source s ON s.id = tr.source_id
                WHERE tr.source_topic_id = :topicId
                  AND t.publication_status = 'PUBLISHED'
                  AND s.verification_status = 'VERIFIED'
                  AND CHAR_LENGTH(TRIM(rt.label)) > 0
                  AND tr.explanation IS NOT NULL AND CHAR_LENGTH(TRIM(tr.explanation)) > 0
                UNION ALL
                SELECT t.slug,
                       t.name,
                       rt.code,
                       rt.inverse_label,
                       tr.explanation,
                       s.reference_label,
                       s.title,
                       s.doi,
                       s.arxiv_id,
                       s.url,
                       tr.display_priority,
                       1
                FROM topic_relationship tr
                JOIN relationship_type rt ON rt.id = tr.relationship_type_id
                JOIN topic t ON t.id = tr.source_topic_id
                JOIN source s ON s.id = tr.source_id
                WHERE tr.target_topic_id = :topicId
                  AND t.publication_status = 'PUBLISHED'
                  AND s.verification_status = 'VERIFIED'
                  AND rt.inverse_label IS NOT NULL AND CHAR_LENGTH(TRIM(rt.inverse_label)) > 0
                  AND tr.explanation IS NOT NULL AND CHAR_LENGTH(TRIM(tr.explanation)) > 0
            ) r
            ORDER BY r.display_priority ASC,
                     r.name ASC,
                     r.slug ASC,
                     r.type_code ASC,
                     r.direction_order ASC
            LIMIT :limit
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcRelatedTopicsRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Long> findPublishedTopicId(String slug) {
        return jdbc.query(PUBLISHED_TOPIC_ID_SQL, new MapSqlParameterSource("slug", slug),
                (rs, rowNum) -> rs.getLong("id")).stream().findFirst();
    }

    @Override
    public List<RelatedTopicDto> findRelated(long topicId, int limit) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("topicId", topicId)
                .addValue("limit", limit);
        return jdbc.query(RELATED_SQL, params, JdbcRelatedTopicsRepository::mapRow);
    }

    private static RelatedTopicDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new RelatedTopicDto(
                rs.getString("slug"),
                rs.getString("name"),
                rs.getString("type_code"),
                rs.getString("relationship_label"),
                rs.getString("explanation"),
                new RelatedSourceDto(
                        rs.getString("source_reference_label"),
                        rs.getString("source_title"),
                        rs.getString("source_doi"),
                        rs.getString("source_arxiv_id"),
                        rs.getString("source_url")));
    }
}
