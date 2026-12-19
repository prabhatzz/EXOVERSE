package com.exoverse.seed;

/**
 * The commit itself failed. Unlike every other {@link SeedBundleException}, the outcome is not
 * known: the server may have committed the transaction before the failure reached the client (a
 * connection lost while the commit's reply was in flight looks exactly like a commit that never
 * arrived). The run must not report that nothing was committed; the operator has to look.
 */
public class SeedCommitOutcomeUnknownException extends SeedBundleException {

    public SeedCommitOutcomeUnknownException(String what, Throwable cause) {
        super("The commit of the " + what + " failed, so whether it was applied is unknown: " + cause.getMessage()
                + ". Run the dry run again to see what the database now holds.", cause);
    }
}
