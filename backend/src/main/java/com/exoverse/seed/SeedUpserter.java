package com.exoverse.seed;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Finds a row by natural key, compares it, and inserts it when absent. Never updates.
 *
 * <p>Shared by {@link SeedLoader} and {@link RelationshipSeedLoader} so the append-only
 * comparison rules exist in exactly one place. Moved out of {@code SeedLoader} without any change
 * to its statements or behaviour.
 */
final class SeedUpserter {

    private final Connection connection;
    private final boolean write;
    private final SeedReport report;
    private long fakeId = 0;

    SeedUpserter(Connection connection, boolean write, SeedReport report) {
        this.connection = connection;
        this.write = write;
        this.report = report;
    }

    long upsert(String table, String idColumn, List<String> keyColumns, Map<String, Object> columns)
            throws SQLException {
        List<String> select = new ArrayList<>();
        if (idColumn != null) {
            select.add(idColumn);
        }
        select.addAll(columns.keySet());
        StringBuilder where = new StringBuilder();
        for (String key : keyColumns) {
            where.append(where.length() == 0 ? "" : " AND ").append(key).append(" <=> ?");
        }
        String sql = "SELECT " + String.join(", ", select) + " FROM " + table + " WHERE " + where;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = 1;
            for (String key : keyColumns) {
                bind(statement, index++, columns.get(key));
            }
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    compare(table, keyColumns, columns, rs);
                    report.count(table, false);
                    return idColumn == null ? 0 : rs.getLong(idColumn);
                }
            }
        }
        report.count(table, true);
        if (!write) {
            return --fakeId;
        }
        return insert(table, idColumn, columns);
    }

    private void compare(String table, List<String> keyColumns, Map<String, Object> expected, ResultSet rs)
            throws SQLException {
        for (Map.Entry<String, Object> entry : expected.entrySet()) {
            Object actual = normalise(rs.getObject(entry.getKey()));
            Object wanted = normalise(entry.getValue());
            if (!same(wanted, actual)) {
                StringBuilder key = new StringBuilder();
                for (String k : keyColumns) {
                    key.append(key.length() == 0 ? "" : ", ").append(k).append('=').append(expected.get(k));
                }
                throw new SeedBundleException("Conflict in " + table + " (" + key + "): column '"
                        + entry.getKey() + "' is " + actual + " in the database but " + wanted
                        + " in the bundle. The seed never overwrites an existing row; correct forward through "
                        + "the superseding and retirement rules");
            }
        }
    }

    private long insert(String table, String idColumn, Map<String, Object> columns) throws SQLException {
        String names = String.join(", ", columns.keySet());
        String marks = String.join(", ", java.util.Collections.nCopies(columns.size(), "?"));
        String sql = "INSERT INTO " + table + " (" + names + ") VALUES (" + marks + ")";
        try (PreparedStatement statement = idColumn == null
                ? connection.prepareStatement(sql)
                : connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int index = 1;
            for (Object value : columns.values()) {
                bind(statement, index++, value);
            }
            statement.executeUpdate();
            if (idColumn == null) {
                return 0;
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated key returned for " + table);
                }
                return keys.getLong(1);
            }
        }
    }

    private static void bind(PreparedStatement statement, int index, Object value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.NULL);
        } else {
            statement.setObject(index, value);
        }
    }

    private static Object normalise(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal.signum() == 0 ? BigDecimal.ZERO : decimal.stripTrailingZeros();
        }
        if (value instanceof Boolean || value instanceof String) {
            return value;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.longValue());
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        if (value instanceof LocalDate || value instanceof LocalDateTime) {
            return value;
        }
        return value;
    }

    private static boolean same(Object wanted, Object actual) {
        if (wanted instanceof BigDecimal a && actual instanceof BigDecimal b) {
            return a.compareTo(b) == 0;
        }
        if (wanted instanceof Boolean flag && actual instanceof BigDecimal number) {
            return flag == (number.signum() != 0);
        }
        return Objects.equals(wanted, actual);
    }
}
