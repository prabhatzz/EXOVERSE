package com.exoverse.seed;

/**
 * The seed bundle is invalid, conflicts with data already in the database, or fails a post-insert
 * check. Whatever the cause, the seed run stops and nothing is committed. The one exception is
 * the subclass {@link SeedCommitOutcomeUnknownException}: the commit itself failed, and whether it
 * was applied is unknown.
 */
public class SeedBundleException extends RuntimeException {

    public SeedBundleException(String message) {
        super(message);
    }

    public SeedBundleException(String message, Throwable cause) {
        super(message, cause);
    }
}
