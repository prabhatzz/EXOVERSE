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
 * Source-verification rules for seeded data, expressed as read-only queries that return the
 * offending rows. They are independent of the schema's own CHECK constraints, so they also catch
 * what a constraint cannot express (a measurement's source lives in another table).
 *
 * <p>Rules (F3.1): a PUBLISHED measurement is VERIFIED; the source of a PUBLISHED measurement is
 * VERIFIED; every source listed on a PUBLISHED topic is VERIFIED; every source cited by a
 * discovery event of a PUBLISHED topic is VERIFIED (the timeline shows it publicly). A source
 * that is UNVERIFIED or DISPUTED violates a rule. DRAFT and RETIRED measurements and topics
 * are not exposed, so they are out of scope.
 *
 * <p>This is the single implementation of the rules. The seed loader runs it on the uncommitted
 * state before committing, and the test helper {@code SeedInvariants} delegates to it.
 */
public final class SeedInvariantRules {

    public static final String PUBLISHED_MEASUREMENT_NOT_VERIFIED = "published measurement is not VERIFIED";
    public static final String PUBLISHED_MEASUREMENT_SOURCE_NOT_VERIFIED =
            "source of a published measurement is not VERIFIED";
    public static final String PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED = "source listed on a published topic is not VERIFIED";
    public static final String PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED =
            "source cited by a discovery event on a published topic is not VERIFIED";

    private SeedInvariantRules() {
    }

    /** Every violated rule with a description of each offending row; empty when all rules hold. */
    public static Map<String, List<String>> violations(Connection connection) throws SQLException {
        Map<String, List<String>> violations = new LinkedHashMap<>();
        collect(violations, PUBLISHED_MEASUREMENT_NOT_VERIFIED, connection,
                "SELECT CONCAT(t.slug, ' / ', p.property_key, ' (', LEFT(m.measurement_hash, 8), ') is ', "
                        + "m.verification_status) "
                        + "FROM topic_measurement m JOIN topic t ON t.id = m.topic_id "
                        + "JOIN property_definition p ON p.id = m.property_id "
                        + "WHERE m.publication_status = 'PUBLISHED' AND m.verification_status <> 'VERIFIED' "
                        + "ORDER BY t.slug, p.property_key");
        collect(violations, PUBLISHED_MEASUREMENT_SOURCE_NOT_VERIFIED, connection,
                "SELECT CONCAT(t.slug, ' / ', p.property_key, ' cites ', s.reference_label, ' (', "
                        + "s.verification_status, ')') "
                        + "FROM topic_measurement m JOIN topic t ON t.id = m.topic_id "
                        + "JOIN property_definition p ON p.id = m.property_id "
                        + "JOIN source s ON s.id = m.source_id "
                        + "WHERE m.publication_status = 'PUBLISHED' AND s.verification_status <> 'VERIFIED' "
                        + "ORDER BY t.slug, p.property_key");
        collect(violations, PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED, connection,
                "SELECT CONCAT(t.slug, ' lists ', s.reference_label, ' (', s.verification_status, ')') "
                        + "FROM topic_source ts JOIN topic t ON t.id = ts.topic_id "
                        + "JOIN source s ON s.id = ts.source_id "
                        + "WHERE t.publication_status = 'PUBLISHED' AND s.verification_status <> 'VERIFIED' "
                        + "ORDER BY t.slug, s.reference_label");
        collect(violations, PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED, connection,
                "SELECT CONCAT(t.slug, ' event \"', e.description, '\" cites ', s.reference_label, ' (', "
                        + "s.verification_status, ')') "
                        + "FROM discovery_event e JOIN topic t ON t.id = e.topic_id "
                        + "JOIN source s ON s.id = e.source_id "
                        + "WHERE t.publication_status = 'PUBLISHED' AND s.verification_status <> 'VERIFIED' "
                        + "ORDER BY t.slug, e.description");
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
