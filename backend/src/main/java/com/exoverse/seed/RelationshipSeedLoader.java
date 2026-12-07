package com.exoverse.seed;

import com.exoverse.seed.RelationshipBundle.Relationship;
import com.exoverse.seed.RelationshipBundle.RelationshipType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Loads a validated {@link RelationshipBundle} into the database. It is separate from
 * {@link SeedLoader} on purpose, so the relationship workflow cannot change how the main seed
 * bundle behaves. It shares only {@link SeedUpserter} (the append-only insert-or-compare rules)
 * and {@link SeedLock} (the per-database named lock).
 *
 * <p>An apply run:
 * <ol>
 *   <li>validates the bundle (no database access);
 *   <li>takes the named lock and opens <b>one transaction</b>;
 *   <li>resolves every reference first and reports all problems together: both topics must exist
 *       and be PUBLISHED, the source must exist and be VERIFIED, and each type must be defined by
 *       the bundle or already exist;
 *   <li>inserts types and edges by natural key: absent rows are inserted, identical rows are
 *       skipped, and a row that exists with different content aborts the run. Nothing is ever
 *       updated or deleted;
 *   <li>runs {@link RelationshipInvariantRules} over the relationship tables on the uncommitted
 *       state and commits only if they hold. Any error rolls everything back.
 * </ol>
 *
 * <p>A dry run does the same reading and comparing on a read-only connection and never inserts.
 * This class has no Spring annotations, so the application never instantiates it.
 */
public final class RelationshipSeedLoader {

    private final Connection connection;
    private final SeedLock lock;

    public RelationshipSeedLoader(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
        this.lock = new SeedLock(connection);
    }

    /** Validates and compares, without writing. */
    public SeedReport plan(RelationshipBundle bundle) {
        RelationshipBundleValidator.validate(bundle);
        boolean readOnly = false;
        try {
            readOnly = connection.isReadOnly();
            connection.setReadOnly(true);
            return execute(bundle, false);
        } catch (SQLException e) {
            throw new SeedBundleException("Dry run failed: " + e.getMessage(), e);
        } finally {
            try {
                connection.setReadOnly(readOnly);
            } catch (SQLException ignored) {
                // The connection is discarded by the caller.
            }
        }
    }

    /** Validates, then inserts everything in one transaction, or nothing. */
    public SeedReport apply(RelationshipBundle bundle) {
        RelationshipBundleValidator.validate(bundle);
        boolean originalAutoCommit = true;
        boolean locked = false;
        try {
            originalAutoCommit = connection.getAutoCommit();
            locked = lock.acquire();
            connection.setAutoCommit(false);
            SeedReport report = execute(bundle, true);
            postChecks();
            connection.commit();
            return report;
        } catch (SQLException | RuntimeException e) {
            rollbackQuietly();
            if (e instanceof SeedBundleException seed) {
                throw new SeedBundleException(seed.getMessage() + " (nothing was committed)", seed);
            }
            throw new SeedBundleException("The relationship seed failed and was rolled back (nothing was committed): "
                    + e.getMessage(), e);
        } finally {
            try {
                connection.setAutoCommit(originalAutoCommit);
            } catch (SQLException ignored) {
                // The connection is discarded by the caller.
            }
            if (locked) {
                lock.release();
            }
        }
    }

    // ---- the inserts --------------------------------------------------------------------------

    private SeedReport execute(RelationshipBundle bundle, boolean write) throws SQLException {
        SeedReport report = new SeedReport(write, bundle.bundleVersion(), bundle.checksum());
        resolveReferences(bundle);

        SeedUpserter upserter = new SeedUpserter(connection, write, report);
        Map<String, Long> typeIds = new HashMap<>();
        for (RelationshipType type : bundle.relationshipTypes()) {
            Map<String, Object> cols = columns("code", type.code(), "label", type.label(), "inverse_label",
                    type.inverseLabel());
            typeIds.put(type.code(), upserter.upsert("relationship_type", "id", List.of("code"), cols));
        }
        for (Relationship edge : bundle.relationships()) {
            long typeId = typeIds.containsKey(edge.type()) ? typeIds.get(edge.type()) : existingTypeId(edge.type());
            Map<String, Object> cols = columns(
                    "source_topic_id", topicId(edge.sourceTopic()),
                    "target_topic_id", topicId(edge.targetTopic()),
                    "relationship_type_id", typeId,
                    "explanation", edge.explanation(),
                    "source_id", sourceId(edge.sourceIdentity()),
                    "display_priority", edge.displayPriority());
            upserter.upsert("topic_relationship", "id",
                    List.of("source_topic_id", "target_topic_id", "relationship_type_id"), cols);
        }
        return report;
    }

    /**
     * Checks everything an edge points at, before any row is written, and reports all problems
     * together: both topics PUBLISHED, the source present and VERIFIED, the type defined.
     */
    private void resolveReferences(RelationshipBundle bundle) throws SQLException {
        List<String> errors = new ArrayList<>();
        Set<String> definedTypes = new HashSet<>();
        bundle.relationshipTypes().forEach(type -> definedTypes.add(type.code()));
        for (Relationship edge : bundle.relationships()) {
            String label = "relationship " + edge.sourceTopic() + " -> " + edge.targetTopic() + " (" + edge.type()
                    + ")";
            requirePublishedTopic(errors, label, "sourceTopic", edge.sourceTopic());
            requirePublishedTopic(errors, label, "targetTopic", edge.targetTopic());
            requireVerifiedSource(errors, label, edge.sourceIdentity());
            if (!definedTypes.contains(edge.type()) && findTypeId(edge.type()) == null) {
                errors.add(label + ": relationship type '" + edge.type()
                        + "' is neither defined in the bundle nor present in the database");
            }
        }
        if (!errors.isEmpty()) {
            throw new SeedBundleException("The relationship bundle cannot be applied:\n - "
                    + String.join("\n - ", errors));
        }
    }

    private void requirePublishedTopic(List<String> errors, String label, String field, String slug)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement("SELECT publication_status FROM topic WHERE slug = ?")) {
            statement.setString(1, slug);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    errors.add(label + ": " + field + " '" + slug + "' does not exist");
                } else if (!"PUBLISHED".equals(rs.getString(1))) {
                    errors.add(label + ": " + field + " '" + slug + "' is " + rs.getString(1)
                            + ", not PUBLISHED");
                }
            }
        }
    }

    private void requireVerifiedSource(List<String> errors, String label, String identity) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT verification_status FROM source WHERE " + identityColumn(identity) + " = ?")) {
            statement.setString(1, identityValue(identity));
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    errors.add(label + ": source " + identity + " does not exist");
                } else if (!"VERIFIED".equals(rs.getString(1))) {
                    errors.add(label + ": source " + identity + " is " + rs.getString(1) + ", not VERIFIED");
                }
            }
        }
    }

    // ---- id lookups (after resolveReferences, so every row exists) -----------------------------

    private long topicId(String slug) throws SQLException {
        return lookup("SELECT id FROM topic WHERE slug = ?", slug);
    }

    private long sourceId(String identity) throws SQLException {
        return lookup("SELECT id FROM source WHERE " + identityColumn(identity) + " = ?", identityValue(identity));
    }

    private long existingTypeId(String code) throws SQLException {
        return lookup("SELECT id FROM relationship_type WHERE code = ?", code);
    }

    private Long findTypeId(String code) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement("SELECT id FROM relationship_type WHERE code = ?")) {
            statement.setString(1, code);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    private long lookup(String sql, String value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SeedBundleException("Internal error: no row for '" + value + "' after reference checks");
                }
                return rs.getLong(1);
            }
        }
    }

    /** The source column an identity string refers to; the identity has already been validated. */
    private static String identityColumn(String identity) {
        if (identity.startsWith("doi:")) {
            return "doi";
        }
        return identity.startsWith("arxiv:") ? "arxiv_id" : "url";
    }

    private static String identityValue(String identity) {
        return identity.substring(identity.indexOf(':') + 1);
    }

    // ---- checks on the uncommitted state ------------------------------------------------------

    private void postChecks() throws SQLException {
        Map<String, List<String>> violations = RelationshipInvariantRules.violations(connection);
        if (!violations.isEmpty()) {
            throw new SeedBundleException("Relationship rules failed after the inserts: " + violations);
        }
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // If the rollback itself fails the server rolls back when the session ends.
        }
    }

    private static Map<String, Object> columns(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], pairs[i + 1]);
        }
        return map;
    }
}
