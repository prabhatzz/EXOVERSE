package com.exoverse.seed;

import com.exoverse.seed.SeedBundle.Category;
import com.exoverse.seed.SeedBundle.Event;
import com.exoverse.seed.SeedBundle.Measurement;
import com.exoverse.seed.SeedBundle.Property;
import com.exoverse.seed.SeedBundle.Source;
import com.exoverse.seed.SeedBundle.Topic;
import com.exoverse.topics.domain.SourceIdentity;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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

    private static final String LOCK_PREFIX = "exoverse_seed:";
    /** MySQL rejects a named lock longer than 64 characters. */
    private static final int MAX_LOCK_NAME = 64;

    private final Connection connection;
    private final Path fixtureDirectory;
    private String heldLock;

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
    }

    /**
     * The named lock for a database. Locks are server-wide in MySQL, so the name carries the
     * database identity: two databases on one server do not block each other, and two runs
     * against the same database do. The readable part is shortened and a hash of the full name
     * keeps it unique, so the result always fits MySQL's 64-character limit.
     */
    static String lockName(String database) {
        String readable = database.replaceAll("[^A-Za-z0-9_]", "_");
        if (readable.length() > 24) {
            readable = readable.substring(0, 24);
        }
        String name = LOCK_PREFIX + readable + ":" + sha256Prefix(database, 16);
        if (name.length() > MAX_LOCK_NAME) {
            throw new IllegalStateException("The lock name is longer than MySQL allows: " + name);
        }
        return name;
    }

    private static String sha256Prefix(String text, int hexCharacters) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).substring(0, hexCharacters);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the JDK", e);
        }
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
        boolean originalAutoCommit = true;
        boolean locked = false;
        try {
            originalAutoCommit = connection.getAutoCommit();
            locked = acquireLock();
            connection.setAutoCommit(false);
            SeedReport report = execute(bundle, true);
            postChecks(bundle);
            connection.commit();
            return report;
        } catch (SQLException | RuntimeException e) {
            rollbackQuietly();
            if (e instanceof SeedBundleException seed) {
                throw new SeedBundleException(seed.getMessage() + " (nothing was committed)", seed);
            }
            throw new SeedBundleException("The seed failed and was rolled back (nothing was committed): "
                    + e.getMessage(), e);
        } finally {
            try {
                connection.setAutoCommit(originalAutoCommit);
            } catch (SQLException ignored) {
                // The connection is discarded by the caller.
            }
            if (locked) {
                releaseLock();
            }
        }
    }

    // ---- the inserts --------------------------------------------------------------------------

    private SeedReport execute(SeedBundle bundle, boolean write) throws SQLException {
        SeedReport report = new SeedReport(write, bundle.bundleVersion(), bundle.checksum());
        Upserter upserter = new Upserter(connection, write, report);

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
        Map<String, Integer> expectedPrimaries = new LinkedHashMap<>();
        for (Measurement m : bundle.measurements()) {
            expectedPrimaries.merge(m.topicSlug() + "|" + m.propertyKey(), m.primary() ? 1 : 0, Integer::sum);
        }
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

    // ---- lock and rollback --------------------------------------------------------------------

    private boolean acquireLock() throws SQLException {
        String name = lockName(currentDatabase());
        try (PreparedStatement statement = connection.prepareStatement("SELECT GET_LOCK(?, 0)")) {
            statement.setString(1, name);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                if (rs.getInt(1) != 1) {
                    throw new SeedBundleException("Another seed run holds the lock '" + name
                            + "' for this database; nothing was changed");
                }
                heldLock = name;
                return true;
            }
        }
    }

    /** The database this connection writes to; its identity is part of the lock name. */
    private String currentDatabase() throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery("SELECT DATABASE()")) {
            rs.next();
            String database = rs.getString(1);
            if (database == null || database.isBlank()) {
                throw new SeedBundleException("The connection has no database selected; the seed needs a target "
                        + "database to lock");
            }
            return database;
        }
    }

    private void releaseLock() {
        try (PreparedStatement statement = connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            statement.setString(1, heldLock);
            statement.executeQuery().close();
        } catch (SQLException ignored) {
            // The lock is released anyway when the session ends.
        } finally {
            heldLock = null;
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

    // ---- natural-key insert --------------------------------------------------------------------

    /** Finds a row by natural key, compares it, and inserts it when absent. Never updates. */
    private static final class Upserter {

        private final Connection connection;
        private final boolean write;
        private final SeedReport report;
        private long fakeId = 0;

        Upserter(Connection connection, boolean write, SeedReport report) {
            this.connection = connection;
            this.write = write;
            this.report = report;
        }

        long upsert(String table, String idColumn, List<String> keyColumns, Map<String, Object> columns)
                throws SQLException {
            List<String> select = new ArrayList<>();
            if (idColumn != null) {
                select.add(idColumn);
            }
            select.addAll(columns.keySet());
            StringBuilder where = new StringBuilder();
            for (String key : keyColumns) {
                where.append(where.length() == 0 ? "" : " AND ").append(key).append(" <=> ?");
            }
            String sql = "SELECT " + String.join(", ", select) + " FROM " + table + " WHERE " + where;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                int index = 1;
                for (String key : keyColumns) {
                    bind(statement, index++, columns.get(key));
                }
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        compare(table, keyColumns, columns, rs);
                        report.count(table, false);
                        return idColumn == null ? 0 : rs.getLong(idColumn);
                    }
                }
            }
            report.count(table, true);
            if (!write) {
                return --fakeId;
            }
            return insert(table, idColumn, columns);
        }

        private void compare(String table, List<String> keyColumns, Map<String, Object> expected, ResultSet rs)
                throws SQLException {
            for (Map.Entry<String, Object> entry : expected.entrySet()) {
                Object actual = normalise(rs.getObject(entry.getKey()));
                Object wanted = normalise(entry.getValue());
                if (!same(wanted, actual)) {
                    StringBuilder key = new StringBuilder();
                    for (String k : keyColumns) {
                        key.append(key.length() == 0 ? "" : ", ").append(k).append('=').append(expected.get(k));
                    }
                    throw new SeedBundleException("Conflict in " + table + " (" + key + "): column '"
                            + entry.getKey() + "' is " + actual + " in the database but " + wanted
                            + " in the bundle. The seed never overwrites an existing row; correct forward through "
                            + "the superseding and retirement rules");
                }
            }
        }

        private long insert(String table, String idColumn, Map<String, Object> columns) throws SQLException {
            String names = String.join(", ", columns.keySet());
            String marks = String.join(", ", java.util.Collections.nCopies(columns.size(), "?"));
            String sql = "INSERT INTO " + table + " (" + names + ") VALUES (" + marks + ")";
            try (PreparedStatement statement = idColumn == null
                    ? connection.prepareStatement(sql)
                    : connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                int index = 1;
                for (Object value : columns.values()) {
                    bind(statement, index++, value);
                }
                statement.executeUpdate();
                if (idColumn == null) {
                    return 0;
                }
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No generated key returned for " + table);
                    }
                    return keys.getLong(1);
                }
            }
        }

        private static void bind(PreparedStatement statement, int index, Object value) throws SQLException {
            if (value == null) {
                statement.setNull(index, Types.NULL);
            } else {
                statement.setObject(index, value);
            }
        }

        private static Object normalise(Object value) {
            if (value instanceof BigDecimal decimal) {
                return decimal.signum() == 0 ? BigDecimal.ZERO : decimal.stripTrailingZeros();
            }
            if (value instanceof Boolean || value instanceof String) {
                return value;
            }
            if (value instanceof Number number) {
                return BigDecimal.valueOf(number.longValue());
            }
            if (value instanceof java.sql.Date date) {
                return date.toLocalDate();
            }
            if (value instanceof Timestamp timestamp) {
                return timestamp.toLocalDateTime();
            }
            if (value instanceof LocalDate || value instanceof LocalDateTime) {
                return value;
            }
            return value;
        }

        private static boolean same(Object wanted, Object actual) {
            if (wanted instanceof BigDecimal a && actual instanceof BigDecimal b) {
                return a.compareTo(b) == 0;
            }
            if (wanted instanceof Boolean flag && actual instanceof BigDecimal number) {
                return flag == (number.signum() != 0);
            }
            return Objects.equals(wanted, actual);
        }
    }
}
