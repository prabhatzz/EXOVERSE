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
 * Invariants of the experience tables, expressed as read-only queries that return the offending
 * rows. They cover the <b>whole</b> tables, not only the rows of one bundle, and run only from
 * {@link ExperienceSeedLoader}. They are deliberately separate from {@link SeedInvariantRules} and
 * {@link RelationshipInvariantRules}.
 *
 * <p>The schema cannot express "at most one PUBLISHED experience per topic" ({@code experience_topic}
 * is many-to-many and the status lives on {@code experience}), and the Topic Detail API answers 500
 * for a topic that breaks it, so the loader checks it in its read-only preflight (dry run and apply,
 * before any write) and again on the uncommitted state after the inserts, rolling back on failure.
 */
public final class ExperienceInvariantRules {

    public static final String MORE_THAN_ONE_PUBLISHED_PER_TOPIC =
            "topic is linked to more than one published experience";

    private ExperienceInvariantRules() {
    }

    /** Every violated rule with a description of each offending row; empty when all rules hold. */
    public static Map<String, List<String>> violations(Connection connection) throws SQLException {
        Map<String, List<String>> violations = new LinkedHashMap<>();
        collect(violations, MORE_THAN_ONE_PUBLISHED_PER_TOPIC, connection,
                "SELECT CONCAT(t.slug, ': ', GROUP_CONCAT(e.slug ORDER BY e.slug SEPARATOR ', ')) "
                        + "FROM experience_topic et "
                        + "JOIN experience e ON e.id = et.experience_id AND e.publication_status = 'PUBLISHED' "
                        + "JOIN topic t ON t.id = et.topic_id "
                        + "GROUP BY t.id, t.slug HAVING COUNT(*) > 1 "
                        + "ORDER BY t.slug");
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
