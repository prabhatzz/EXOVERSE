package com.exoverse.seed;

import static com.exoverse.seed.RelationshipTestBundles.DOI;
import static com.exoverse.seed.RelationshipTestBundles.TOPIC_A;
import static com.exoverse.seed.RelationshipTestBundles.TOPIC_B;
import static com.exoverse.seed.RelationshipTestBundles.edges;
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

/** The {@code --relationships} command line: same safeguards as {@code --bundle}. */
class SeedMainRelationshipsTest {

    private record Result(int exit, String out, String err) {
    }

    @TempDir
    Path directory;

    private DriverManagerDataSource dataSource;
    private JdbcTemplate jdbc;

    @BeforeEach
    void freshDatabaseWithTopicsAndSource() {
        dataSource = (DriverManagerDataSource) MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        SchemaFixture db = SchemaFixture.on(jdbc);
        long category = db.insert("category", "slug", "syn-category", "name", "Synthetic category");
        db.topic(TOPIC_A, category, "PUBLISHED");
        db.topic(TOPIC_B, category, "PUBLISHED");
        db.insert("source", "reference_label", "Synthetic rel", "title", "Synthetic relationship source",
                "source_type", "JOURNAL_ARTICLE", "doi", DOI, "verification_status", "VERIFIED");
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
        return RelationshipTestBundles.write(RelationshipTestBundles.valid(), directory.resolve("relationships"));
    }

    private int edgesStored() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM topic_relationship", Integer.class);
    }

    @Test
    void withoutApplyTheRunIsAReadOnlyDryRun() {
        Result result = run(env(), "--relationships", validBundle().toString(), "--allow-remote");

        assertThat(result.exit()).isZero();
        assertThat(result.out()).contains("(dry run)").contains("DRY RUN (nothing was written)");
        assertThat(edgesStored()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM relationship_type", Integer.class)).isZero();
    }

    @Test
    void applyWritesAndASecondApplyChangesNothing() {
        Path bundle = validBundle();

        Result first = run(env(), "--relationships", bundle.toString(), "--apply", "--allow-remote");
        assertThat(first.exit()).isZero();
        assertThat(first.out()).contains("APPLIED").contains("(APPLY)");
        assertThat(edgesStored()).isEqualTo(1);

        Result second = run(env(), "--relationships", bundle.toString(), "--apply", "--allow-remote");
        assertThat(second.exit()).isZero();
        assertThat(second.out()).contains("inserted 0");
        assertThat(edgesStored()).isEqualTo(1);
    }

    @Test
    void aRejectedBundleExitsWithOneAndWritesNothing() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).get(0).put("targetTopic", "syn-rel-missing");
        Path path = RelationshipTestBundles.write(bundle, directory.resolve("bad"));

        Result result = run(env(), "--relationships", path.toString(), "--apply", "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("SEED REJECTED").contains("does not exist");
        assertThat(edgesStored()).isZero();
    }

    @Test
    void aMissingRelationshipsFileExitsWithOne() {
        Result result = run(env(), "--relationships", directory.toString(), "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("SEED REJECTED").contains("Cannot read");
    }

    @Test
    void aRemoteHostNeedsAllowRemote() {
        Map<String, String> env = env();
        env.put("DB_URL", "jdbc:mysql://db.example.invalid:3306/exoverse");

        Result result = run(env, "--relationships", validBundle().toString());

        assertThat(result.exit()).isEqualTo(2);
        assertThat(result.err()).contains("not local").contains("--allow-remote");
    }

    @Test
    void bundleAndRelationshipsCannotBeCombined() {
        Result result = run(env(), "--bundle", validBundle().toString(), "--relationships", validBundle().toString(),
                "--allow-remote");

        assertThat(result.exit()).isEqualTo(2);
        assertThat(result.err()).contains("cannot be combined");
    }

    @Test
    void fixturesApplyOnlyToTheMainBundle() {
        Result result = run(env(), "--relationships", validBundle().toString(), "--fixtures", directory.toString(),
                "--allow-remote");

        assertThat(result.exit()).isEqualTo(2);
        assertThat(result.err()).contains("--fixtures applies only to --bundle");
    }

    @Test
    void usageErrorsExitWithTwoAndNeverPrintThePassword() {
        assertThat(run(env(), "--relationships").exit()).isEqualTo(2);
        assertThat(run(env(), "--relationships", directory.resolve("nowhere").toString(), "--allow-remote").exit())
                .isEqualTo(2);
        assertThat(run(new HashMap<>(), "--relationships", validBundle().toString()).exit()).isEqualTo(2);

        Result result = run(env(), "--relationships", validBundle().toString(), "--allow-remote");
        assertThat(result.out() + result.err()).doesNotContain(dataSource.getPassword());
    }
}
