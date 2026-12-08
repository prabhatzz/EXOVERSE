package com.exoverse.seed;

import static com.exoverse.seed.RelationshipTestBundles.DOI;
import static com.exoverse.seed.RelationshipTestBundles.TOPIC_A;
import static com.exoverse.seed.RelationshipTestBundles.TOPIC_B;
import static com.exoverse.seed.RelationshipTestBundles.TOPIC_C;
import static com.exoverse.seed.RelationshipTestBundles.edge;
import static com.exoverse.seed.RelationshipTestBundles.edges;
import static com.exoverse.seed.RelationshipTestBundles.type;
import static com.exoverse.seed.RelationshipTestBundles.types;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The relationship loader against a real MySQL 8.4 database migrated by Flyway. The topics and the
 * source it points at are inserted by the test (synthetic data), as the real run expects them to
 * be loaded first.
 */
class RelationshipSeedLoaderTest {

    @TempDir
    Path directory;

    private DataSource dataSource;
    private JdbcTemplate jdbc;
    private SchemaFixture db;
    private long categoryId;
    private long sourceId;

    @BeforeEach
    void freshMigratedDatabase() {
        dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        db = SchemaFixture.on(jdbc);
        categoryId = db.insert("category", "slug", "syn-category", "name", "Synthetic category");
        sourceId = db.insert("source", "reference_label", "Synthetic rel", "title", "Synthetic relationship source",
                "source_type", "JOURNAL_ARTICLE", "doi", DOI, "verification_status", "VERIFIED");
        topic(TOPIC_A, "PUBLISHED");
        topic(TOPIC_B, "PUBLISHED");
        topic(TOPIC_C, "PUBLISHED");
    }

    // ---- helpers ------------------------------------------------------------------------------

    private long topic(String slug, String status) {
        return db.topic(slug, categoryId, status);
    }

    private RelationshipBundle read(Map<String, Object> bundle) {
        return RelationshipTestBundles.read(bundle, directory);
    }

    private SeedReport apply(Map<String, Object> bundle) throws SQLException {
        RelationshipBundle read = read(bundle);
        try (Connection connection = dataSource.getConnection()) {
            return new RelationshipSeedLoader(connection).apply(read);
        }
    }

    private SeedReport plan(Map<String, Object> bundle) throws SQLException {
        RelationshipBundle read = read(bundle);
        try (Connection connection = dataSource.getConnection()) {
            return new RelationshipSeedLoader(connection).plan(read);
        }
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    private Map<String, Object> snapshot() {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        for (String table : new String[] {"relationship_type", "topic_relationship", "topic", "source", "category"}) {
            snapshot.put(table + " rows", count(table));
            snapshot.put(table + " checksum", jdbc.queryForMap("CHECKSUM TABLE " + table).get("Checksum"));
        }
        return snapshot;
    }

    private void assertRejected(Map<String, Object> bundle, String... messages) {
        Map<String, Object> before = snapshot();
        assertThatThrownBy(() -> apply(bundle)).isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("nothing was committed")
                .satisfies(e -> {
                    for (String message : messages) {
                        assertThat(e.getMessage()).contains(message);
                    }
                });
        assertThat(snapshot()).as("a rejected run changes nothing").isEqualTo(before);
    }

    // ---- dry run and apply --------------------------------------------------------------------

    @Test
    void aDryRunReportsWhatItWouldDoAndWritesNothing() throws SQLException {
        Map<String, Object> before = snapshot();

        SeedReport report = plan(RelationshipTestBundles.valid());

        assertThat(report.applied()).isFalse();
        assertThat(report.inserted("relationship_type")).isEqualTo(1);
        assertThat(report.inserted("topic_relationship")).isEqualTo(1);
        assertThat(report.format()).contains("DRY RUN (nothing was written)");
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void aDryRunStillRejectsAnInvalidReference() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).get(0).put("targetTopic", "syn-rel-missing");
        Map<String, Object> before = snapshot();

        assertThatThrownBy(() -> plan(bundle)).isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("does not exist");
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void applyInsertsTheTypeAndTheEdgeWithAllReviewedColumns() throws SQLException {
        SeedReport report = apply(RelationshipTestBundles.valid());

        assertThat(report.applied()).isTrue();
        assertThat(count("relationship_type")).isEqualTo(1);
        assertThat(count("topic_relationship")).isEqualTo(1);
        Map<String, Object> type = jdbc.queryForMap("SELECT code, label, inverse_label FROM relationship_type");
        assertThat(type).containsEntry("code", "SYN_ORBITS").containsEntry("label", "synthetic orbits")
                .containsEntry("inverse_label", "synthetic is orbited by");
        Map<String, Object> edge = jdbc.queryForMap("""
                SELECT a.slug AS source_slug, b.slug AS target_slug, tr.explanation, tr.display_priority, tr.source_id
                FROM topic_relationship tr
                JOIN topic a ON a.id = tr.source_topic_id
                JOIN topic b ON b.id = tr.target_topic_id
                """);
        assertThat(edge).containsEntry("source_slug", TOPIC_A).containsEntry("target_slug", TOPIC_B)
                .containsEntry("explanation", "Synthetic explanation.").containsEntry("display_priority", 1)
                .containsEntry("source_id", sourceId);
    }

    @Test
    void aCanonicalUrlOnlyIdentityMatchesTheCanonicalUrlStoredInMySql() throws SQLException {
        long urlSourceId = urlSource("https://example.org/synthetic-paper");
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).get(0).put("sourceIdentity", "url:https://example.org/synthetic-paper");

        apply(bundle);

        assertThat(jdbc.queryForObject("SELECT source_id FROM topic_relationship", Long.class))
                .isEqualTo(urlSourceId);
    }

    @Test
    void aNonCanonicalBundleUrlIsRejectedBeforeItCanBeApplied() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).get(0).put("sourceIdentity", "url:https://EXAMPLE.org/synthetic-paper/");
        Map<String, Object> before = snapshot();

        assertThatThrownBy(() -> apply(bundle))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("must be written in canonical form 'url:https://example.org/synthetic-paper'");
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void aCanonicalBundleUrlThatDiffersFromTheStoredUrlFailsWithoutPartialWrites() {
        urlSource("https://example.org/synthetic-paper/");
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).get(0).put("sourceIdentity", "url:https://example.org/synthetic-paper");
        Map<String, Object> before = snapshot();

        assertRejected(bundle, "source url:https://example.org/synthetic-paper does not exist");
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void applyingTwiceIsIdempotent() throws SQLException {
        apply(RelationshipTestBundles.valid());
        Map<String, Object> before = snapshot();

        SeedReport second = apply(RelationshipTestBundles.valid());

        assertThat(second.inserted()).isZero();
        assertThat(second.unchanged("relationship_type")).isEqualTo(1);
        assertThat(second.unchanged("topic_relationship")).isEqualTo(1);
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void aLaterBundleCanAddEdgesAndReuseExistingTypes() throws SQLException {
        apply(RelationshipTestBundles.valid());
        Map<String, Object> second = RelationshipTestBundles.valid();
        types(second).clear(); // the type already exists in the database
        edges(second).add(edge(TOPIC_A, TOPIC_C, "SYN_ORBITS", "A second synthetic explanation.", 2));

        SeedReport report = apply(second);

        assertThat(report.inserted("topic_relationship")).isEqualTo(1);
        assertThat(report.unchanged("topic_relationship")).isEqualTo(1);
        assertThat(count("relationship_type")).isEqualTo(1);
        assertThat(count("topic_relationship")).isEqualTo(2);
    }

    @Test
    void differentTypesBetweenTheSameTopicsAreBothStored() throws SQLException {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        types(bundle).add(type("SYN_OTHER", "synthetic other", "synthetic other inverse"));
        edges(bundle).add(edge(TOPIC_A, TOPIC_B, "SYN_OTHER", "Another synthetic explanation.", 2));

        apply(bundle);

        assertThat(count("topic_relationship")).isEqualTo(2);
    }

    // ---- references that must hold ------------------------------------------------------------

    @Test
    void anUnpublishedEndpointIsRejectedAndNothingIsWritten() {
        topic("syn-rel-draft", "DRAFT");
        Map<String, Object> asTarget = RelationshipTestBundles.valid();
        edges(asTarget).get(0).put("targetTopic", "syn-rel-draft");
        assertRejected(asTarget, "targetTopic 'syn-rel-draft' is DRAFT, not PUBLISHED");

        Map<String, Object> asSource = RelationshipTestBundles.valid();
        edges(asSource).get(0).put("sourceTopic", "syn-rel-draft");
        assertRejected(asSource, "sourceTopic 'syn-rel-draft' is DRAFT, not PUBLISHED");

        topic("syn-rel-retired", "RETIRED");
        Map<String, Object> retired = RelationshipTestBundles.valid();
        edges(retired).get(0).put("targetTopic", "syn-rel-retired");
        assertRejected(retired, "RETIRED, not PUBLISHED");
    }

    @Test
    void anUnknownTopicIsRejected() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).get(0).put("sourceTopic", "syn-rel-unknown");

        assertRejected(bundle, "sourceTopic 'syn-rel-unknown' does not exist");
    }

    @Test
    void aSourceThatIsNotVerifiedOrDoesNotExistIsRejected() {
        jdbc.update("UPDATE source SET verification_status = 'UNVERIFIED'");
        assertRejected(RelationshipTestBundles.valid(), "is UNVERIFIED, not VERIFIED");

        jdbc.update("UPDATE source SET verification_status = 'DISPUTED'");
        assertRejected(RelationshipTestBundles.valid(), "is DISPUTED, not VERIFIED");

        Map<String, Object> unknown = RelationshipTestBundles.valid();
        edges(unknown).get(0).put("sourceIdentity", "doi:10.9999/synthetic.unknown");
        assertRejected(unknown, "source doi:10.9999/synthetic.unknown does not exist");
    }

    @Test
    void aTypeThatIsNeitherDefinedNorPresentIsRejected() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        types(bundle).clear();

        assertRejected(bundle, "neither defined in the bundle nor present in the database");
    }

    @Test
    void everyProblemIsReportedTogether() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).add(edge(TOPIC_A, "syn-rel-missing-1", "SYN_ORBITS", "Synthetic.", 2));
        edges(bundle).add(edge(TOPIC_A, "syn-rel-missing-2", "SYN_ORBITS", "Synthetic.", 3));

        assertRejected(bundle, "syn-rel-missing-1", "syn-rel-missing-2");
    }

    @Test
    void anInvalidBundleIsRejectedBeforeTheDatabaseIsTouched() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).add(edge(TOPIC_B, TOPIC_A, "SYN_ORBITS", "Synthetic reverse.", 2));
        RelationshipBundle read = read(bundle);

        assertThatThrownBy(() -> new RelationshipSeedLoader(untouchableConnection()).apply(read))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("reverse edge");
        assertThatThrownBy(() -> new RelationshipSeedLoader(untouchableConnection()).plan(read))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("reverse edge");
    }

    // ---- conflicts, rollback, lock ------------------------------------------------------------

    @Test
    void anExistingEdgeWithDifferentContentAbortsTheRunAndRollsEverythingBack() throws SQLException {
        apply(RelationshipTestBundles.valid());
        Map<String, Object> changed = RelationshipTestBundles.valid();
        edges(changed).get(0).put("explanation", "A different synthetic explanation.");
        types(changed).add(type("SYN_NEW", "synthetic new", "synthetic new inverse")); // would be inserted first
        edges(changed).add(edge(TOPIC_A, TOPIC_C, "SYN_NEW", "Synthetic.", 2));

        assertRejected(changed, "Conflict in topic_relationship", "never overwrites an existing row");
        assertThat(count("relationship_type")).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT explanation FROM topic_relationship", String.class))
                .isEqualTo("Synthetic explanation.");
    }

    @Test
    void anExistingTypeWithADifferentLabelAbortsTheRun() throws SQLException {
        apply(RelationshipTestBundles.valid());
        Map<String, Object> changed = RelationshipTestBundles.valid();
        types(changed).get(0).put("inverseLabel", "a different inverse");

        assertRejected(changed, "Conflict in relationship_type", "inverse_label");
    }

    @Test
    void aFailureInThePostInsertChecksRollsBackTheTypesAndEdges() {
        // A reciprocal same-type edge that already exists in the database (the validator cannot
        // see it). The whole-table rule fails after the inserts, so nothing may stay.
        long type = db.insert("relationship_type", "code", "SYN_ORBITS", "label", "synthetic orbits",
                "inverse_label", "synthetic is orbited by");
        db.insert("topic_relationship", "source_topic_id", idOf(TOPIC_B), "target_topic_id", idOf(TOPIC_A),
                "relationship_type_id", type, "explanation", "Pre-existing synthetic.", "source_id", sourceId,
                "display_priority", 1);
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        types(bundle).clear();

        assertRejected(bundle, "Relationship rules failed after the inserts",
                RelationshipInvariantRules.RECIPROCAL_SAME_TYPE);
        assertThat(count("topic_relationship")).isEqualTo(1);
    }

    @Test
    void aFailureAfterTheTypesWereInsertedLeavesNoTypeBehind() {
        long type = db.insert("relationship_type", "code", "SYN_ORBITS", "label", "synthetic orbits",
                "inverse_label", "synthetic is orbited by");
        db.insert("topic_relationship", "source_topic_id", idOf(TOPIC_B), "target_topic_id", idOf(TOPIC_A),
                "relationship_type_id", type, "explanation", "Pre-existing synthetic.", "source_id", sourceId,
                "display_priority", 1);
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        types(bundle).add(type("SYN_EXTRA", "synthetic extra", "synthetic extra inverse"));
        edges(bundle).add(edge(TOPIC_A, TOPIC_C, "SYN_EXTRA", "Synthetic.", 2));

        assertRejected(bundle, RelationshipInvariantRules.RECIPROCAL_SAME_TYPE);
        assertThat(count("relationship_type")).isEqualTo(1);
    }

    @Test
    void aSecondRunWhileTheLockIsHeldIsRejectedAndNothingIsWritten() throws SQLException {
        String lock = SeedLoader.lockName(jdbc.queryForObject("SELECT DATABASE()", String.class));
        Map<String, Object> before = snapshot();
        try (Connection holder = dataSource.getConnection();
                PreparedStatement take = holder.prepareStatement("SELECT GET_LOCK(?, 0)")) {
            take.setString(1, lock);
            try (ResultSet rs = take.executeQuery()) {
                rs.next();
                assertThat(rs.getInt(1)).isEqualTo(1);
            }

            assertThatThrownBy(() -> apply(RelationshipTestBundles.valid()))
                    .isInstanceOf(SeedBundleException.class).hasMessageContaining("Another seed run holds the lock");
        }
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void theLockIsReleasedAfterARunSoALaterRunSucceeds() throws SQLException {
        apply(RelationshipTestBundles.valid());

        assertThat(apply(RelationshipTestBundles.valid()).inserted()).isZero();
    }

    @Test
    void nothingTheLoaderDoesTouchesTheMainSeedTables() throws SQLException {
        Map<String, Integer> before = new LinkedHashMap<>();
        for (String table : new String[] {"topic_measurement", "topic_alias", "topic_source", "discovery_event",
                "property_definition"}) {
            before.put(table, count(table));
        }

        apply(RelationshipTestBundles.valid());

        before.forEach((table, rows) -> assertThat(count(table)).as(table).isEqualTo(rows));
    }

    // ---- small helpers ------------------------------------------------------------------------

    private long idOf(String slug) {
        return jdbc.queryForObject("SELECT id FROM topic WHERE slug = ?", Long.class, slug);
    }

    private long urlSource(String url) {
        return db.insert("source", "reference_label", "Synthetic URL source", "title", "Synthetic URL paper",
                "source_type", "JOURNAL_ARTICLE", "url", url, "verification_status", "VERIFIED");
    }

    /** A connection that fails the test if the loader touches it. */
    private static Connection untouchableConnection() {
        return (Connection) java.lang.reflect.Proxy.newProxyInstance(
                RelationshipSeedLoaderTest.class.getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    throw new AssertionError("the database must not be touched: " + method.getName());
                });
    }
}
