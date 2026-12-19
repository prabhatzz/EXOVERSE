package com.exoverse.seed;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Runs a loader's writes as one transaction, under the per-database {@link SeedLock}, and reports
 * the outcome without overstating it. Shared by {@link SeedLoader}, {@link RelationshipSeedLoader}
 * and {@link ExperienceSeedLoader}.
 *
 * <ul>
 *   <li>A failure before the commit is rolled back and reported as "nothing was committed".
 *   <li>A failure of the commit itself is a {@link SeedCommitOutcomeUnknownException}: the server
 *       may have applied it, so the run never claims that nothing was committed.
 *   <li>If the rollback fails as well, auto-commit is <b>not</b> switched back on: in MySQL,
 *       enabling auto-commit commits the open transaction, which would apply a half-finished
 *       seed. The transaction is left open and the server discards it when the session ends.
 * </ul>
 */
final class SeedTransaction {

    /** The loader's inserts and post-insert checks, run inside the transaction. */
    @FunctionalInterface
    interface Work {
        SeedReport run() throws SQLException;
    }

    private SeedTransaction() {
    }

    /**
     * @param what names the run in messages, for example "seed" or "relationship seed"
     */
    static SeedReport run(Connection connection, SeedLock lock, String what, Work work) {
        boolean originalAutoCommit = true;
        boolean locked = false;
        boolean open = false;
        try {
            originalAutoCommit = connection.getAutoCommit();
            locked = lock.acquire();
            connection.setAutoCommit(false);
            open = true;
            SeedReport report = work.run();
            try {
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                throw new SeedCommitOutcomeUnknownException(what, e);
            }
            open = false;
            return report;
        } catch (SQLException | RuntimeException e) {
            Exception rollbackFailure = open ? rollback(connection, e) : null;
            if (open && rollbackFailure == null) {
                open = false;
            }
            if (e instanceof SeedCommitOutcomeUnknownException unknown) {
                throw unknown;
            }
            if (rollbackFailure != null) {
                throw new SeedBundleException("The " + what + " failed and the rollback failed too ("
                        + rollbackFailure.getMessage() + "); nothing was committed, and the open transaction"
                        + " is discarded when the connection closes: " + e.getMessage(), e);
            }
            if (e instanceof SeedBundleException seed) {
                throw new SeedBundleException(seed.getMessage() + " (nothing was committed)", seed);
            }
            throw new SeedBundleException("The " + what + " failed and was rolled back (nothing was committed): "
                    + e.getMessage(), e);
        } finally {
            if (!open) {
                try {
                    connection.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                    // The connection is discarded by the caller.
                }
            }
            // While a transaction is still open, auto-commit stays off: switching it on would commit.
            if (locked) {
                lock.release();
            }
        }
    }

    /** Rolls back; returns null on success, or the rollback's own error, kept as suppressed. */
    private static Exception rollback(Connection connection, Exception failure) {
        try {
            connection.rollback();
            return null;
        } catch (SQLException | RuntimeException e) {
            failure.addSuppressed(e);
            return e;
        }
    }
}
