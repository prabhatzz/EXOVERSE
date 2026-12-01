package com.exoverse.seed;

import static com.exoverse.seed.SeedTestBundles.FAKE_SHA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.seed.SeedTestBundles.Bundle;
import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.support.SeedInvariants;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The seed loader against a real MySQL 8.4 database migrated by Flyway. These tests are how the
 * transaction behaviour is <b>proved</b>: nothing about MySQL is assumed. All data is synthetic.
 */
class SeedLoaderTest {

    private static final List<String> TABLES = List.of("category", "property_definition", "source", "topic",
            "topic_alias", "topic_source", "discovery_event", "topic_measurement");

    @TempDir
    Path directory;

    private DataSource dataSource;
    private JdbcTemplate jdbc;

    @BeforeEach
    void freshMigratedDatabase() {
        dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
    }

    // ---- helpers ------------------------------------------------------------------------------

    private SeedBundle read(Bundle bundle) {
        return bundle.read(directory);
    }

    private SeedReport apply(SeedBundle bundle) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return new SeedLoader(connection).apply(bundle);
        }
    }

    private SeedReport plan(SeedBundle bundle) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return new SeedLoader(connection).plan(bundle);
        }
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    private Map<String, Object> snapshot() {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        for (String table : TABLES) {
            snapshot.put(table + " rows", count(table));
            snapshot.put(table + " checksum", jdbc.queryForMap("CHECKSUM TABLE " + table).get("Checksum"));
        }
        return snapshot;
    }

    /** AUTO_INCREMENT counters, read on one connection with the statistics cache disabled. */
    private Map<String, Object> autoIncrements() {
        return jdbc.execute((Connection connection) -> {
            Map<String, Object> result = new LinkedHashMap<>();
            try (var statement = connection.createStatement()) {
                statement.execute("SET SESSION information_schema_stats_expiry = 0");
                try (var rs = statement.executeQuery("SELECT TABLE_NAME, AUTO_INCREMENT FROM information_schema.TABLES "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME IN ('category','property_definition',"
                        + "'source','topic','topic_alias','discovery_event','topic_measurement') ORDER BY TABLE_NAME")) {
                    while (rs.next()) {
                        result.put(rs.getString(1), rs.getObject(2));
                    }
                }
            }
            return result;
        });
    }

    private void assertNothingWasWritten(Map<String, Object> before) {
        assertThat(snapshot()).isEqualTo(before);
        TABLES.forEach(table -> assertThat(count(table)).as(table).isZero());
    }

    /** A connection whose Nth INSERT fails, to simulate a failure partway through the run. */
    private static Connection failingOnInsert(Connection real, int failOnUpdate) {
        AtomicInteger updates = new AtomicInteger();
        return (Connection) Proxy.newProxyInstance(SeedLoaderTest.class.getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    Object result = invoke(real, method, args);
                    if (method.getName().equals("prepareStatement") && result instanceof PreparedStatement statement) {
                        return Proxy.newProxyInstance(SeedLoaderTest.class.getClassLoader(),
                                new Class<?>[] {PreparedStatement.class}, (p, m, a) -> {
                                    if (m.getName().equals("executeUpdate")
                                            && updates.incrementAndGet() == failOnUpdate) {
                                        throw new SQLException("injected failure on insert " + failOnUpdate);
                                    }
                                    return invoke(statement, m, a);
                                });
                    }
                    return result;
                });
    }

    /** A connection that dies at commit time, as if the process were killed before the commit. */
    private static Connection dyingAtCommit(Connection real) {
        return (Connection) Proxy.newProxyInstance(SeedLoaderTest.class.getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("commit")) {
                        real.close();
                        throw new SQLException("connection lost before commit");
                    }
                    return invoke(real, method, args);
                });
    }

    private static Object invoke(Object target, java.lang.reflect.Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    // ---- dry run ------------------------------------------------------------------------------

    @Test
    void aDryRunReportsThePlanAndWritesNothingNotEvenAnAutoIncrementValue() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        Map<String, Object> before = snapshot();
        Map<String, Object> autoBefore = autoIncrements();

        SeedReport report = plan(bundle);

        assertThat(report.applied()).isFalse();
        assertThat(report.inserted()).isEqualTo(15);
        assertThat(report.unchanged()).isZero();
        assertThat(snapshot()).isEqualTo(before);
        assertThat(autoIncrements()).isEqualTo(autoBefore);
        assertThat(report.format()).contains("DRY RUN").contains("nothing was written");
    }

    @Test
    void aDryRunAfterAnApplyReportsNoChangesAndStillDetectsConflicts() throws Exception {
        Bundle original = SeedTestBundles.valid();
        apply(read(original));

        assertThat(plan(read(original)).inserted()).isZero();

        Bundle changed = SeedTestBundles.valid();
        changed.topic().put("name", "A different name");
        SeedBundle conflicting = changed.read(directory);
        assertThatThrownBy(() -> plan(conflicting))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("Conflict in topic");
    }

    // ---- first execution ----------------------------------------------------------------------

    @Test
    void theFirstApplyInsertsEverythingWithTheBundlesExplicitStatuses() throws Exception {
        Bundle source = SeedTestBundles.valid();
        SeedReport report = apply(read(source));

        assertThat(report.applied()).isTrue();
        assertThat(report.inserted()).isEqualTo(15);
        assertThat(report.inserted("topic_measurement")).isEqualTo(4);
        assertThat(report.inserted("topic_alias")).isEqualTo(2);
        TABLES.forEach(table -> assertThat(count(table)).as(table).isEqualTo(report.inserted(table)));

        assertThat(jdbc.queryForObject("SELECT publication_status FROM topic WHERE slug = 'synthetic-world'",
                String.class)).isEqualTo("PUBLISHED");
        assertThat(jdbc.queryForObject("SELECT evidence_label FROM topic WHERE slug = 'synthetic-world'",
                String.class)).isEqualTo("OBSERVED");

        Map<String, Object> radius = row("synthetic_radius", true);
        assertThat((java.math.BigDecimal) radius.get("value_number")).isEqualByComparingTo("0.92");
        assertThat((java.math.BigDecimal) radius.get("uncertainty_plus")).isEqualByComparingTo("0.013");
        assertThat((java.math.BigDecimal) radius.get("uncertainty_minus")).isEqualByComparingTo("0.012");
        assertThat(radius.get("unit")).isEqualTo("Earth radii");
        assertThat(radius.get("verification_status")).isEqualTo("VERIFIED");
        assertThat(radius.get("publication_status")).isEqualTo("PUBLISHED");
        assertThat(radius.get("value_kind")).isEqualTo("MEASURED");
        assertThat(radius.get("evidence_label")).isEqualTo("ESTABLISHED");
        assertThat(((Number) radius.get("primary_guard")).intValue()).isEqualTo(1);
        assertThat(radius.get("raw_sha256")).isNull();
        assertThat(radius.get("retrieved_at")).isNull();
        assertThat(radius.get("external_record_id")).isNull();
        assertThat(radius.get("dataset_id")).isNull();

        Map<String, Object> zero = row("synthetic_count", true);
        assertThat((java.math.BigDecimal) zero.get("value_number")).isEqualByComparingTo("0");
        assertThat(zero.get("uncertainty_plus")).as("absent stays NULL, never 0").isNull();
        assertThat(zero.get("uncertainty_minus")).isNull();

        Map<String, Object> fixtureRow = row("synthetic_radius", false);
        assertThat(fixtureRow.get("raw_sha256")).isEqualTo(FAKE_SHA);
        assertThat(fixtureRow.get("retrieved_at")).isNotNull();
        assertThat(fixtureRow.get("primary_guard")).isNull();

        Map<String, Object> limit = row("synthetic_count", false);
        assertThat(limit.get("limit_flag")).isEqualTo("UPPER");
        assertThat(limit.get("uncertainty_plus")).isNull();

        List<String> storedHashes = jdbc.queryForList("SELECT measurement_hash FROM topic_measurement", String.class);
        List<String> expected = source.list("measurements").stream().map(m -> (String) m.get("expectedHash")).toList();
        assertThat(storedHashes).containsExactlyInAnyOrderElementsOf(expected);

        assertThat(SeedInvariants.violations(jdbc)).isEmpty();
    }

    private Map<String, Object> row(String property, boolean primary) {
        return jdbc.queryForMap("SELECT m.* FROM topic_measurement m JOIN property_definition p ON p.id = m.property_id "
                + "WHERE p.property_key = ? AND m.is_primary = ?" + (primary ? "" : " ORDER BY m.id LIMIT 1"),
                property, primary);
    }

    // ---- repeated execution and duplicates ----------------------------------------------------

    @Test
    void aRepeatedApplyChangesNothing() throws Exception {
        apply(read(SeedTestBundles.valid()));
        Map<String, Object> afterFirst = snapshot();

        SeedReport second = apply(read(SeedTestBundles.valid()));

        assertThat(second.inserted()).isZero();
        assertThat(second.unchanged()).isEqualTo(15);
        assertThat(snapshot()).isEqualTo(afterFirst);
    }

    @Test
    void anIdenticalExistingRowIsSkippedAndOnlyTheNewRowIsInserted() throws Exception {
        apply(read(SeedTestBundles.valid()));

        Bundle extended = SeedTestBundles.valid();
        extended.addMeasurement(SeedTestBundles.paperMeasurement("synthetic_count", SeedTestBundles.ID_B, "7", "count",
                false));
        SeedReport report = apply(extended.read(directory));

        assertThat(report.inserted()).isEqualTo(1);
        assertThat(report.inserted("topic_measurement")).isEqualTo(1);
        assertThat(report.unchanged()).isEqualTo(15);
        assertThat(count("topic_measurement")).isEqualTo(5);
    }

    @Test
    void aRowWithTheSameKeyButDifferentContentAbortsAndLeavesTheDatabaseUnchanged() throws Exception {
        apply(read(SeedTestBundles.valid()));
        Map<String, Object> afterFirst = snapshot();

        Bundle conflicting = SeedTestBundles.valid();
        conflicting.measurement(0).put("selectionNote", "a changed note: the seed never overwrites");
        SeedBundle bundle = conflicting.read(directory);

        assertThatThrownBy(() -> apply(bundle))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("Conflict in topic_measurement")
                .hasMessageContaining("never overwrites")
                .hasMessageContaining("nothing was committed");
        assertThat(snapshot()).isEqualTo(afterFirst);
    }

    // ---- failure and rollback -----------------------------------------------------------------

    @Test
    void aFailureMidwayRollsBackEveryRowOfTheRun() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        Map<String, Object> before = snapshot();

        try (Connection real = dataSource.getConnection()) {
            Connection failing = failingOnInsert(real, 9);
            assertThatThrownBy(() -> new SeedLoader(failing).apply(bundle))
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("injected failure")
                    .hasMessageContaining("rolled back");
        }

        assertNothingWasWritten(before);
    }

    @Test
    void aDatabaseErrorOnTheVeryLastInsertRollsBackEverythingBefore() throws Exception {
        Bundle bundle = SeedTestBundles.valid();
        // 501 characters do not fit selection_note VARCHAR(500); the bundle checks do not look at this
        bundle.measurement(3).put("selectionNote", "x".repeat(501));
        SeedBundle read = bundle.read(directory);
        Map<String, Object> before = snapshot();

        assertThatThrownBy(() -> apply(read))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("rolled back");

        assertNothingWasWritten(before);
    }

    @Test
    void aConnectionThatDiesBeforeCommitLeavesNothingBehind() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        Map<String, Object> before = snapshot();

        try (Connection real = dataSource.getConnection()) {
            Connection dying = dyingAtCommit(real);
            assertThatThrownBy(() -> new SeedLoader(dying).apply(bundle)).isInstanceOf(SeedBundleException.class);
        }

        assertNothingWasWritten(before);
    }

    @Test
    void aFailedPostInsertCheckRollsBackTheWholeRun() throws Exception {
        // The bundle itself is fine, but the database already holds a published topic that lists an
        // UNVERIFIED source. The source-verification rules run on the uncommitted state over the
        // whole database, fail, and the entire run is rolled back.
        SchemaFixture db = SchemaFixture.on(jdbc);
        long topic = db.topic(db.unique("preexisting"), db.category(), "PUBLISHED");
        long unverified = db.insert("source", "reference_label", "Preexisting", "title", "An unverified source",
                "source_type", "JOURNAL_ARTICLE", "doi", "10.1000/preexisting", "verification_status", "UNVERIFIED");
        db.insert("topic_source", "topic_id", topic, "source_id", unverified);
        Map<String, Object> before = snapshot();

        assertThatThrownBy(() -> apply(read(SeedTestBundles.valid())))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("Source-verification rules failed after the inserts")
                .hasMessageContaining("nothing was committed");

        assertThat(snapshot()).isEqualTo(before);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM topic WHERE slug = 'synthetic-world'", Integer.class))
                .isZero();
    }

    // ---- existing data stays unchanged --------------------------------------------------------

    @Test
    void unrelatedExistingDataIsByteForByteUnchangedAfterASuccessfulAndAFailedRun() throws Exception {
        SchemaFixture db = SchemaFixture.on(jdbc);
        long category = db.insert("category", "slug", "unrelated-category", "name", "Unrelated");
        db.topic("unrelated-topic", category, "PUBLISHED");
        List<Map<String, Object>> categoriesBefore = jdbc.queryForList("SELECT * FROM category WHERE slug = 'unrelated-category'");
        List<Map<String, Object>> topicsBefore = jdbc.queryForList("SELECT * FROM topic WHERE slug = 'unrelated-topic'");

        apply(read(SeedTestBundles.valid()));
        assertThat(jdbc.queryForList("SELECT * FROM category WHERE slug = 'unrelated-category'")).isEqualTo(categoriesBefore);
        assertThat(jdbc.queryForList("SELECT * FROM topic WHERE slug = 'unrelated-topic'")).isEqualTo(topicsBefore);

        Bundle conflicting = SeedTestBundles.valid();
        conflicting.topic().put("name", "Changed");
        assertThatThrownBy(() -> apply(conflicting.read(directory))).isInstanceOf(SeedBundleException.class);
        assertThat(jdbc.queryForList("SELECT * FROM topic WHERE slug = 'unrelated-topic'")).isEqualTo(topicsBefore);
    }

    @Test
    void anExistingConflictingTopicIsNeverOverwritten() throws Exception {
        SchemaFixture db = SchemaFixture.on(jdbc);
        // an identical category (so the conflict is in the topic), then a topic with a different name
        long category = db.insert("category", "slug", "synthetic-category", "name", "Synthetic category",
                "display_order", 1);
        db.insert("topic", "slug", "synthetic-world", "name", "Pre-existing name", "category_id", category,
                "evidence_label", "OBSERVED", "publication_status", "DRAFT");
        Map<String, Object> before = snapshot();

        assertThatThrownBy(() -> apply(read(SeedTestBundles.valid())))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("Conflict in topic");

        assertThat(snapshot()).isEqualTo(before);
        assertThat(jdbc.queryForObject("SELECT name FROM topic WHERE slug = 'synthetic-world'", String.class))
                .isEqualTo("Pre-existing name");
    }

    // ---- exclusive run ------------------------------------------------------------------------

    @Test
    void aSecondRunWhileTheLockIsHeldIsRefusedAndChangesNothing() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        Map<String, Object> before = snapshot();

        try (Connection other = dataSource.getConnection();
                var statement = other.createStatement()) {
            try (var rs = statement.executeQuery("SELECT GET_LOCK('exoverse_seed', 0)")) {
                rs.next();
                assertThat(rs.getInt(1)).isEqualTo(1);
            }
            assertThatThrownBy(() -> apply(bundle))
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("holds the lock");
            statement.executeQuery("SELECT RELEASE_LOCK('exoverse_seed')").close();
        }

        assertNothingWasWritten(before);
        assertThat(apply(bundle).inserted()).isEqualTo(15); // and the lock is free again
    }

    @Test
    void theLockIsReleasedAfterAFailedRun() throws Exception {
        Bundle conflicting = SeedTestBundles.valid();
        conflicting.measurement(0).put("selectionNote", "y".repeat(501));
        assertThatThrownBy(() -> apply(conflicting.read(directory))).isInstanceOf(SeedBundleException.class);

        assertThat(apply(read(SeedTestBundles.valid())).inserted()).isEqualTo(15);
    }

    // ---- the bundle is validated before the database is touched --------------------------------

    @Test
    void anInvalidBundleIsRejectedBeforeAnyStatementRuns() throws Exception {
        Bundle bundle = SeedTestBundles.valid();
        bundle.measurement(0).put("verificationStatus", "UNVERIFIED");
        SeedBundle read = bundle.read(directory);
        Map<String, Object> autoBefore = autoIncrements();

        assertThatThrownBy(() -> apply(read)).isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("must be VERIFIED");

        assertThat(autoIncrements()).as("no statement ran, so no counter moved").isEqualTo(autoBefore);
        assertThat(count("topic_measurement")).isZero();
    }
}
