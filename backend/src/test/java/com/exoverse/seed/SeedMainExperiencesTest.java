package com.exoverse.seed;

import static com.exoverse.seed.ExperienceTestBundles.EXPERIENCE_B;
import static com.exoverse.seed.ExperienceTestBundles.TOPIC_A;
import static com.exoverse.seed.ExperienceTestBundles.TOPIC_B;
import static com.exoverse.seed.ExperienceTestBundles.experience;
import static com.exoverse.seed.ExperienceTestBundles.experiences;
import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** The {@code --experiences} command line: same safeguards as {@code --bundle} and {@code --relationships}. */
class SeedMainExperiencesTest {

    private record Result(int exit, String out, String err) {
    }

    @TempDir
    Path directory;

    private DriverManagerDataSource dataSource;
    private JdbcTemplate jdbc;

    @BeforeEach
    void freshDatabaseWithTopics() {
        dataSource = (DriverManagerDataSource) MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        SchemaFixture db = SchemaFixture.on(jdbc);
        long category = db.insert("category", "slug", "syn-category", "name", "Synthetic category");
        db.topic(TOPIC_A, category, "PUBLISHED");
        db.topic(TOPIC_B, category, "PUBLISHED");
    }

    private Map<String, String> env() {
        Map<String, String> env = new HashMap<>();
        env.put("DB_URL", dataSource.getUrl());
        env.put("DB_USERNAME", dataSource.getUsername());
        env.put("DB_PASSWORD", dataSource.getPassword());
        return env;
    }

    private Result run(Map<String, String> env, String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int exit = SeedMain.run(args, env, new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
        return new Result(exit, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
    }

    private Path validBundle() {
        return ExperienceTestBundles.write(ExperienceTestBundles.valid(), directory.resolve("experiences"));
    }

    private int experiencesStored() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM experience", Integer.class);
    }

    @Test
    void withoutApplyTheRunIsAReadOnlyDryRun() {
        Result result = run(env(), "--experiences", validBundle().toString(), "--allow-remote");

        assertThat(result.exit()).isZero();
        assertThat(result.out()).contains("(dry run)").contains("DRY RUN (nothing was written)");
        assertThat(experiencesStored()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM experience_topic", Integer.class)).isZero();
    }

    @Test
    void applyWritesAndASecondApplyChangesNothing() {
        Path bundle = validBundle();

        Result first = run(env(), "--experiences", bundle.toString(), "--apply", "--allow-remote");
        assertThat(first.exit()).isZero();
        assertThat(first.out()).contains("APPLIED").contains("(APPLY)");
        assertThat(experiencesStored()).isEqualTo(1);

        Result second = run(env(), "--experiences", bundle.toString(), "--apply", "--allow-remote");
        assertThat(second.exit()).isZero();
        assertThat(second.out()).contains("inserted 0");
        assertThat(experiencesStored()).isEqualTo(1);
    }

    @Test
    void aRejectedBundleExitsWithOneAndWritesNothing() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).add(experience(EXPERIENCE_B, TOPIC_A)); // two on one topic
        Path path = ExperienceTestBundles.write(bundle, directory.resolve("bad"));

        Result result = run(env(), "--experiences", path.toString(), "--apply", "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("SEED REJECTED").contains("more than one published experience");
        assertThat(experiencesStored()).isZero();
    }

    @Test
    void aMissingExperiencesFileExitsWithOne() {
        Result result = run(env(), "--experiences", directory.toString(), "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("SEED REJECTED").contains("Cannot read");
    }

    @Test
    void aRemoteHostNeedsAllowRemote() {
        Map<String, String> env = env();
        env.put("DB_URL", "jdbc:mysql://db.example.invalid:3306/exoverse");

        Result result = run(env, "--experiences", validBundle().toString());

        assertThat(result.exit()).isEqualTo(2);
        assertThat(result.err()).contains("not local").contains("--allow-remote");
    }

    @Test
    void theThreeBundleKindsCannotBeCombined() {
        String dir = validBundle().toString();

        for (String[] args : new String[][] {
                {"--experiences", dir, "--bundle", dir},
                {"--experiences", dir, "--relationships", dir},
                {"--bundle", dir, "--relationships", dir}}) {
            Result result = run(env(), args);
            assertThat(result.exit()).as(String.join(" ", args)).isEqualTo(2);
            assertThat(result.err()).contains("cannot be combined");
        }
    }

    @Test
    void fixturesApplyOnlyToTheMainBundle() {
        Result result = run(env(), "--experiences", validBundle().toString(), "--fixtures", directory.toString(),
                "--allow-remote");

        assertThat(result.exit()).isEqualTo(2);
        assertThat(result.err()).contains("--fixtures applies only to --bundle");
    }

    @Test
    void theOptionNeedsADirectoryAndAnExistingOne() {
        assertThat(run(env(), "--experiences").exit()).isEqualTo(2);
        Result missing = run(env(), "--experiences", directory.resolve("nowhere").toString(), "--allow-remote");
        assertThat(missing.exit()).isEqualTo(2);
        assertThat(missing.err()).contains("does not exist");
    }

    @Test
    void theProductionExperiencesFolderIsIntentionallyEmpty() throws Exception {
        Path folder = Path.of("seed/experiences");

        assertThat(folder.resolve("README.md")).exists();
        try (var files = java.nio.file.Files.list(folder)) {
            assertThat(files.map(p -> p.getFileName().toString())).containsExactly("README.md");
        }
    }
}
