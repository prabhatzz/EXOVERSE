package com.exoverse.seed;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.seed.SeedTestBundles.Bundle;
import com.exoverse.support.MySqlTestDatabase;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** The command line: dry run by default, explicit apply, local-only unless confirmed, no secrets printed. */
class SeedMainTest {

    private record Result(int exit, String out, String err) {
    }

    @TempDir
    Path directory;

    private DriverManagerDataSource dataSource;
    private JdbcTemplate jdbc;

    @BeforeEach
    void freshDatabase() {
        dataSource = (DriverManagerDataSource) MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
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

    /** Runs with a connection the test controls, to simulate failures the database cannot be made to produce. */
    private Result run(Map<String, String> env, SeedMain.ConnectionFactory connections, String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int exit = SeedMain.run(args, env, new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8), connections);
        return new Result(exit, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
    }

    /** A real connection whose named method runs, then fails with the given exception. */
    private static SeedMain.ConnectionFactory failingAfter(String methodName, Throwable failure) {
        return (url, user, password) -> {
            Connection real = DriverManager.getConnection(url, user, password);
            return (Connection) Proxy.newProxyInstance(SeedMainTest.class.getClassLoader(),
                    new Class<?>[] {Connection.class}, (proxy, method, args) -> {
                        Object result;
                        try {
                            result = method.invoke(real, args);
                        } catch (InvocationTargetException e) {
                            throw e.getCause();
                        }
                        if (method.getName().equals(methodName)) {
                            throw failure;
                        }
                        return result;
                    });
        };
    }

    private Path validBundle() {
        Bundle bundle = SeedTestBundles.valid();
        return bundle.write(directory.resolve("bundle"));
    }

    private String fixtures() {
        return SeedTestFixtures.write(directory.resolve("fixtures")).toString();
    }

    private int measurements() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM topic_measurement", Integer.class);
    }

    @Test
    void withoutApplyTheRunIsAReadOnlyDryRun() {
        Result result = run(env(), "--bundle", validBundle().toString(), "--fixtures", fixtures(), "--allow-remote");

        assertThat(result.exit()).isZero();
        assertThat(result.out()).contains("dry run").contains("DRY RUN (nothing was written)");
        assertThat(measurements()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM topic", Integer.class)).isZero();
    }

    @Test
    void applyWritesAndAnImmediateSecondApplyChangesNothing() {
        Path bundle = validBundle();

        Result first = run(env(), "--bundle", bundle.toString(), "--fixtures", fixtures(), "--apply", "--allow-remote");
        assertThat(first.exit()).isZero();
        assertThat(first.out()).contains("APPLIED").contains("(APPLY)");
        assertThat(measurements()).isEqualTo(4);

        Result second = run(env(), "--bundle", bundle.toString(), "--fixtures", fixtures(), "--apply", "--allow-remote");
        assertThat(second.exit()).isZero();
        assertThat(second.out()).contains("inserted 0");
        assertThat(measurements()).isEqualTo(4);
    }

    @Test
    void anInvalidBundleExitsWithOneAndWritesNothing() {
        Bundle bundle = SeedTestBundles.valid();
        bundle.measurement(0).put("verificationStatus", "UNVERIFIED");
        Path path = bundle.write(directory.resolve("bad"));

        Result result = run(env(), "--bundle", path.toString(), "--apply", "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("SEED REJECTED").contains("must be VERIFIED");
        assertThat(measurements()).isZero();
    }

    @Test
    void aFixtureMismatchExitsWithOneAndWritesNothing() {
        Bundle bundle = SeedTestBundles.valid();
        bundle.measurement(1).put("valueNumber", "888.6"); // the synthetic fixture says 888.5
        bundle.rehash(bundle.measurement(1));
        Path path = bundle.write(directory.resolve("mismatch"));

        Result result = run(env(), "--bundle", path.toString(), "--fixtures", fixtures(), "--apply", "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("SEED REJECTED").contains("disagrees with the committed fixture");
        assertThat(measurements()).isZero();
    }

    @Test
    void aMissingFixtureDirectoryRejectsABundleWithFixtureRows() {
        Result result = run(env(), "--bundle", validBundle().toString(), "--fixtures",
                directory.resolve("no-fixtures").toString(), "--apply", "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("cannot read the fixture or its metadata");
        assertThat(measurements()).isZero();
    }

    @Test
    void theFixturesOptionNeedsADirectory() {
        assertThat(run(env(), "--bundle", validBundle().toString(), "--fixtures").exit()).isEqualTo(2);
    }

    @Test
    void theConnectionMustBeNamedExplicitlyThereAreNoDefaults() {
        Result result = run(new HashMap<>(), "--bundle", validBundle().toString());

        assertThat(result.exit()).isEqualTo(2);
        assertThat(result.err()).contains("DB_URL, DB_USERNAME and DB_PASSWORD must all be set");
    }

    @Test
    void aRemoteHostIsRefusedUnlessConfirmedAndNothingIsContacted() {
        Map<String, String> env = env();
        env.put("DB_URL", "jdbc:mysql://db.example.invalid:3306/exoverse");

        Result result = run(env, "--bundle", validBundle().toString(), "--apply");

        assertThat(result.exit()).isEqualTo(2);
        assertThat(result.err()).contains("not local").contains("--allow-remote");
    }

    @Test
    void usageErrorsExitWithTwo() {
        assertThat(run(env()).exit()).isEqualTo(2);
        assertThat(run(env(), "--bundle").exit()).isEqualTo(2);
        assertThat(run(env(), "--bundle", validBundle().toString(), "--surprise").exit()).isEqualTo(2);
        assertThat(run(env(), "--bundle", directory.resolve("missing").toString(), "--allow-remote").exit()).isEqualTo(2);
    }

    @Test
    void thePasswordIsNeverPrinted() {
        Result result = run(env(), "--bundle", validBundle().toString(), "--fixtures", fixtures(), "--apply", "--allow-remote");

        assertThat(result.out() + result.err()).doesNotContain(dataSource.getPassword());
    }

    // ---- what an error says about the database ----------------------------------------------

    @Test
    void aFailureClosingTheConnectionAfterACommittedApplySaysTheChangesWereCommitted() {
        Result result = run(env(), failingAfter("close", new SQLException("injected close failure")),
                "--bundle", validBundle().toString(), "--fixtures", fixtures(), "--apply", "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("DATABASE ERROR (the changes WERE committed before this error)")
                .contains("injected close failure")
                .doesNotContain("nothing was committed");
        assertThat(measurements()).isEqualTo(4);
    }

    @Test
    void aLostCommitReplyIsReportedAsAnUnknownOutcomeNeverAsNothingCommitted() {
        Result result = run(env(), failingAfter("commit", new SQLException("injected: the reply to COMMIT was lost")),
                "--bundle", validBundle().toString(), "--fixtures", fixtures(), "--apply", "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err()).contains("outcome unknown").contains("Run the dry run again")
                .doesNotContain("nothing was committed");
        assertThat(measurements()).as("the commit did reach the server").isEqualTo(4);
    }

    @Test
    void anUnexpectedRuntimeErrorExitsWithOneAndSaysWhatTheDatabaseSaw() {
        Result dryRun = run(env(), failingAfter("isReadOnly", new IllegalStateException("injected driver bug")),
                "--bundle", validBundle().toString(), "--fixtures", fixtures(), "--allow-remote");

        assertThat(dryRun.exit()).isEqualTo(1);
        assertThat(dryRun.err()).contains("UNEXPECTED ERROR (dry run; nothing was written)")
                .contains("IllegalStateException: injected driver bug")
                .contains("\tat ");
        assertThat(measurements()).isZero();

        Result afterCommit = run(env(), failingAfter("close", new IllegalStateException("injected close bug")),
                "--bundle", validBundle().toString(), "--fixtures", fixtures(), "--apply", "--allow-remote");

        assertThat(afterCommit.exit()).isEqualTo(1);
        assertThat(afterCommit.err()).contains("UNEXPECTED ERROR (the changes WERE committed before this error)");
        assertThat(measurements()).isEqualTo(4);
    }

    @Test
    void aConnectionThatCannotBeOpenedSaysNothingWasCommitted() {
        Result result = run(env(), (url, user, password) -> {
            throw new SQLException("injected: connection refused");
        }, "--bundle", validBundle().toString(), "--fixtures", fixtures(), "--apply", "--allow-remote");

        assertThat(result.exit()).isEqualTo(1);
        assertThat(result.err())
                .contains("DATABASE ERROR (nothing was committed; no database connection was open)");
    }
}
