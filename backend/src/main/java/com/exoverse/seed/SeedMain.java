package com.exoverse.seed;

import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command-line entry point for the seed bundle. It is never started by the application: it is a
 * separate {@code main} that opens one plain JDBC connection and does not start Spring.
 *
 * <pre>
 *   --bundle &lt;directory&gt;   required: the folder holding bundle.json and measurements.json
 *   --relationships &lt;directory&gt;  instead of --bundle: the folder holding relationships.json
 *   --experiences &lt;directory&gt;  instead of --bundle: the folder holding experiences.json
 *   --fixtures &lt;directory&gt; the committed archive fixtures that fixture-origin rows are checked
 *                         against (default: src/test/resources/fixtures/nasa)
 *   --apply               write to the database (without it, the run is a read-only dry run)
 *   --allow-remote        permit a database host other than localhost
 * </pre>
 *
 * <p>The connection comes from the environment variables {@code DB_URL}, {@code DB_USERNAME} and
 * {@code DB_PASSWORD}, the same names the application uses. There are no defaults, so a run can
 * never silently target a database nobody named. The password is never printed.
 *
 * <p>Exit codes: 0 success, 1 the bundle is invalid or the run failed, 2 bad usage or missing
 * configuration. On exit code 1 the error line says whether the database may have changed: nothing
 * was committed, the changes were committed before the error, or (when the commit itself failed)
 * the outcome is unknown.
 */
public final class SeedMain {

    private static final Pattern JDBC_MYSQL = Pattern.compile("^jdbc:mysql://(\\[[^\\]]+\\]|[^/:?]+)(?::(\\d+))?/([^?]*).*$");
    private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]", "::1");
    /** The committed archive fixtures, relative to backend/ where the loader is run. */
    static final String DEFAULT_FIXTURE_DIRECTORY = "src/test/resources/fixtures/nasa";

    private SeedMain() {
    }

    /** Opens the run's one JDBC connection; tests pass their own to simulate failures. */
    @FunctionalInterface
    interface ConnectionFactory {
        Connection open(String url, String user, String password) throws SQLException;
    }

    public static void main(String[] args) {
        System.exit(run(args, System.getenv(), System.out, System.err));
    }

    /** The whole run, with its inputs and outputs passed in so tests can call it. */
    public static int run(String[] args, Map<String, String> env, PrintStream out, PrintStream err) {
        return run(args, env, out, err, DriverManager::getConnection);
    }

    static int run(String[] args, Map<String, String> env, PrintStream out, PrintStream err,
            ConnectionFactory connections) {
        String bundleDirectory = null;
        String relationshipsDirectory = null;
        String experiencesDirectory = null;
        boolean fixturesGiven = false;
        String fixtureDirectory = DEFAULT_FIXTURE_DIRECTORY;
        boolean apply = false;
        boolean allowRemote = false;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--bundle" -> {
                    if (i + 1 >= args.length) {
                        return usage(err, "--bundle needs a directory");
                    }
                    bundleDirectory = args[++i];
                }
                case "--relationships" -> {
                    if (i + 1 >= args.length) {
                        return usage(err, "--relationships needs a directory");
                    }
                    relationshipsDirectory = args[++i];
                }
                case "--experiences" -> {
                    if (i + 1 >= args.length) {
                        return usage(err, "--experiences needs a directory");
                    }
                    experiencesDirectory = args[++i];
                }
                case "--fixtures" -> {
                    if (i + 1 >= args.length) {
                        return usage(err, "--fixtures needs a directory");
                    }
                    fixtureDirectory = args[++i];
                    fixturesGiven = true;
                }
                case "--apply" -> apply = true;
                case "--allow-remote" -> allowRemote = true;
                default -> {
                    return usage(err, "unknown argument " + args[i]);
                }
            }
        }
        int chosen = (bundleDirectory != null ? 1 : 0) + (relationshipsDirectory != null ? 1 : 0)
                + (experiencesDirectory != null ? 1 : 0);
        if (chosen == 0) {
            return usage(err, "--bundle is required");
        }
        if (chosen > 1) {
            return usage(err, "--bundle, --relationships and --experiences cannot be combined; run them separately");
        }
        if (bundleDirectory == null && fixturesGiven) {
            return usage(err, "--fixtures applies only to --bundle");
        }
        String url = env.get("DB_URL");
        String user = env.get("DB_USERNAME");
        String password = env.get("DB_PASSWORD");
        if (isBlank(url) || isBlank(user) || password == null) {
            return usage(err, "DB_URL, DB_USERNAME and DB_PASSWORD must all be set (there are no defaults)");
        }
        Matcher target = JDBC_MYSQL.matcher(url);
        if (!target.matches()) {
            return usage(err, "DB_URL must look like jdbc:mysql://host:port/database");
        }
        String host = target.group(1);
        if (!LOCAL_HOSTS.contains(host.toLowerCase()) && !allowRemote) {
            return usage(err, "the target host '" + host + "' is not local; pass --allow-remote to confirm");
        }
        String chosenDirectory = bundleDirectory != null ? bundleDirectory
                : relationshipsDirectory != null ? relationshipsDirectory : experiencesDirectory;
        Path directory = Path.of(chosenDirectory);
        if (!Files.isDirectory(directory)) {
            return usage(err, "the bundle directory does not exist: " + chosenDirectory);
        }

        out.println("Target: " + host + (target.group(2) == null ? "" : ":" + target.group(2)) + "/" + target.group(3)
                + (apply ? "  (APPLY)" : "  (dry run)"));
        // What the database may have seen when an error arrives, so the error line can say so.
        boolean connected = false;
        boolean committed = false;
        try {
            if (relationshipsDirectory != null) {
                RelationshipBundle relationships = RelationshipBundleReader.read(directory);
                try (Connection connection = connections.open(url, user, password)) {
                    connected = true;
                    RelationshipSeedLoader loader = new RelationshipSeedLoader(connection);
                    SeedReport report = apply ? loader.apply(relationships) : loader.plan(relationships);
                    committed = apply;
                    out.print(report.format());
                }
                return 0;
            }
            if (experiencesDirectory != null) {
                ExperienceBundle experiences = ExperienceBundleReader.read(directory);
                try (Connection connection = connections.open(url, user, password)) {
                    connected = true;
                    ExperienceSeedLoader loader = new ExperienceSeedLoader(connection);
                    SeedReport report = apply ? loader.apply(experiences) : loader.plan(experiences);
                    committed = apply;
                    out.print(report.format());
                }
                return 0;
            }
            SeedBundle bundle = SeedBundleReader.read(directory);
            try (Connection connection = connections.open(url, user, password)) {
                connected = true;
                SeedLoader loader = new SeedLoader(connection, Path.of(fixtureDirectory));
                SeedReport report = apply ? loader.apply(bundle) : loader.plan(bundle);
                committed = apply;
                out.print(report.format());
            }
            return 0;
        } catch (SeedCommitOutcomeUnknownException e) {
            err.println("DATABASE ERROR (outcome unknown: the changes may or may not have been committed): "
                    + e.getMessage());
            return 1;
        } catch (SeedBundleException e) {
            err.println("SEED REJECTED: " + e.getMessage());
            return 1;
        } catch (SQLException e) {
            err.println("DATABASE ERROR (" + outcome(apply, connected, committed) + "): " + e.getMessage());
            return 1;
        } catch (RuntimeException e) {
            err.println("UNEXPECTED ERROR (" + outcome(apply, connected, committed) + "): " + e);
            e.printStackTrace(err);
            return 1;
        }
    }

    /**
     * What an error after the loader can say about the database. The loaders turn every failure
     * inside their transaction into a {@link SeedBundleException}, so an error that reaches here
     * either came before the transaction or after the commit.
     */
    private static String outcome(boolean apply, boolean connected, boolean committed) {
        if (committed) {
            return "the changes WERE committed before this error";
        }
        if (!connected) {
            return "nothing was committed; no database connection was open";
        }
        if (!apply) {
            return "dry run; nothing was written";
        }
        return "the commit was not confirmed, so changes may have been made; run the dry run to see what the"
                + " database now holds";
    }

    private static int usage(PrintStream err, String message) {
        err.println("Usage error: " + message);
        err.println("Usage: SeedMain --bundle <directory> [--fixtures <directory>] [--apply] [--allow-remote]");
        err.println("   or: SeedMain --relationships <directory> [--apply] [--allow-remote]");
        err.println("   or: SeedMain --experiences <directory> [--apply] [--allow-remote]");
        err.println("Environment: DB_URL, DB_USERNAME, DB_PASSWORD (required, no defaults)");
        return 2;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
