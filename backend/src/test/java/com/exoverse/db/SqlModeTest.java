package com.exoverse.db;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.AbstractDatabaseTest;
import com.exoverse.support.SchemaFixture;
import org.junit.jupiter.api.Test;

/**
 * The schema's guarantees assume MySQL strict mode: without it an invalid ENUM value is stored
 * as an empty string (which passes an IS NOT NULL check) and a too-long value is truncated. Both
 * connections the tests use, and therefore the application's, must run in strict mode.
 */
class SqlModeTest extends AbstractDatabaseTest {

    private static boolean strict(String sqlMode) {
        return sqlMode.contains("STRICT_TRANS_TABLES") || sqlMode.contains("STRICT_ALL_TABLES");
    }

    @Test
    void theApplicationConnectionRunsInStrictMode() {
        String sqlMode = jdbc.queryForObject("SELECT @@SESSION.sql_mode", String.class);
        assertThat(strict(sqlMode)).as("sql_mode was %s", sqlMode).isTrue();
    }

    @Test
    void theSchemaTestConnectionRunsInStrictMode() {
        String sqlMode = SchemaFixture.migrated().jdbc.queryForObject("SELECT @@SESSION.sql_mode", String.class);
        assertThat(strict(sqlMode)).as("sql_mode was %s", sqlMode).isTrue();
    }
}
