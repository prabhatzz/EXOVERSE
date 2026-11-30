package com.exoverse.support;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

/**
 * A freshly migrated schema plus small insert helpers for constraint tests.
 *
 * <p>Helpers insert only the columns a test names, so every other column keeps the default
 * the schema defines. That is what lets tests prove defaults and NOT NULL rules.
 */
public final class SchemaFixture {

    /** Parent rows a measurement needs. */
    public record Base(long topicId, long propertyId, long sourceId) {
    }

    public final JdbcTemplate jdbc;
    private final AtomicLong sequence = new AtomicLong(1);

    private SchemaFixture(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Wraps an existing JdbcTemplate, for example the one Spring manages inside a rolled-back test. */
    public static SchemaFixture on(JdbcTemplate jdbc) {
        return new SchemaFixture(jdbc);
    }

    public static SchemaFixture migrated() {
        return new SchemaFixture(new JdbcTemplate(MySqlTestDatabase.freshMigratedDataSource()));
    }

    public String unique(String prefix) {
        return prefix + "-" + sequence.getAndIncrement();
    }

    /** A 64-character lowercase hex string, unique per call. */
    public String nextHash() {
        return String.format("%064x", sequence.getAndIncrement());
    }

    /** Asserts the statement is rejected, and that MySQL names the expected constraint or key. */
    public static void assertRejectedBy(String constraintName, ThrowingCallable statement) {
        assertThatThrownBy(statement)
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining(constraintName);
    }

    /** Asserts the statement is rejected for any database reason (for example an invalid enum value). */
    public static void assertRejected(ThrowingCallable statement) {
        assertThatThrownBy(statement).isInstanceOf(DataAccessException.class);
    }

    // ---- generic insert ----------------------------------------------------------------------

    private static Map<String, Object> pairs(Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Expected key/value pairs");
        }
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    /** Inserts a row and returns its generated id, or -1 for tables without one (join tables). */
    public long insert(String table, Object... keyValues) {
        return insert(table, pairs(keyValues));
    }

    private long insert(String table, Map<String, Object> columns) {
        String names = String.join(", ", columns.keySet());
        String marks = columns.keySet().stream().map(k -> "?").collect(Collectors.joining(", "));
        String sql = "INSERT INTO " + table + " (" + names + ") VALUES (" + marks + ")";
        List<Object> values = List.copyOf(columns.values().stream()
                .map(v -> v == null ? NULL_MARKER : v).toList());
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < values.size(); i++) {
                Object value = values.get(i);
                statement.setObject(i + 1, value == NULL_MARKER ? null : value);
            }
            return statement;
        }, keys);
        return keys.getKeyList().isEmpty() ? -1 : ((Number) keys.getKeyList().get(0).values().iterator().next()).longValue();
    }

    private static final Object NULL_MARKER = new Object();

    // ---- domain helpers ----------------------------------------------------------------------

    public long category() {
        return insert("category", "slug", unique("category"), "name", "Category");
    }

    public long topic() {
        return topic(unique("topic"), category(), "DRAFT");
    }

    public long topic(String slug, long categoryId, String publicationStatus) {
        return insert("topic",
                "slug", slug,
                "name", slug,
                "category_id", categoryId,
                "evidence_label", "OBSERVED",
                "publication_status", publicationStatus);
    }

    public long property(String unit) {
        return insert("property_definition",
                "property_key", unique("property").replace('-', '_'),
                "label", "Property",
                "canonical_unit", unit,
                "value_type", "NUMBER");
    }

    public long source() {
        long n = sequence.getAndIncrement();
        return insert("source",
                "reference_label", "Author et al. 2020",
                "title", "A paper " + n,
                "source_type", "JOURNAL_ARTICLE",
                "doi", "10.1000/test." + n);
    }

    public Base base() {
        return new Base(topic(), property("Earth radii"), source());
    }

    /**
     * Inserts a published, verified, non-primary numeric measurement for {@code base}; the
     * overrides replace or add columns. Pass {@code null} as a value to store SQL NULL.
     */
    public long measurement(Base base, Object... overrides) {
        Map<String, Object> columns = new LinkedHashMap<>();
        columns.put("topic_id", base.topicId());
        columns.put("property_id", base.propertyId());
        columns.put("source_id", base.sourceId());
        columns.put("value_number", new BigDecimal("1.5"));
        columns.put("unit", "Earth radii");
        columns.put("value_kind", "MEASURED");
        columns.put("evidence_label", "OBSERVED");
        columns.put("verification_status", "VERIFIED");
        columns.put("publication_status", "PUBLISHED");
        columns.put("is_primary", false);
        columns.put("published_at", LocalDateTime.of(2026, 11, 30, 12, 0));
        columns.put("measurement_hash", nextHash());
        columns.putAll(pairs(overrides));
        return insert("topic_measurement", columns);
    }

    /** A minimal draft row: only the NOT NULL columns without defaults are provided. */
    public long minimalMeasurement(Base base) {
        return insert("topic_measurement",
                "topic_id", base.topicId(),
                "property_id", base.propertyId(),
                "source_id", base.sourceId(),
                "value_kind", "MEASURED",
                "evidence_label", "OBSERVED",
                "measurement_hash", nextHash());
    }
}
