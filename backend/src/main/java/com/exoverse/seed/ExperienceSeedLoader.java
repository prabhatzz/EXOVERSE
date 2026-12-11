package com.exoverse.seed;

import com.exoverse.seed.ExperienceBundle.Experience;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Loads a validated {@link ExperienceBundle} into the database. It is separate from
 * {@link SeedLoader} and {@link RelationshipSeedLoader} on purpose, so the experience workflow
 * cannot change how the other bundles behave. It shares only {@link SeedUpserter} (the append-only
 * insert-or-compare rules) and {@link SeedLock} (the per-database named lock).
 *
 * <p>An apply run:
 * <ol>
 *   <li>validates the bundle (no database access);
 *   <li>takes the named lock and opens <b>one transaction</b>;
 *   <li>runs a read-only preflight and reports all problems together: the existing data must not
 *       already break {@link ExperienceInvariantRules} on any topic, each linked topic must exist
 *       and be PUBLISHED, and no topic may end up with more than one PUBLISHED experience once the
 *       bundle is combined with what the database already holds;
 *   <li>inserts experiences by slug and their topic links by (experience, topic): absent rows are
 *       inserted, identical rows are skipped, and a row that exists with different content aborts
 *       the run. Nothing is ever updated or deleted, so a retired or edited experience is never
 *       revived or overwritten;
 *   <li>runs {@link ExperienceInvariantRules} again on the uncommitted state, as a defensive check,
 *       and commits only if they hold. Any error rolls everything back.
 * </ol>
 *
 * <p>A dry run runs the same preflight and comparisons on a read-only connection and never
 * inserts, so it reports the same pre-write problems that apply would.
 * This class has no Spring annotations, so the application never instantiates it.
 */
public final class ExperienceSeedLoader {

    private final Connection connection;
    private final SeedLock lock;

    public ExperienceSeedLoader(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
        this.lock = new SeedLock(connection);
    }

    /** Validates and compares, without writing. */
    public SeedReport plan(ExperienceBundle bundle) {
        ExperienceBundleValidator.validate(bundle);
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
    public SeedReport apply(ExperienceBundle bundle) {
        ExperienceBundleValidator.validate(bundle);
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
            throw new SeedBundleException("The experience seed failed and was rolled back (nothing was committed): "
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

    private SeedReport execute(ExperienceBundle bundle, boolean write) throws SQLException {
        SeedReport report = new SeedReport(write, String.valueOf(bundle.bundleVersion()), bundle.checksum());
        resolveReferences(bundle);

        SeedUpserter upserter = new SeedUpserter(connection, write, report);
        for (Experience experience : bundle.experiences()) {
            Map<String, Object> cols = columns(
                    "slug", experience.slug(),
                    "title", experience.title(),
                    "experience_type", experience.experienceType(),
                    "evidence_label", experience.evidenceLabel().name(),
                    "description", experience.description(),
                    "publication_status", "PUBLISHED");
            long experienceId = upserter.upsert("experience", "id", List.of("slug"), cols);
            for (String topic : experience.topics()) {
                upserter.upsert("experience_topic", null, List.of("experience_id", "topic_id"),
                        columns("experience_id", experienceId, "topic_id", topicId(topic)));
            }
        }
        return report;
    }

    /**
     * The read-only preflight, shared by the dry run and apply and run before any row is written. It
     * reports all problems together: the database must not already break
     * {@link ExperienceInvariantRules} anywhere (including topics this bundle never mentions), each
     * linked topic must exist and be PUBLISHED, and no topic may end up with two PUBLISHED
     * experiences (the bundle's own plus those already in the database).
     */
    private void resolveReferences(ExperienceBundle bundle) throws SQLException {
        List<String> errors = new ArrayList<>();
        ExperienceInvariantRules.violations(connection).forEach((rule, rows) -> rows.forEach(row ->
                errors.add("the database already breaks a rule (" + rule + "): " + row)));
        Map<String, Set<String>> publishedByTopic = new LinkedHashMap<>();
        for (Experience experience : bundle.experiences()) {
            for (String topic : experience.topics()) {
                String label = "experience '" + experience.slug() + "'";
                if (requirePublishedTopic(errors, label, topic)) {
                    publishedByTopic.computeIfAbsent(topic, this::publishedExperiencesOf).add(experience.slug());
                }
            }
        }
        publishedByTopic.forEach((topic, slugs) -> {
            if (slugs.size() > 1) {
                errors.add("topic '" + topic + "' would be linked to more than one published experience: "
                        + slugs + " (at most one is allowed)");
            }
        });
        if (!errors.isEmpty()) {
            throw new SeedBundleException("The experience bundle cannot be applied:\n - "
                    + String.join("\n - ", errors));
        }
    }

    /** True when the topic exists and is PUBLISHED; otherwise records why not. */
    private boolean requirePublishedTopic(List<String> errors, String label, String slug) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement("SELECT publication_status FROM topic WHERE slug = ?")) {
            statement.setString(1, slug);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    errors.add(label + ": topic '" + slug + "' does not exist");
                    return false;
                }
                if (!"PUBLISHED".equals(rs.getString(1))) {
                    errors.add(label + ": topic '" + slug + "' is " + rs.getString(1) + ", not PUBLISHED");
                    return false;
                }
                return true;
            }
        }
    }

    /** Slugs of the PUBLISHED experiences already linked to the topic (a mutable, sorted set). */
    private Set<String> publishedExperiencesOf(String topicSlug) {
        Set<String> slugs = new TreeSet<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT e.slug FROM experience_topic et "
                        + "JOIN experience e ON e.id = et.experience_id AND e.publication_status = 'PUBLISHED' "
                        + "JOIN topic t ON t.id = et.topic_id WHERE t.slug = ?")) {
            statement.setString(1, topicSlug);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    slugs.add(rs.getString(1));
                }
            }
        } catch (SQLException e) {
            throw new SeedBundleException("Cannot read the experiences of topic '" + topicSlug + "': "
                    + e.getMessage(), e);
        }
        return slugs;
    }

    private long topicId(String slug) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM topic WHERE slug = ?")) {
            statement.setString(1, slug);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SeedBundleException("Internal error: no topic '" + slug + "' after reference checks");
                }
                return rs.getLong(1);
            }
        }
    }

    // ---- checks on the uncommitted state ------------------------------------------------------

    private void postChecks() throws SQLException {
        Map<String, List<String>> violations = ExperienceInvariantRules.violations(connection);
        if (!violations.isEmpty()) {
            throw new SeedBundleException("Experience rules failed after the inserts: " + violations);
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
