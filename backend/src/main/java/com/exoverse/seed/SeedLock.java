package com.exoverse.seed;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HexFormat;

/**
 * The MySQL named lock that keeps two seed runs against the same database from overlapping.
 * Locks are server-wide in MySQL, so the name carries the database identity: two databases on
 * one server do not block each other, and two runs against the same database do.
 *
 * <p>Shared by {@link SeedLoader} and {@link RelationshipSeedLoader}. Moved out of
 * {@code SeedLoader} without any change to its statements or behaviour.
 */
final class SeedLock {

    private static final String LOCK_PREFIX = "exoverse_seed:";
    /** MySQL rejects a named lock longer than 64 characters. */
    private static final int MAX_LOCK_NAME = 64;

    private final Connection connection;
    private String heldLock;

    SeedLock(Connection connection) {
        this.connection = connection;
    }

    /**
     * The named lock for a database. The readable part is shortened and a hash of the full name
     * keeps it unique, so the result always fits MySQL's 64-character limit.
     */
    static String lockName(String database) {
        String readable = database.replaceAll("[^A-Za-z0-9_]", "_");
        if (readable.length() > 24) {
            readable = readable.substring(0, 24);
        }
        String name = LOCK_PREFIX + readable + ":" + sha256Prefix(database, 16);
        if (name.length() > MAX_LOCK_NAME) {
            throw new IllegalStateException("The lock name is longer than MySQL allows: " + name);
        }
        return name;
    }

    private static String sha256Prefix(String text, int hexCharacters) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).substring(0, hexCharacters);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the JDK", e);
        }
    }

    boolean acquire() throws SQLException {
        String name = lockName(currentDatabase());
        try (PreparedStatement statement = connection.prepareStatement("SELECT GET_LOCK(?, 0)")) {
            statement.setString(1, name);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                if (rs.getInt(1) != 1) {
                    throw new SeedBundleException("Another seed run holds the lock '" + name
                            + "' for this database; nothing was changed");
                }
                heldLock = name;
                return true;
            }
        }
    }

    /** The database this connection writes to; its identity is part of the lock name. */
    private String currentDatabase() throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery("SELECT DATABASE()")) {
            rs.next();
            String database = rs.getString(1);
            if (database == null || database.isBlank()) {
                throw new SeedBundleException("The connection has no database selected; the seed needs a target "
                        + "database to lock");
            }
            return database;
        }
    }

    void release() {
        try (PreparedStatement statement = connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            statement.setString(1, heldLock);
            statement.executeQuery().close();
        } catch (SQLException ignored) {
            // The lock is released anyway when the session ends.
        } finally {
            heldLock = null;
        }
    }
}
