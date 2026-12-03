package com.exoverse.db;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.SchemaFixture;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Pins V2__topic_search_indexes.sql: FULLTEXT indexes on topic(name, short_description) and
 * topic_alias(alias), exclusion of long_description, and zero Flyway seed data (Blueprint v0.3
 * section 6 and G5).
 */
class TopicSearchMigrationTest {

    private static JdbcTemplate jdbc;

    @BeforeAll
    static void migrate() {
        jdbc = SchemaFixture.migrated().jdbc;
    }

    private static Set<String> strings(String sql) {
        return new TreeSet<>(jdbc.query(sql, (rs, i) -> rs.getString(1)));
    }

    @Test
    void flywayAppliesVersionTwoForTopicSearchIndexes() {
        List<String> versions = jdbc.query(
                "SELECT CONCAT(version, ':', description) FROM flyway_schema_history "
                        + "WHERE success = 1 ORDER BY installed_rank",
                (rs, i) -> rs.getString(1));

        assertThat(versions).contains("2:topic search indexes");
    }

    @Test
    void createsExactFulltextIndexesAndExcludesLongDescription() {
        assertThat(strings(
                "SELECT CONCAT(index_name, '|', table_name, '|', GROUP_CONCAT(column_name ORDER BY seq_in_index)) "
                        + "FROM information_schema.statistics "
                        + "WHERE table_schema = DATABASE() AND index_type = 'FULLTEXT' "
                        + "GROUP BY table_name, index_name"))
                .containsExactlyInAnyOrder(
                        "ft_topic_name_short_desc|topic|name,short_description",
                        "ft_topic_alias_alias|topic_alias|alias");
    }

    @Test
    void v2MigrationInsertsNoSeedDataIntoAnyTable() {
        for (String table : List.of("category", "topic", "topic_alias", "source",
                "property_definition", "topic_measurement")) {
            Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
            assertThat(count).as("row count in %s after Flyway migrate", table).isZero();
        }
    }
}
