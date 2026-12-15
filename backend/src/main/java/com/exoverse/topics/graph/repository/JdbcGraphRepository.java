package com.exoverse.topics.graph.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * MySQL 8.4 implementation of {@link GraphRepository}.
 *
 * <p>The visibility rules and ordering are those of the related-topics query
 * ({@code JdbcRelatedTopicsRepository}), applied to a whole BFS frontier at once with
 * {@code IN (:topicIds)}, so one level of the graph costs one query (no N+1). Each row carries the
 * topic it was reached from ({@code origin_id}) so the service can expand the frontier in BFS order.
 *
 * <p>Index use: the outgoing branch reads {@code topic_relationship} through
 * {@code idx_rel_source_priority} or {@code uk_rel_edge} (both start with {@code source_topic_id}),
 * the incoming branch through {@code idx_rel_target}; the type, topic, category and source joins are
 * primary-key lookups. No index is added. There is no LIMIT: the frontier has at most 24 topics and
 * the service applies the node limit; a per-topic cap can follow if measurement ever needs one.
 */
@Repository
public class JdbcGraphRepository implements GraphRepository {

    public static final String PUBLISHED_ROOT_SQL = """
            SELECT t.id AS id,
                   t.slug AS slug,
                   t.name AS name,
                   c.slug AS category_slug
            FROM topic t
            JOIN category c ON c.id = t.category_id
            WHERE t.slug = :slug
              AND t.publication_status = 'PUBLISHED'
            """;

    public static final String VISIBLE_RELATIONSHIPS_SQL = """
            SELECT r.relationship_id AS relationship_id,
                   r.origin_id AS origin_id,
                   r.neighbour_id AS neighbour_id,
                   r.neighbour_slug AS neighbour_slug,
                   r.neighbour_name AS neighbour_name,
                   r.neighbour_category AS neighbour_category,
                   r.type_code AS type_code,
                   r.explanation AS explanation,
                   r.direction_order AS direction_order
            FROM (
                SELECT tr.id AS relationship_id,
                       tr.source_topic_id AS origin_id,
                       t.id AS neighbour_id,
                       t.slug AS neighbour_slug,
                       t.name AS neighbour_name,
                       c.slug AS neighbour_category,
                       rt.code AS type_code,
                       tr.explanation AS explanation,
                       tr.display_priority AS display_priority,
                       0 AS direction_order
                FROM topic_relationship tr
                JOIN relationship_type rt ON rt.id = tr.relationship_type_id
                JOIN topic t ON t.id = tr.target_topic_id
                JOIN category c ON c.id = t.category_id
                JOIN source s ON s.id = tr.source_id
                WHERE tr.source_topic_id IN (:topicIds)
                  AND t.publication_status = 'PUBLISHED'
                  AND s.verification_status = 'VERIFIED'
                  AND CHAR_LENGTH(TRIM(rt.label)) > 0
                  AND tr.explanation IS NOT NULL AND CHAR_LENGTH(TRIM(tr.explanation)) > 0
                UNION ALL
                SELECT tr.id,
                       tr.target_topic_id,
                       t.id,
                       t.slug,
                       t.name,
                       c.slug,
                       rt.code,
                       tr.explanation,
                       tr.display_priority,
                       1
                FROM topic_relationship tr
                JOIN relationship_type rt ON rt.id = tr.relationship_type_id
                JOIN topic t ON t.id = tr.source_topic_id
                JOIN category c ON c.id = t.category_id
                JOIN source s ON s.id = tr.source_id
                WHERE tr.target_topic_id IN (:topicIds)
                  AND t.publication_status = 'PUBLISHED'
                  AND s.verification_status = 'VERIFIED'
                  AND rt.inverse_label IS NOT NULL AND CHAR_LENGTH(TRIM(rt.inverse_label)) > 0
                  AND tr.explanation IS NOT NULL AND CHAR_LENGTH(TRIM(tr.explanation)) > 0
            ) r
            ORDER BY r.origin_id ASC,
                     r.display_priority ASC,
                     r.neighbour_name ASC,
                     r.neighbour_slug ASC,
                     r.type_code ASC,
                     r.direction_order ASC
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcGraphRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<GraphRoot> findPublishedRoot(String slug) {
        return jdbc.query(PUBLISHED_ROOT_SQL, new MapSqlParameterSource("slug", slug),
                (rs, rowNum) -> new GraphRoot(rs.getLong("id"), rs.getString("slug"), rs.getString("name"),
                        rs.getString("category_slug"))).stream().findFirst();
    }

    @Override
    public List<GraphRelationship> findVisibleRelationships(Collection<Long> topicIds) {
        if (topicIds.isEmpty()) {
            return List.of(); // "IN ()" is not valid SQL
        }
        return jdbc.query(VISIBLE_RELATIONSHIPS_SQL, new MapSqlParameterSource("topicIds", topicIds),
                JdbcGraphRepository::mapRow);
    }

    private static GraphRelationship mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new GraphRelationship(
                rs.getLong("relationship_id"),
                rs.getLong("origin_id"),
                rs.getLong("neighbour_id"),
                rs.getString("neighbour_slug"),
                rs.getString("neighbour_name"),
                rs.getString("neighbour_category"),
                rs.getString("type_code"),
                rs.getString("explanation"),
                rs.getInt("direction_order") == 0);
    }
}
