package com.exoverse.seed;

import static com.exoverse.support.SchemaFixture.assertRejectedBy;
import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.SchemaFixture;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The validator's copy of the schema's column sizes and its collation key are checked against the
 * real migrated database, so they cannot drift from {@code V1__core_schema.sql} or from MySQL.
 */
class SeedSchemaLimitsTest {

    private static final List<String> WRITTEN_TABLES = List.of("category", "property_definition", "source", "topic",
            "topic_alias", "discovery_event", "topic_measurement");

    /** Text columns the seed does not write as free text (hashes, or columns the bundle has no field for). */
    private static final Set<String> NOT_FREE_TEXT = Set.of("topic_measurement.measurement_hash",
            "topic_measurement.raw_sha256", "topic_measurement.external_record_id",
            "topic_measurement.dataset_version");

    private final SchemaFixture db = SchemaFixture.migrated();
    private final JdbcTemplate jdbc = db.jdbc;

    @Test
    void everyLimitInTheValidatorEqualsTheColumnSizeInTheMigratedSchema() {
        for (Map.Entry<String, Integer> limit : SeedBundleValidator.COLUMN_LIMITS.entrySet()) {
            String[] parts = limit.getKey().split("\\.");
            Long actual = jdbc.queryForObject("SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?", Long.class,
                    parts[0], parts[1]);

            assertThat(actual).as(limit.getKey()).isEqualTo(limit.getValue().longValue());
        }
    }

    @Test
    void noTextColumnTheSeedWritesIsMissingFromTheLimitTable() {
        List<Map<String, Object>> columns = jdbc.queryForList("SELECT TABLE_NAME, COLUMN_NAME FROM "
                + "information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME IN ("
                + String.join(",", WRITTEN_TABLES.stream().map(t -> "'" + t + "'").toList())
                + ") AND DATA_TYPE IN ('varchar', 'char', 'text', 'mediumtext', 'longtext')");

        Set<String> unlisted = new TreeSet<>();
        for (Map<String, Object> column : columns) {
            String key = column.get("TABLE_NAME") + "." + column.get("COLUMN_NAME");
            if (!SeedBundleValidator.COLUMN_LIMITS.containsKey(key) && !NOT_FREE_TEXT.contains(key)) {
                unlisted.add(key);
            }
        }

        assertThat(unlisted).as("text columns with no length check").isEmpty();
    }

    @Test
    void measurementNumbersAreDecimal24And10AsTheValidatorAssumes() {
        for (String column : List.of("value_number", "uncertainty_plus", "uncertainty_minus")) {
            Map<String, Object> row = jdbc.queryForMap("SELECT NUMERIC_PRECISION, NUMERIC_SCALE FROM "
                    + "information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = "
                    + "'topic_measurement' AND COLUMN_NAME = '" + column + "'");

            assertThat(((Number) row.get("NUMERIC_SCALE")).intValue()).as(column).isEqualTo(SeedBundleValidator.DECIMAL_SCALE);
            assertThat(((Number) row.get("NUMERIC_PRECISION")).intValue()).as(column)
                    .isEqualTo(SeedBundleValidator.DECIMAL_SCALE + SeedBundleValidator.DECIMAL_INTEGER_DIGITS);
        }
    }

    @Test
    void mysqlRoundsAnExtraDecimalPlaceSilentlyWhichIsWhyThePreflightRefusesIt() {
        long topic = db.topic(db.unique("round"), db.category(), "DRAFT");
        long property = db.property("units");
        long source = db.insert("source", "reference_label", "Round 2020", "title", "t", "source_type",
                "JOURNAL_ARTICLE", "doi", "10.1000/" + db.unique("round"));

        db.measurement(new SchemaFixture.Base(topic, property, source), "value_number",
                new java.math.BigDecimal("0.12345678905"));

        assertThat(jdbc.queryForObject("SELECT value_number FROM topic_measurement WHERE topic_id = ?",
                java.math.BigDecimal.class, topic)).as("the 11th place was rounded, not rejected")
                .isEqualByComparingTo("0.1234567891");
    }

    // ---- the collation key against MySQL itself ---------------------------------------------------

    @Test
    void theCollationKeyAgreesWithMysqlsAccentAndCaseInsensitiveComparison() {
        String[][] pairs = {
                {"Synthetic World", "synthetic world"},
                {"SYNTHETIC", "synthetic"},
                {"Café", "Cafe"},
                {"é", "e"},
                {"Ångström", "angstrom"},
                {"alias one", "alias two"},
                {"a", "b"},
                {"a ", "a"},
                {"synthetic-1", "synthetic 1"}};
        for (String[] pair : pairs) {
            Boolean mysqlSaysEqual = jdbc.queryForObject(
                    "SELECT CONVERT(? USING utf8mb4) COLLATE utf8mb4_0900_ai_ci = "
                            + "CONVERT(? USING utf8mb4) COLLATE utf8mb4_0900_ai_ci", Boolean.class, pair[0], pair[1]);

            assertThat(SeedBundleValidator.collationKey(pair[0]).equals(SeedBundleValidator.collationKey(pair[1])))
                    .as("'" + pair[0] + "' vs '" + pair[1] + "'").isEqualTo(mysqlSaysEqual);
        }
    }

    @Test
    void theRealUniqueIndexOnAliasesRejectsExactlyWhatThePreflightRefuses() {
        long topic = db.topic(db.unique("alias"), db.category(), "DRAFT");
        db.insert("topic_alias", "topic_id", topic, "alias", "Cafe");

        assertRejectedBy("uk_alias_topic_alias",
                () -> db.insert("topic_alias", "topic_id", topic, "alias", "Café"));
        assertRejectedBy("uk_alias_topic_alias",
                () -> db.insert("topic_alias", "topic_id", topic, "alias", "CAFE"));
        db.insert("topic_alias", "topic_id", topic, "alias", "Cafe au lait"); // different text is fine
    }
}
