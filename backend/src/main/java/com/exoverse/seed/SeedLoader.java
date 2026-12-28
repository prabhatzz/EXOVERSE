package com.exoverse.seed;

import com.exoverse.seed.SeedBundle.Category;
import com.exoverse.seed.SeedBundle.Event;
import com.exoverse.seed.SeedBundle.Measurement;
import com.exoverse.seed.SeedBundle.Property;
import com.exoverse.seed.SeedBundle.Source;
import com.exoverse.seed.SeedBundle.Topic;
import com.exoverse.topics.domain.SourceIdentity;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Loads a validated {@link SeedBundle} into the database. This is deliberately <b>not</b> an
 * ingestion framework: no providers, staging tables or scheduling, only one reviewed bundle.
 *
 * <p>An apply run:
 *
 * <ol>
 *   <li>validates the bundle and cross-checks fixture-origin rows against the committed fixture
 *       (no database access at all);
 *   <li>takes a named lock, scoped to the target database, so two runs against it cannot overlap;
 *   <li>runs every insert on one connection in <b>one transaction</b>, using DML only (a DDL
 *       statement would end a MySQL transaction implicitly);
 *   <li>inserts each row by its natural key: absent rows are inserted, identical rows are
 *       skipped, and a row that exists with <b>different</b> content aborts the run. Existing rows
 *       are never updated or deleted;
 *   <li>runs the {@link SeedInvariantRules} and the primary-selection check on the uncommitted
 *       state, and commits only if they hold. Any error rolls everything back.
 * </ol>
 *
 * <p>A dry run does the same reading and comparing on a read-only connection and never inserts.
 *
 * <p>This class has no Spring annotations, so the application never instantiates it. It runs only
 * when {@link SeedMain} (or a test) calls it.
 */
public final class SeedLoader {

    private final Connection connection;
    private final Path fixtureDirectory;
    private final SeedLock lock;

    /** A loader with no fixtures: a bundle with fixture-origin rows is rejected, never trusted. */
    public SeedLoader(Connection connection) {
        this(connection, null);
    }

    /**
     * @param fixtureDirectory the folder of the committed archive fixtures that fixture-origin
     *        rows are checked against, or null if there are none
     */
    public SeedLoader(Connection connection, Path fixtureDirectory) {
        this.connection = Objects.requireNonNull(connection);
        this.fixtureDirectory = fixtureDirectory;
        this.lock = new SeedLock(connection);
    }

    /** The named lock for a database; see {@link SeedLock#lockName(String)}. */
    static String lockName(String database) {
        return SeedLock.lockName(database);
    }

    /** Everything that can be checked without the database, in the order it is cheapest to fail. */
    private void preflight(SeedBundle bundle) {
        SeedBundleValidator.validate(bundle);
        FixtureCrossCheck.validate(bundle, fixtureDirectory);
    }

    /** Validates and compares, without writing. */
    public SeedReport plan(SeedBundle bundle) {
        preflight(bundle);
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
    public SeedReport apply(SeedBundle bundle) {
        preflight(bundle);
        return SeedTransaction.run(connection, lock, "seed", () -> {
            SeedReport report = execute(bundle, true);
            postChecks(bundle);
            return report;
        });
    }

    // ---- the inserts --------------------------------------------------------------------------

    private SeedReport execute(SeedBundle bundle, boolean write) throws SQLException {
        SeedReport report = new SeedReport(write, bundle.bundleVersion(), bundle.checksum());
        SeedUpserter upserter = new SeedUpserter(connection, write, report);

        Map<String, Long> categoryIds = new HashMap<>();
        for (Category c : bundle.categories()) {
            Map<String, Object> cols = columns("slug", c.slug(), "name", c.name(), "display_order", c.displayOrder());
            categoryIds.put(c.slug(), upserter.upsert("category", "id", List.of("slug"), cols));
        }

        Map<String, Long> propertyIds = new HashMap<>();
        for (Property p : bundle.properties()) {
            Map<String, Object> cols = columns("property_key", p.key(), "label", p.label(), "canonical_unit",
                    p.canonicalUnit(), "value_type", p.valueType().name(), "display_order", p.displayOrder(),
                    "description", p.description());
            propertyIds.put(p.key(), upserter.upsert("property_definition", "id", List.of("property_key"), cols));
        }

        Map<String, Long> sourceIds = new HashMap<>();
        for (Source s : bundle.sources()) {
            SourceIdentity identity = SourceIdentity.of(s.doi(), s.arxivId(), s.url());
            Map<String, Object> cols = columns("reference_label", s.referenceLabel(), "title", s.title(), "publisher",
                    s.publisher(), "source_type", s.sourceType().name(), "doi", s.doi(), "arxiv_id", s.arxivId(),
                    "url", s.url(), "retrieved_on", s.retrievedOn(), "published_on", s.publishedOn(),
                    "published_on_precision", s.publishedOnPrecision() == null ? null : s.publishedOnPrecision().name(),
                    "license_note", s.licenseNote(), "verification_status", s.verificationStatus().name());
            String keyColumn = s.doi() != null ? "doi" : s.arxivId() != null ? "arxiv_id" : "url";
            sourceIds.put(identity.value(), upserter.upsert("source", "id", List.of(keyColumn), cols));
        }

        Map<String, Long> topicIds = new HashMap<>();
        for (Topic t : bundle.topics()) {
            Map<String, Object> cols = columns("slug", t.slug(), "name", t.name(), "category_id",
                    categoryIds.get(t.categorySlug()), "short_description", t.shortDescription(), "long_description",
                    t.longDescription(), "evidence_label", t.evidenceLabel().name(), "research_status",
                    t.researchStatus().name(), "research_status_note", t.researchStatusNote(), "publication_status",
                    t.publicationStatus().name());
            long topicId = upserter.upsert("topic", "id", List.of("slug"), cols);
            topicIds.put(t.slug(), topicId);

            for (String alias : t.aliases()) {
                upserter.upsert("topic_alias", "id", List.of("topic_id", "alias"),
                        columns("topic_id", topicId, "alias", alias));
            }
            for (String identity : t.sourceIdentities()) {
                upserter.upsert("topic_source", null, List.of("topic_id", "source_id"),
                        columns("topic_id", topicId, "source_id", sourceIds.get(identity)));
            }
            for (Event e : t.events()) {
                Map<String, Object> eventCols = columns("topic_id", topicId, "event_year", e.year(), "event_date",
                        e.date(), "event_type", e.type().name(), "description", e.description(), "source_id",
                        e.sourceIdentity() == null ? null : sourceIds.get(e.sourceIdentity()));
                upserter.upsert("discovery_event", "id",
                        List.of("topic_id", "event_year", "event_type", "description"), eventCols);
            }
        }

        for (Measurement m : bundle.measurements()) {
            Map<String, Object> cols = columns(
                    "topic_id", topicIds.get(m.topicSlug()),
                    "property_id", propertyIds.get(m.propertyKey()),
                    "value_number", m.valueNumber(),
                    "value_text", m.valueText(),
                    "unit", m.unit(),
                    "uncertainty_plus", m.uncertaintyPlus(),
                    "uncertainty_minus", m.uncertaintyMinus(),
                    "limit_flag", m.limitFlag().name(),
                    "original_value", m.originalValue(),
                    "original_unit", m.originalUnit(),
                    "value_kind", m.valueKind().name(),
                    "evidence_label", m.evidenceLabel().name(),
                    "source_id", sourceIds.get(m.sourceIdentity()),
                    "retrieved_at", m.retrievedAt(),
                    "raw_sha256", m.rawSha256(),
                    "verification_status", m.verificationStatus().name(),
                    "publication_status", m.publicationStatus().name(),
                    "is_primary", m.primary(),
                    "selection_note", m.selectionNote(),
                    "measurement_hash", m.expectedHash(),
                    "published_at", m.publishedAt());
            upserter.upsert("topic_measurement", "id", List.of("measurement_hash"), cols);
        }
        return report;
    }

    // ---- checks on the uncommitted state ------------------------------------------------------

    private void postChecks(SeedBundle bundle) throws SQLException {
        Map<String, List<String>> violations = SeedInvariantRules.violations(connection);
        if (!violations.isEmpty()) {
            throw new SeedBundleException("Source-verification rules failed after the inserts: " + violations);
        }
        checkNoMeasurements(bundle);
        Map<String, Integer> expectedPrimaries = new LinkedHashMap<>();
        for (Measurement m : bundle.measurements()) {
            expectedPrimaries.merge(m.topicSlug() + "|" + m.propertyKey(), m.primary() ? 1 : 0, Integer::sum);
        }
        // Zero is a statement only for a noPrimary property. For any other property, a bundle of alternates
        // says nothing about the primary, which an earlier bundle may already have loaded.
        Set<String> noPrimary = bundle.properties().stream().filter(Property::noPrimary).map(Property::key)
                .collect(Collectors.toSet());
        expectedPrimaries.entrySet().removeIf(entry -> entry.getValue() == 0
                && !noPrimary.contains(entry.getKey().split("\\|", 2)[1]));
        String sql = "SELECT COUNT(*) FROM topic_measurement m JOIN topic t ON t.id = m.topic_id "
                + "JOIN property_definition p ON p.id = m.property_id WHERE t.slug = ? AND p.property_key = ? "
                + "AND m.is_primary AND m.publication_status = 'PUBLISHED' AND m.superseded_by_id IS NULL";
        for (Map.Entry<String, Integer> entry : expectedPrimaries.entrySet()) {
            String[] parts = entry.getKey().split("\\|", 2);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, parts[0]);
                statement.setString(2, parts[1]);
                try (ResultSet rs = statement.executeQuery()) {
                    rs.next();
                    int actual = rs.getInt(1);
                    if (actual != entry.getValue()) {
                        throw new SeedBundleException("Primary selection check failed for " + parts[0] + " / "
                                + parts[1] + ": the bundle names " + entry.getValue() + " primary, the database has "
                                + actual);
                    }
                }
            }
        }
    }

    /** The validator refuses such a row in the bundle; this finds one that an earlier bundle published. */
    private void checkNoMeasurements(SeedBundle bundle) throws SQLException {
        String sql = "SELECT COUNT(*) FROM topic_measurement m JOIN topic t ON t.id = m.topic_id "
                + "JOIN property_definition p ON p.id = m.property_id WHERE t.slug = ? AND p.property_key = ? "
                + "AND m.publication_status = 'PUBLISHED'";
        for (Property property : bundle.properties()) {
            if (!property.noMeasurements()) {
                continue;
            }
            for (Topic topic : bundle.topics()) {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, topic.slug());
                    statement.setString(2, property.key());
                    try (ResultSet rs = statement.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            throw new SeedBundleException(topic.slug() + " / " + property.key()
                                    + ": the property has no measurements by owner decision, but the database publishes "
                                    + rs.getInt(1));
                        }
                    }
                }
            }
        }
    }

    // ---- helpers ------------------------------------------------------------------------------

    private static Map<String, Object> columns(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], pairs[i + 1]);
        }
        return map;
    }
}
