package com.exoverse.seed;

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
import java.util.concurrent.atomic.AtomicReference;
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
    private Path fixtures;

    @BeforeEach
    void freshMigratedDatabase() {
        dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        fixtures = SeedTestFixtures.write(directory.resolve("fixtures"));
    }

    // ---- helpers ------------------------------------------------------------------------------

    private SeedBundle read(Bundle bundle) {
        return bundle.read(directory);
    }

    private SeedReport apply(SeedBundle bundle) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return new SeedLoader(connection, fixtures).apply(bundle);
        }
    }

    private SeedReport plan(SeedBundle bundle) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return new SeedLoader(connection, fixtures).plan(bundle);
        }
    }

    /** The name of the database this test's data source points at. */
    private String databaseName() {
        return jdbc.queryForObject("SELECT DATABASE()", String.class);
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
        assertThat((java.math.BigDecimal) radius.get("value_number")).isEqualByComparingTo("777.25");
        assertThat((java.math.BigDecimal) radius.get("uncertainty_plus")).isEqualByComparingTo("0.125");
        assertThat((java.math.BigDecimal) radius.get("uncertainty_minus")).isEqualByComparingTo("0.0625");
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
        assertThat(fixtureRow.get("raw_sha256")).isEqualTo(SeedTestFixtures.SHA256);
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

    /** The primary is already in the database, so a later bundle need not repeat it to add an alternate. */
    @Test
    void aLaterBundleMayAddOnlyAnAlternateToAPropertyThatAlreadyHasItsPrimary() throws Exception {
        apply(read(SeedTestBundles.valid()));

        Bundle alternateOnly = SeedTestBundles.valid();
        alternateOnly.list("measurements").clear();
        alternateOnly.addMeasurement(SeedTestBundles.paperMeasurement("synthetic_count", SeedTestBundles.ID_B, "7",
                "count", false));
        SeedReport report = apply(alternateOnly.read(directory));

        assertThat(report.inserted("topic_measurement")).isEqualTo(1);
        assertThat(count("topic_measurement")).isEqualTo(5);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM topic_measurement m JOIN property_definition p "
                + "ON p.id = m.property_id WHERE p.property_key = 'synthetic_count' AND m.is_primary", Integer.class))
                .as("the existing primary is untouched").isEqualTo(1);
    }

    @Test
    void aPropertyThatMustHaveNoPrimaryAbortsWhenTheDatabaseAlreadyHasOne() throws Exception {
        apply(read(SeedTestBundles.valid()));
        Map<String, Object> afterFirst = snapshot();

        Bundle noPrimary = SeedTestBundles.valid();
        noPrimary.property("synthetic_count").put("noPrimary", true);
        noPrimary.list("measurements").clear();
        noPrimary.addMeasurement(SeedTestBundles.paperMeasurement("synthetic_count", SeedTestBundles.ID_B, "7",
                "count", false));
        SeedBundle bundle = noPrimary.read(directory);

        assertThatThrownBy(() -> apply(bundle))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("Primary selection check failed")
                .hasMessageContaining("nothing was committed");
        assertThat(snapshot()).isEqualTo(afterFirst);
    }

    @Test
    void aPropertyThatMustHaveNoMeasurementsAbortsWhenTheDatabaseAlreadyPublishesOne() throws Exception {
        apply(read(SeedTestBundles.valid()));
        Map<String, Object> afterFirst = snapshot();

        Bundle none = SeedTestBundles.valid();
        none.property("synthetic_count").put("noMeasurements", true);
        none.list("measurements").clear();
        SeedBundle bundle = none.read(directory);

        assertThatThrownBy(() -> apply(bundle))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("synthetic-world / synthetic_count: the property has no measurements by owner decision")
                .hasMessageContaining("nothing was committed");
        assertThat(snapshot()).isEqualTo(afterFirst);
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
            assertThatThrownBy(() -> new SeedLoader(failing, fixtures).apply(bundle))
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("injected failure")
                    .hasMessageContaining("rolled back");
        }

        assertNothingWasWritten(before);
    }

    /**
     * InnoDB does not give back AUTO_INCREMENT values after a rollback, so ids may have gaps. That is expected:
     * nothing refers to a database id across runs, and the next run loads normally.
     */
    @Test
    void aRolledBackRunMayLeaveGapsInTheIdsButTheNextRunLoadsTheSameContent() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        try (Connection real = dataSource.getConnection()) {
            Connection failing = failingOnInsert(real, 9);
            assertThatThrownBy(() -> new SeedLoader(failing, fixtures).apply(bundle))
                    .isInstanceOf(SeedBundleException.class);
        }

        SeedReport report = apply(bundle);

        assertThat(report.inserted()).isEqualTo(15);
        assertThat(jdbc.queryForObject("SELECT id FROM category", Long.class))
                .as("the rolled-back run used id 1").isGreaterThan(1L);
        assertThat(apply(bundle).inserted()).isZero();
    }

    @Test
    void aDatabaseConstraintViolationOnALaterInsertRollsBackTheEarlierInsertsOfThatRun() throws Exception {
        apply(read(SeedTestBundles.valid()));
        Map<String, Object> afterFirst = snapshot();

        // A second bundle adds an alias (inserted early) and a DIFFERENT primary for a property that
        // already has one. Its hash is new, so the loader tries to insert it and the database's
        // one-primary-per-property key refuses: a constraint error the bundle checks cannot see.
        Bundle second = SeedTestBundles.valid();
        @SuppressWarnings("unchecked")
        List<String> aliases = (List<String>) second.topic().get("aliases");
        aliases.add("An extra alias");
        second.measurement(0).put("valueNumber", "999.5");
        second.rehash(second.measurement(0));
        SeedBundle bundle = second.read(directory);

        assertThatThrownBy(() -> apply(bundle))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("rolled back")
                .hasMessageContaining("uk_tm_primary_guard");

        assertThat(snapshot()).isEqualTo(afterFirst);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM topic_alias WHERE alias = 'An extra alias'",
                Integer.class)).as("the alias inserted before the failure was rolled back").isZero();
    }

    @Test
    void aConnectionThatDiesBeforeCommitLeavesNothingBehind() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        Map<String, Object> before = snapshot();

        try (Connection real = dataSource.getConnection()) {
            Connection dying = dyingAtCommit(real);
            // From the client's side a failed commit cannot be told apart from a committed one whose
            // reply was lost, so the loader reports the outcome as unknown, never "nothing was committed".
            assertThatThrownBy(() -> new SeedLoader(dying, fixtures).apply(bundle))
                    .isInstanceOf(SeedCommitOutcomeUnknownException.class)
                    .hasMessageContaining("whether it was applied is unknown")
                    .hasMessageNotContaining("nothing was committed");
        }

        assertNothingWasWritten(before);
    }

    @Test
    void aCommitWhoseReplyIsLostIsReportedAsUnknownBecauseTheDataMayWellBeThere() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());

        try (Connection real = dataSource.getConnection()) {
            Connection replyLost = (Connection) Proxy.newProxyInstance(SeedLoaderTest.class.getClassLoader(),
                    new Class<?>[] {Connection.class}, (proxy, method, args) -> {
                        Object result = invoke(real, method, args);
                        if (method.getName().equals("commit")) {
                            throw new SQLException("injected: the reply to COMMIT was lost");
                        }
                        return result;
                    });
            assertThatThrownBy(() -> new SeedLoader(replyLost, fixtures).apply(bundle))
                    .isInstanceOf(SeedCommitOutcomeUnknownException.class)
                    .hasMessageNotContaining("nothing was committed");
        }

        // The server did commit: this is why the loader must not claim otherwise.
        assertThat(count("topic_measurement")).isEqualTo(4);
    }

    @Test
    void whenTheRollbackAlsoFailsAutoCommitIsNotReEnabledSoThePartialRunIsNeverCommitted() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        Map<String, Object> before = snapshot();
        List<Boolean> autoCommitCalls = new java.util.ArrayList<>();

        Connection real = dataSource.getConnection();
        try {
            Connection failing = failingOnInsert(real, 5);
            Connection broken = (Connection) Proxy.newProxyInstance(SeedLoaderTest.class.getClassLoader(),
                    new Class<?>[] {Connection.class}, (proxy, method, args) -> {
                        if (method.getName().equals("rollback")) {
                            throw new SQLException("injected rollback failure");
                        }
                        if (method.getName().equals("setAutoCommit")) {
                            autoCommitCalls.add((Boolean) args[0]);
                        }
                        return invoke(failing, method, args);
                    });
            assertThatThrownBy(() -> new SeedLoader(broken, fixtures).apply(bundle))
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("injected failure on insert 5")
                    .hasMessageContaining("the rollback failed too (injected rollback failure)")
                    .hasMessageContaining("nothing was committed");
            // In MySQL, SET autocommit=1 commits the open transaction: it must not be sent.
            assertThat(autoCommitCalls).containsExactly(false);
            assertThat(real.getAutoCommit()).isFalse();
        } finally {
            real.close();
        }

        // Closing the session with the transaction still open discards it.
        assertNothingWasWritten(before);
    }

    @Test
    void aDryRunRunsOnAReadOnlyConnectionSoAnyWriteIsRefused() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        Map<String, Object> before = snapshot();
        AtomicReference<Throwable> attemptedWrite = new AtomicReference<>();
        AtomicReference<Object> serverReadOnly = new AtomicReference<>();

        try (Connection real = dataSource.getConnection()) {
            // While the dry run is reading, try to write through the same session.
            Connection probing = (Connection) Proxy.newProxyInstance(SeedLoaderTest.class.getClassLoader(),
                    new Class<?>[] {Connection.class}, (proxy, method, args) -> {
                        if (method.getName().equals("prepareStatement") && attemptedWrite.get() == null) {
                            try (var statement = real.createStatement()) {
                                statement.executeUpdate("INSERT INTO category (slug, name, display_order) "
                                        + "VALUES ('dry-run-probe', 'Dry run probe', 99)");
                                attemptedWrite.set(new AssertionError("the write was accepted"));
                            } catch (SQLException refused) {
                                attemptedWrite.set(refused);
                            }
                            try (var statement = real.createStatement();
                                    var rs = statement.executeQuery("SELECT @@SESSION.transaction_read_only")) {
                                rs.next();
                                serverReadOnly.set(rs.getObject(1));
                            }
                        }
                        return invoke(real, method, args);
                    });
            new SeedLoader(probing, fixtures).plan(bundle);
            assertThat(real.isReadOnly()).as("the dry run restores the session afterwards").isFalse();
        }

        // The driver refuses the write before sending it, and the server session is read-only as
        // well, so a write that slipped past the driver would be refused by MySQL too.
        assertThat(attemptedWrite.get()).isInstanceOf(SQLException.class)
                .hasMessageContaining("Connection is read-only");
        assertThat(serverReadOnly.get()).hasToString("1");
        assertNothingWasWritten(before);
    }

    // ---- source identities, optional collections, text values ----------------------------------

    @Test
    void arxivAndUrlIdentifiedSourcesLoadOnceAndARepeatedApplyAddsNoDuplicate() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.withArxivAndUrlSources());

        apply(bundle);
        Map<String, Object> afterFirst = snapshot();
        SeedReport second = apply(bundle);

        assertThat(second.format()).contains("inserted 0");
        assertThat(snapshot()).isEqualTo(afterFirst);
        assertThat(count("source")).isEqualTo(2);
        // The relationship loader finds a source by its canonical identity value: it must match.
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM source WHERE arxiv_id = ? AND doi IS NULL",
                Integer.class, SeedTestBundles.ARXIV_C)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM source WHERE url = ? AND doi IS NULL AND arxiv_id IS NULL",
                Integer.class, SeedTestBundles.URL_D)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(DISTINCT source_id) FROM topic_measurement", Integer.class))
                .isEqualTo(2);
    }

    @Test
    void aSecondSpellingOfAnArxivOrUrlIdentityIsRefusedRatherThanStoredAsADuplicateSource() throws Exception {
        apply(read(SeedTestBundles.withArxivAndUrlSources()));
        Map<String, Object> before = snapshot();

        for (String[] variant : new String[][] {
                {"arxivId", "arXiv:" + SeedTestBundles.ARXIV_C},
                {"arxivId", SeedTestBundles.ARXIV_C + "v2"},
                {"url", "https://EXAMPLE.org/synthetic-source-d"},
                {"url", SeedTestBundles.URL_D + "/"},
                {"url", "https://example.org:443/synthetic-source-d"}}) {
            Bundle respelled = SeedTestBundles.withArxivAndUrlSources();
            respelled.source(variant[0].equals("arxivId") ? 0 : 1).put(variant[0], variant[1]);
            assertThatThrownBy(() -> apply(read(respelled)))
                    .as(variant[1])
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("is not in canonical form");
        }

        assertThat(snapshot()).isEqualTo(before);
        assertThat(count("source")).isEqualTo(2);
    }

    @Test
    @SuppressWarnings("unchecked")
    void aTopicWithNoAliasesAndNoEventsLoadsAndReloadsWithoutChange() throws Exception {
        Bundle bare = SeedTestBundles.valid();
        ((List<String>) bare.topic().get("aliases")).clear();
        ((List<Map<String, Object>>) bare.topic().get("events")).clear();
        SeedBundle bundle = read(bare);

        apply(bundle);
        Map<String, Object> afterFirst = snapshot();
        apply(bundle);

        assertThat(count("topic")).isEqualTo(1);
        assertThat(count("topic_alias")).isZero();
        assertThat(count("discovery_event")).isZero();
        assertThat(count("topic_source")).isEqualTo(2);
        assertThat(snapshot()).isEqualTo(afterFirst);
    }

    @Test
    void aTextValuedMeasurementIsStoredAsTextWithNoNumberAndReloadsWithoutChange() throws Exception {
        Bundle withText = SeedTestBundles.valid();
        withText.list("properties").add(SeedTestBundles.map("key", "synthetic_class", "label", "Synthetic class",
                "canonicalUnit", null, "valueType", "TEXT", "displayOrder", 3, "description", null,
                "valueZeroPolicy", "ALLOWED", "uncertaintyZeroPolicy", "ALLOWED",
                "min", null, "minInclusive", false, "max", null, "maxInclusive", false, "noPrimary", false,
                "noMeasurements", false));
        Map<String, Object> text = SeedTestBundles.paperMeasurement("synthetic_class", SeedTestBundles.ID_A, null,
                null, true);
        text.put("valueText", "synthetic class Z");
        withText.rehash(text);
        withText.addMeasurement(text);
        SeedBundle bundle = read(withText);

        apply(bundle);
        Map<String, Object> afterFirst = snapshot();
        SeedReport second = apply(bundle);

        Map<String, Object> row = jdbc.queryForMap("SELECT m.value_text, m.value_number, m.unit, m.measurement_hash "
                + "FROM topic_measurement m JOIN property_definition p ON p.id = m.property_id "
                + "WHERE p.property_key = 'synthetic_class'");
        assertThat(row.get("value_text")).isEqualTo("synthetic class Z");
        assertThat(row.get("value_number")).isNull();
        assertThat(row.get("unit")).isNull();
        assertThat(row.get("measurement_hash")).isEqualTo(text.get("expectedHash"));
        assertThat(jdbc.queryForObject("SELECT value_type FROM property_definition WHERE property_key = 'synthetic_class'",
                String.class)).isEqualTo("TEXT");
        assertThat(count("topic_measurement")).isEqualTo(5);
        assertThat(second.format()).contains("inserted 0");
        assertThat(snapshot()).isEqualTo(afterFirst);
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

    private static boolean getLock(Connection connection, String name) throws SQLException {
        try (var statement = connection.prepareStatement("SELECT GET_LOCK(?, 0)")) {
            statement.setString(1, name);
            try (var rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1) == 1;
            }
        }
    }

    private static void releaseLock(Connection connection, String name) throws SQLException {
        try (var statement = connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            statement.setString(1, name);
            statement.executeQuery().close();
        }
    }

    @Test
    void aSecondRunWhileTheLockIsHeldIsRefusedAndChangesNothing() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());
        Map<String, Object> before = snapshot();
        String lock = SeedLoader.lockName(databaseName());

        try (Connection other = dataSource.getConnection()) {
            assertThat(getLock(other, lock)).isTrue();
            assertThatThrownBy(() -> apply(bundle))
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("holds the lock '" + lock + "'");
            releaseLock(other, lock);
        }

        assertNothingWasWritten(before);
        assertThat(apply(bundle).inserted()).isEqualTo(15); // and the lock is free again
    }

    @Test
    void theLockIsReleasedAfterAFailedRunEvenWhileTheFailedConnectionStaysOpen() throws Exception {
        SeedBundle bundle = read(SeedTestBundles.valid());

        try (Connection real = dataSource.getConnection()) {
            Connection failing = failingOnInsert(real, 5);
            assertThatThrownBy(() -> new SeedLoader(failing, fixtures).apply(bundle))
                    .isInstanceOf(SeedBundleException.class);

            // the failed run's own session is still open, so only an explicit release frees the lock
            assertThat(apply(bundle).inserted()).isEqualTo(15);
        }
    }

    @Test
    void theLockNameIdentifiesTheDatabaseAndFitsMySqlsSixtyFourCharacterLimit() throws Exception {
        String longA = "d".repeat(63) + "a";
        String longB = "d".repeat(63) + "b";

        assertThat(SeedLoader.lockName("exoverse")).startsWith("exoverse_seed:").hasSizeLessThanOrEqualTo(64);
        assertThat(SeedLoader.lockName(longA)).hasSizeLessThanOrEqualTo(64);
        assertThat(SeedLoader.lockName(longA)).as("databases that share a long prefix still get distinct locks")
                .isNotEqualTo(SeedLoader.lockName(longB));
        assertThat(SeedLoader.lockName("exoverse")).isEqualTo(SeedLoader.lockName("exoverse"));
        assertThat(SeedLoader.lockName("exoverse")).isNotEqualTo(SeedLoader.lockName("exoverse_staging"));
        assertThat(SeedLoader.lockName("odd name;drop")).matches("[A-Za-z0-9_:]+");

        try (Connection connection = dataSource.getConnection()) {
            String name = SeedLoader.lockName(longA);
            assertThat(getLock(connection, name)).as("MySQL accepts the longest lock name we generate").isTrue();
            releaseLock(connection, name);
        }
    }

    @Test
    void twoDatabasesOnTheSameServerDoNotBlockEachOther() throws Exception {
        DataSource otherDatabase = MySqlTestDatabase.freshMigratedDataSource();
        String lockOfThisDatabase = SeedLoader.lockName(databaseName());
        SeedBundle bundle = read(SeedTestBundles.valid());

        try (Connection holder = dataSource.getConnection();
                Connection other = otherDatabase.getConnection()) {
            assertThat(getLock(holder, lockOfThisDatabase)).isTrue();

            // a run against the SAME database is refused ...
            assertThatThrownBy(() -> apply(bundle)).hasMessageContaining("holds the lock");
            // ... while a run against the other database on the same server is not blocked
            SeedReport report = new SeedLoader(other, fixtures).apply(bundle);

            assertThat(report.inserted()).isEqualTo(15);
            assertThat(new JdbcTemplate(otherDatabase).queryForObject("SELECT COUNT(*) FROM topic", Integer.class))
                    .isEqualTo(1);
            releaseLock(holder, lockOfThisDatabase);
        }
    }

    @Test
    void aConnectionWithNoDatabaseSelectedIsRefusedBecauseThereIsNothingToLock() throws Exception {
        String url = ((org.springframework.jdbc.datasource.DriverManagerDataSource) dataSource).getUrl();
        String serverOnly = url.replaceFirst("/[^/?]+(\\?|$)", "/$1");
        var noDatabase = new org.springframework.jdbc.datasource.DriverManagerDataSource(serverOnly, "root",
                ((org.springframework.jdbc.datasource.DriverManagerDataSource) dataSource).getPassword());
        SeedBundle bundle = read(SeedTestBundles.valid());

        try (Connection connection = noDatabase.getConnection()) {
            assertThatThrownBy(() -> new SeedLoader(connection, fixtures).apply(bundle))
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("no database selected");
        }
    }

    // ---- the fixture cross-check runs before the database is touched ---------------------------

    /** A connection that fails the test if anything at all is done with it. */
    private static Connection untouchableConnection() {
        return (Connection) Proxy.newProxyInstance(SeedLoaderTest.class.getClassLoader(),
                new Class<?>[] {Connection.class}, (proxy, method, args) -> {
                    throw new AssertionError("the database was touched by " + method.getName());
                });
    }

    @Test
    void aFixtureMismatchIsRejectedBeforeTheDatabaseIsTouchedAtAll() {
        Bundle bundle = SeedTestBundles.valid();
        bundle.measurement(1).put("valueNumber", "888.6"); // the fixture says 888.5
        bundle.rehash(bundle.measurement(1));
        SeedBundle read = bundle.read(directory);

        assertThatThrownBy(() -> new SeedLoader(untouchableConnection(), fixtures).apply(read))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("disagrees with the committed fixture");
        assertThatThrownBy(() -> new SeedLoader(untouchableConnection(), fixtures).plan(read))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("disagrees with the committed fixture");
    }

    @Test
    void aBundleWithFixtureRowsIsRejectedWhenNoFixtureDirectoryIsGiven() {
        SeedBundle read = read(SeedTestBundles.valid());

        assertThatThrownBy(() -> new SeedLoader(untouchableConnection()).apply(read))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("no fixture directory was given");
    }

    @Test
    void aTamperedFixtureIsRejectedBeforeTheDatabaseIsTouched() {
        SeedTestFixtures.write(fixtures, SeedTestFixtures.FIXTURE_JSON.replace("888.5000", "999.5000"),
                SeedTestFixtures.metadataJson(SeedTestFixtures.SHA256, 2));
        SeedBundle read = read(SeedTestBundles.valid());

        assertThatThrownBy(() -> new SeedLoader(untouchableConnection(), fixtures).apply(read))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("has been modified");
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
