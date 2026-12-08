package com.exoverse.seed;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Invariants of the relationship tables, expressed as read-only queries that return the offending
 * rows. They cover the <b>whole</b> tables, not only the rows of one bundle, and run only from
 * {@link RelationshipSeedLoader}. They are deliberately separate from {@link SeedInvariantRules},
 * so the rules of the main seed bundle never change because of relationships.
 *
 * <p>A relationship is only exposed publicly when both of its topics are PUBLISHED, so the
 * publication-dependent rules look at edges between two PUBLISHED topics. The reciprocal rule is a
 * data policy and applies to every edge.
 */
public final class RelationshipInvariantRules {

    public static final String SOURCE_NOT_VERIFIED =
            "relationship between published topics has no VERIFIED source";
    public static final String RECIPROCAL_SAME_TYPE = "relationship is stored in both directions with the same type";
    public static final String EXPLANATION_BLANK = "relationship between published topics has no explanation";
    public static final String TYPE_LABEL_BLANK =
            "relationship type in use has a blank label or a missing or blank inverse label";

    private static final String PUBLISHED_EDGES = "FROM topic_relationship tr "
            + "JOIN topic a ON a.id = tr.source_topic_id "
            + "JOIN topic b ON b.id = tr.target_topic_id "
            + "JOIN relationship_type rt ON rt.id = tr.relationship_type_id "
            + "LEFT JOIN source s ON s.id = tr.source_id "
            + "WHERE a.publication_status = 'PUBLISHED' AND b.publication_status = 'PUBLISHED' ";

    private RelationshipInvariantRules() {
    }

    /** Every violated rule with a description of each offending row; empty when all rules hold. */
    public static Map<String, List<String>> violations(Connection connection) throws SQLException {
        Map<String, List<String>> violations = new LinkedHashMap<>();
        collect(violations, SOURCE_NOT_VERIFIED, connection,
                "SELECT CONCAT(a.slug, ' -> ', b.slug, ' (', rt.code, ') source is ', "
                        + "COALESCE(s.verification_status, 'missing')) "
                        + PUBLISHED_EDGES
                        + "AND (s.id IS NULL OR s.verification_status <> 'VERIFIED') "
                        + "ORDER BY a.slug, b.slug, rt.code");
        collect(violations, RECIPROCAL_SAME_TYPE, connection,
                "SELECT CONCAT(a.slug, ' <-> ', b.slug, ' (', rt.code, ')') "
                        + "FROM topic_relationship tr "
                        + "JOIN topic_relationship back ON back.source_topic_id = tr.target_topic_id "
                        + "AND back.target_topic_id = tr.source_topic_id "
                        + "AND back.relationship_type_id = tr.relationship_type_id "
                        + "JOIN topic a ON a.id = tr.source_topic_id "
                        + "JOIN topic b ON b.id = tr.target_topic_id "
                        + "JOIN relationship_type rt ON rt.id = tr.relationship_type_id "
                        + "WHERE tr.source_topic_id < tr.target_topic_id "
                        + "ORDER BY a.slug, b.slug, rt.code");
        collect(violations, EXPLANATION_BLANK, connection,
                "SELECT CONCAT(a.slug, ' -> ', b.slug, ' (', rt.code, ')') "
                        + PUBLISHED_EDGES
                        + "AND (tr.explanation IS NULL OR CHAR_LENGTH(TRIM(tr.explanation)) = 0) "
                        + "ORDER BY a.slug, b.slug, rt.code");
        collect(violations, TYPE_LABEL_BLANK, connection,
                "SELECT rt.code FROM relationship_type rt "
                        + "WHERE EXISTS (SELECT 1 FROM topic_relationship tr WHERE tr.relationship_type_id = rt.id) "
                        + "AND (CHAR_LENGTH(TRIM(rt.label)) = 0 OR rt.inverse_label IS NULL "
                        + "OR CHAR_LENGTH(TRIM(rt.inverse_label)) = 0) "
                        + "ORDER BY rt.code");
        return violations;
    }

    private static void collect(Map<String, List<String>> violations, String rule, Connection connection, String sql)
            throws SQLException {
        List<String> rows = new ArrayList<>();
        try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(rs.getString(1));
            }
        }
        if (!rows.isEmpty()) {
            violations.put(rule, rows);
        }
    }
}
