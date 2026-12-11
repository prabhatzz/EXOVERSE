package com.exoverse.seed;

import static com.exoverse.seed.ExperienceTestBundles.EXPERIENCE_A;
import static com.exoverse.seed.ExperienceTestBundles.EXPERIENCE_B;
import static com.exoverse.seed.ExperienceTestBundles.TOPIC_A;
import static com.exoverse.seed.ExperienceTestBundles.TOPIC_B;
import static com.exoverse.seed.ExperienceTestBundles.TOPIC_C;
import static com.exoverse.seed.ExperienceTestBundles.experience;
import static com.exoverse.seed.ExperienceTestBundles.experiences;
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
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The experience loader against a real MySQL 8.4 database migrated by Flyway. The topics it points
 * at are inserted by the test (synthetic data), as the real run expects them to be loaded first.
 */
class ExperienceSeedLoaderTest {

    @TempDir
    Path directory;

    private DataSource dataSource;
    private JdbcTemplate jdbc;
    private SchemaFixture db;
    private long categoryId;

    @BeforeEach
    void freshMigratedDatabase() {
        dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        db = SchemaFixture.on(jdbc);
        categoryId = db.insert("category", "slug", "syn-category", "name", "Synthetic category");
        db.topic(TOPIC_A, categoryId, "PUBLISHED");
        db.topic(TOPIC_B, categoryId, "PUBLISHED");
        db.topic(TOPIC_C, categoryId, "PUBLISHED");
    }

    // ---- helpers ------------------------------------------------------------------------------

    private SeedReport apply(Map<String, Object> bundle) throws SQLException {
        ExperienceBundle read = ExperienceTestBundles.read(bundle, directory);
        try (Connection connection = dataSource.getConnection()) {
            return new ExperienceSeedLoader(connection).apply(read);
        }
    }

    private SeedReport plan(Map<String, Object> bundle) throws SQLException {
        ExperienceBundle read = ExperienceTestBundles.read(bundle, directory);
        try (Connection connection = dataSource.getConnection()) {
            return new ExperienceSeedLoader(connection).plan(read);
        }
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    private long idOf(String table, String slug) {
        return jdbc.queryForObject("SELECT id FROM " + table + " WHERE slug = ?", Long.class, slug);
    }

    private Map<String, Object> snapshot() {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        for (String table : new String[] {"experience", "experience_topic", "experience_media", "topic", "category"}) {
            snapshot.put(table + " rows", count(table));
            snapshot.put(table + " checksum", jdbc.queryForMap("CHECKSUM TABLE " + table).get("Checksum"));
        }
        return snapshot;
    }

    private void assertRejected(Map<String, Object> bundle, String... messages) {
        Map<String, Object> before = snapshot();
        assertThatThrownBy(() -> apply(bundle)).isInstanceOf(SeedBundleException.class)
                .satisfies(e -> {
                    for (String message : messages) {
                        assertThat(e.getMessage()).contains(message);
                    }
                });
        assertThat(snapshot()).as("a rejected run changes nothing").isEqualTo(before);
    }

    /** An experience that is already in the database, linked to a topic, in the given state. */
    private long existingExperience(String slug, String status, String... topics) {
        long id = db.insert("experience", "slug", slug, "title", "Pre-existing " + slug,
                "experience_type", "PLANET_VIEWER", "evidence_label", "THEORETICAL",
                "description", "Pre-existing description.", "publication_status", status);
        for (String topic : topics) {
            db.insert("experience_topic", "experience_id", id, "topic_id", idOf("topic", topic));
        }
        return id;
    }

    // ---- dry run and apply --------------------------------------------------------------------

    @Test
    void aValidDryRunReportsWhatItWouldDoAndWritesNothing() throws SQLException {
        Map<String, Object> before = snapshot();

        SeedReport report = plan(ExperienceTestBundles.valid());

        assertThat(report.applied()).isFalse();
        assertThat(report.inserted("experience")).isEqualTo(1);
        assertThat(report.inserted("experience_topic")).isEqualTo(1);
        assertThat(report.format()).contains("DRY RUN (nothing was written)");
        assertThat(snapshot()).isEqualTo(before);
        assertThat(count("experience")).isZero();
    }

    @Test
    void aDryRunStillRejectsAnInvalidReferenceAndWritesNothing() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("topics", List.of("syn-exp-missing"));
        Map<String, Object> before = snapshot();

        assertThatThrownBy(() -> plan(bundle)).isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("does not exist");
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void aDryRunAfterApplyReportsEverythingUnchanged() throws SQLException {
        apply(ExperienceTestBundles.valid());

        SeedReport report = plan(ExperienceTestBundles.valid());

        assertThat(report.inserted()).isZero();
        assertThat(report.unchanged("experience")).isEqualTo(1);
        assertThat(report.unchanged("experience_topic")).isEqualTo(1);
    }

    @Test
    void applyInsertsThePublishedExperienceAndItsLinkWithTheReviewedColumns() throws SQLException {
        SeedReport report = apply(ExperienceTestBundles.valid());

        assertThat(report.applied()).isTrue();
        assertThat(report.inserted("experience")).isEqualTo(1);
        assertThat(report.inserted("experience_topic")).isEqualTo(1);
        Map<String, Object> row = jdbc.queryForMap("SELECT slug, title, experience_type, evidence_label, "
                + "description, publication_status, config FROM experience");
        assertThat(row).containsEntry("slug", EXPERIENCE_A)
                .containsEntry("title", "Synthetic title " + EXPERIENCE_A)
                .containsEntry("experience_type", "PLANET_VIEWER")
                .containsEntry("evidence_label", "HYPOTHESIS")
                .containsEntry("description", "Synthetic description of " + EXPERIENCE_A + ".")
                .containsEntry("publication_status", "PUBLISHED")
                .containsEntry("config", null);
        assertThat(jdbc.queryForList("SELECT t.slug FROM experience_topic et JOIN topic t ON t.id = et.topic_id",
                String.class)).containsExactly(TOPIC_A);
    }

    @Test
    void anExperienceMayBeLinkedToSeveralTopics() throws SQLException {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("topics", List.of(TOPIC_A, TOPIC_B));

        SeedReport report = apply(bundle);

        assertThat(report.inserted("experience_topic")).isEqualTo(2);
        assertThat(count("experience_topic")).isEqualTo(2);
    }

    @Test
    void applyingTheSameBundleTwiceIsIdempotent() throws SQLException {
        apply(ExperienceTestBundles.valid());
        Map<String, Object> afterFirst = snapshot();

        SeedReport second = apply(ExperienceTestBundles.valid());

        assertThat(second.inserted()).isZero();
        assertThat(second.unchanged("experience")).isEqualTo(1);
        assertThat(second.unchanged("experience_topic")).isEqualTo(1);
        assertThat(snapshot()).isEqualTo(afterFirst);
    }

    @Test
    void aLaterBundleMayAddAnotherExperienceOnAnotherTopicWithoutTouchingTheFirst() throws SQLException {
        apply(ExperienceTestBundles.valid());
        Map<String, Object> next = ExperienceTestBundles.valid();
        experiences(next).add(experience(EXPERIENCE_B, TOPIC_B));

        SeedReport report = apply(next);

        assertThat(report.inserted("experience")).isEqualTo(1);
        assertThat(report.unchanged("experience")).isEqualTo(1);
        assertThat(count("experience")).isEqualTo(2);
    }

    @Test
    void aNewLinkForAnAlreadyLoadedIdenticalExperienceIsAppended() throws SQLException {
        apply(ExperienceTestBundles.valid());
        Map<String, Object> next = ExperienceTestBundles.valid();
        experiences(next).get(0).put("topics", List.of(TOPIC_A, TOPIC_B));

        SeedReport report = apply(next);

        assertThat(report.inserted("experience_topic")).isEqualTo(1);
        assertThat(report.unchanged("experience_topic")).isEqualTo(1);
        assertThat(count("experience")).isEqualTo(1);
    }

    // ---- topic references ---------------------------------------------------------------------

    @Test
    void anUnknownTopicIsRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("topics", List.of("syn-exp-missing"));

        assertRejected(bundle, "topic 'syn-exp-missing' does not exist", "nothing was committed");
    }

    @Test
    void aDraftOrRetiredTopicIsRejected() {
        db.topic("syn-exp-draft", categoryId, "DRAFT");
        db.topic("syn-exp-retired", categoryId, "RETIRED");
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("topics", List.of(TOPIC_A, "syn-exp-draft"));
        experiences(bundle).add(experience(EXPERIENCE_B, "syn-exp-retired"));

        assertRejected(bundle, "topic 'syn-exp-draft' is DRAFT, not PUBLISHED",
                "topic 'syn-exp-retired' is RETIRED, not PUBLISHED");
    }

    // ---- bundle content rules (the same checks run before any write) --------------------------

    @Test
    void anUnknownExperienceTypeIsRejectedWithoutTouchingTheDatabase() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("experienceType", "GALAXY_VIEWER");

        assertRejected(bundle, "not in the approved vocabulary");
    }

    @Test
    void twoExperiencesOnTheSameTopicInTheBundleAreRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).add(experience(EXPERIENCE_B, TOPIC_A));

        assertRejected(bundle, "more than one published experience");
        assertThat(count("experience")).isZero();
    }

    // ---- the one-published-experience-per-topic rule against existing data --------------------

    @Test
    void aTopicThatAlreadyHasAPublishedExperienceCannotGetASecondOne() {
        existingExperience("syn-exp-existing", "PUBLISHED", TOPIC_A);
        Map<String, Object> bundle = ExperienceTestBundles.valid(); // syn-exp-a on topic A

        assertRejected(bundle, "topic '" + TOPIC_A + "' would be linked to more than one published experience",
                "syn-exp-existing", EXPERIENCE_A);
        assertThat(count("experience")).isEqualTo(1);
    }

    @Test
    void draftAndRetiredExperiencesAlreadyOnTheTopicDoNotCount() throws SQLException {
        existingExperience("syn-exp-old-draft", "DRAFT", TOPIC_A);
        existingExperience("syn-exp-old-retired", "RETIRED", TOPIC_A);

        SeedReport report = apply(ExperienceTestBundles.valid());

        assertThat(report.inserted("experience")).isEqualTo(1);
        assertThat(count("experience")).isEqualTo(3);
    }

    /** Two published experiences on topic C, which the valid bundle (topic A) never mentions. */
    private void existingViolationOnAnUnrelatedTopic() {
        existingExperience("syn-exp-bad-1", "PUBLISHED", TOPIC_C);
        existingExperience("syn-exp-bad-2", "PUBLISHED", TOPIC_C);
    }

    private static final String PREFLIGHT_VIOLATION = "the database already breaks a rule ("
            + ExperienceInvariantRules.MORE_THAN_ONE_PUBLISHED_PER_TOPIC + "): " + TOPIC_C
            + ": syn-exp-bad-1, syn-exp-bad-2";

    @Test
    void aDryRunDetectsAnExistingViolationOnATopicTheBundleNeverMentionsAndWritesNothing() {
        existingViolationOnAnUnrelatedTopic();
        Map<String, Object> before = snapshot();

        assertThatThrownBy(() -> plan(ExperienceTestBundles.valid())).isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("The experience bundle cannot be applied")
                .hasMessageContaining(PREFLIGHT_VIOLATION);
        assertThat(snapshot()).as("a failed dry run writes nothing").isEqualTo(before);
    }

    @Test
    void aDryRunReportsAnExistingViolationTogetherWithTheBundlesOwnProblems() {
        existingViolationOnAnUnrelatedTopic();
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("topics", List.of("syn-exp-missing"));

        assertThatThrownBy(() -> plan(bundle)).isInstanceOf(SeedBundleException.class)
                .hasMessageContaining(PREFLIGHT_VIOLATION)
                .hasMessageContaining("topic 'syn-exp-missing' does not exist");
    }

    @Test
    void applyRejectsAnExistingViolationInThePreflightBeforeInsertingAnything() {
        existingViolationOnAnUnrelatedTopic();
        // Make any insert of the bundle's experience fail in MySQL itself. If the preflight did not
        // run before the inserts, the run would fail with this database error instead.
        jdbc.execute("ALTER TABLE experience ADD CONSTRAINT ck_syn_no_insert CHECK (slug <> '" + EXPERIENCE_A + "')");

        assertRejected(ExperienceTestBundles.valid(), "The experience bundle cannot be applied",
                PREFLIGHT_VIOLATION, "nothing was committed");
        assertThatThrownBy(() -> apply(ExperienceTestBundles.valid()))
                .hasMessageNotContaining("ck_syn_no_insert")
                .hasMessageNotContaining("after the inserts");
        assertThat(count("experience")).isEqualTo(2);
        assertThat(count("experience_topic")).isEqualTo(2);
    }

    @Test
    void aBundleOnAnAlreadyBrokenTopicReportsBothTheExistingAndTheCombinedViolation() {
        existingViolationOnAnUnrelatedTopic();
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("topics", List.of(TOPIC_C));

        assertRejected(bundle, PREFLIGHT_VIOLATION,
                "topic '" + TOPIC_C + "' would be linked to more than one published experience");
    }

    // ---- conflicts with existing rows ---------------------------------------------------------

    @Test
    void anExistingSlugWithDifferentContentAbortsAndNothingIsOverwritten() throws SQLException {
        apply(ExperienceTestBundles.valid());
        Map<String, Object> changed = ExperienceTestBundles.valid();
        experiences(changed).get(0).put("title", "A different synthetic title");
        experiences(changed).add(experience(EXPERIENCE_B, TOPIC_B)); // would be inserted after the conflict

        assertRejected(changed, "Conflict in experience", "column 'title'", "never overwrites an existing row");
        assertThat(jdbc.queryForObject("SELECT title FROM experience WHERE slug = ?", String.class, EXPERIENCE_A))
                .isEqualTo("Synthetic title " + EXPERIENCE_A);
        assertThat(count("experience")).isEqualTo(1);
    }

    @Test
    void everyContentColumnIsComparedForConflicts() throws SQLException {
        apply(ExperienceTestBundles.valid());
        Map<String, String> changes = Map.of(
                "evidenceLabel", "OBSERVED",
                "description", "A different synthetic description.");
        for (Map.Entry<String, String> change : changes.entrySet()) {
            Map<String, Object> changed = ExperienceTestBundles.valid();
            experiences(changed).get(0).put(change.getKey(), change.getValue());
            assertRejected(changed, "Conflict in experience");
        }
    }

    @Test
    void aRetiredExperienceWithTheSameSlugIsNotRevived() {
        existingExperience(EXPERIENCE_A, "RETIRED", TOPIC_A);
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("title", "Pre-existing " + EXPERIENCE_A);
        experiences(bundle).get(0).put("evidenceLabel", "THEORETICAL");
        experiences(bundle).get(0).put("description", "Pre-existing description.");

        assertRejected(bundle, "Conflict in experience", "publication_status");
        assertThat(jdbc.queryForObject("SELECT publication_status FROM experience", String.class))
                .isEqualTo("RETIRED");
    }

    // ---- atomicity ----------------------------------------------------------------------------

    @Test
    void aFailureInTheMiddleOfTheBundleRollsBackEverythingInsertedBefore() throws SQLException {
        apply(ExperienceTestBundles.valid());
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).add(0, experience("syn-exp-new-first", TOPIC_C)); // inserted before the conflict
        experiences(bundle).get(1).put("title", "A different synthetic title"); // conflicts with the stored row
        Map<String, Object> before = snapshot();

        assertThatThrownBy(() -> apply(bundle)).isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("Conflict in experience").hasMessageContaining("nothing was committed");

        assertThat(snapshot()).isEqualTo(before);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM experience WHERE slug = 'syn-exp-new-first'",
                Integer.class)).isZero();
    }

    @Test
    void aDatabaseErrorDuringTheInsertsRollsBackAndStillReleasesTheLock() throws SQLException {
        // A category/topic is not touched, but an over-long title that the validator would catch is
        // bypassed here by building the bundle object directly, so MySQL itself refuses the insert.
        ExperienceBundle direct = new ExperienceBundle(1, "0".repeat(64),
                new SeedBundle.Approval("synthetic-review-1", java.time.LocalDate.of(2026, 1, 1)),
                List.of(new ExperienceBundle.Experience("syn-exp-ok", "ok", "PLANET_VIEWER",
                        com.exoverse.common.domain.EvidenceLabel.HYPOTHESIS, "ok", List.of(TOPIC_A))));
        jdbc.execute("ALTER TABLE experience ADD CONSTRAINT ck_syn_fail CHECK (slug <> 'syn-exp-ok')");
        Map<String, Object> before = snapshot();

        try (Connection connection = dataSource.getConnection()) {
            assertThatThrownBy(() -> new ExperienceSeedLoader(connection).apply(direct))
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("rolled back").hasMessageContaining("nothing was committed");
            assertThat(lockIsFree()).as("the failed run released its lock while its session is still open").isTrue();
        }
        assertThat(snapshot()).isEqualTo(before);
    }

    // ---- lock ---------------------------------------------------------------------------------

    private boolean lockIsFree() throws SQLException {
        try (Connection other = dataSource.getConnection();
                PreparedStatement statement = other.prepareStatement("SELECT IS_FREE_LOCK(?)")) {
            statement.setString(1, SeedLock.lockName(jdbc.queryForObject("SELECT DATABASE()", String.class)));
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1) == 1;
            }
        }
    }

    @Test
    void aSecondRunWhileTheLockIsHeldIsRejectedAndNothingIsWritten() throws SQLException {
        String lock = SeedLock.lockName(jdbc.queryForObject("SELECT DATABASE()", String.class));
        Map<String, Object> before = snapshot();
        try (Connection holder = dataSource.getConnection();
                PreparedStatement take = holder.prepareStatement("SELECT GET_LOCK(?, 0)")) {
            take.setString(1, lock);
            try (ResultSet rs = take.executeQuery()) {
                rs.next();
                assertThat(rs.getInt(1)).isEqualTo(1);
            }

            assertThatThrownBy(() -> apply(ExperienceTestBundles.valid()))
                    .isInstanceOf(SeedBundleException.class).hasMessageContaining("Another seed run holds the lock");
        }
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void theLockIsFreeAfterASuccessfulApplyEvenWhileTheSessionStaysOpen() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            new ExperienceSeedLoader(connection).apply(ExperienceTestBundles.read(ExperienceTestBundles.valid(),
                    directory));

            assertThat(lockIsFree()).isTrue();
            assertThat(connection.getAutoCommit()).as("the connection's auto-commit is restored").isTrue();
        }
    }

    @Test
    void theLockIsFreeAfterARejectedRunEvenWhileTheSessionStaysOpen() throws SQLException {
        Map<String, Object> bad = ExperienceTestBundles.valid();
        experiences(bad).get(0).put("topics", List.of("syn-exp-missing"));
        ExperienceBundle read = ExperienceTestBundles.read(bad, directory);

        try (Connection connection = dataSource.getConnection()) {
            assertThatThrownBy(() -> new ExperienceSeedLoader(connection).apply(read))
                    .isInstanceOf(SeedBundleException.class);

            assertThat(lockIsFree()).isTrue();
        }
    }

    @Test
    void anInvalidBundleNeverTouchesTheDatabaseOrTheLock() {
        Map<String, Object> bad = ExperienceTestBundles.valid();
        experiences(bad).get(0).put("experienceType", "NOPE");
        ExperienceBundle read = ExperienceTestBundles.read(bad, directory);
        Connection untouchable = (Connection) java.lang.reflect.Proxy.newProxyInstance(
                ExperienceSeedLoaderTest.class.getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    throw new AssertionError("the database must not be touched: " + method.getName());
                });

        assertThatThrownBy(() -> new ExperienceSeedLoader(untouchable).apply(read))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("not in the approved vocabulary");
        assertThatThrownBy(() -> new ExperienceSeedLoader(untouchable).plan(read))
                .isInstanceOf(SeedBundleException.class);
    }

    // ---- scope --------------------------------------------------------------------------------

    @Test
    void nothingTheLoaderDoesTouchesTheOtherSeedTables() throws SQLException {
        Map<String, Integer> before = new LinkedHashMap<>();
        for (String table : new String[] {"topic_measurement", "topic_alias", "topic_source", "discovery_event",
                "property_definition", "source", "relationship_type", "topic_relationship", "experience_media"}) {
            before.put(table, count(table));
        }

        apply(ExperienceTestBundles.valid());

        before.forEach((table, rows) -> assertThat(count(table)).as(table).isEqualTo(rows));
    }
}
