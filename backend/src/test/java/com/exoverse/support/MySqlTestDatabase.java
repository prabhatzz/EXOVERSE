package com.exoverse.support;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.mysql.MySQLContainer;

/**
 * One MySQL 8.4 container shared by every test class in the JVM (started once, removed by Ryuk).
 *
 * <p>Schema tests get their own freshly migrated database inside that container, so they can
 * insert and delete rows without affecting each other or the Spring application context.
 */
public final class MySqlTestDatabase {

    private static final String PASSWORD = "exoverse_test_password";

    private static final MySQLContainer CONTAINER = new MySQLContainer("mysql:8.4")
            .withDatabaseName("exoverse")
            .withUsername("exoverse")
            .withPassword(PASSWORD)
            // Same server settings as infrastructure/docker/docker-compose.yml
            .withCommand(
                    "--character-set-server=utf8mb4",
                    "--collation-server=utf8mb4_0900_ai_ci",
                    "--default-time-zone=+00:00");

    static {
        CONTAINER.start();
    }

    private MySqlTestDatabase() {
    }

    private static String url(String database) {
        return "jdbc:mysql://" + CONTAINER.getHost() + ":" + CONTAINER.getMappedPort(3306) + "/" + database
                + "?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true";
    }

    /**
     * Points a Spring application context at the container's default {@code exoverse} database.
     * Flyway migrates it when the context starts, exactly as in the real application.
     */
    public static void registerSpringProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> url("exoverse"));
        registry.add("spring.datasource.username", () -> "exoverse");
        registry.add("spring.datasource.password", () -> PASSWORD);
    }

    /**
     * Creates a new empty database, applies every Flyway migration from {@code db/migration},
     * and returns a DataSource for it. The container's root password equals the configured
     * password, which lets us create databases without touching the application's own schema.
     */
    public static DataSource freshMigratedDataSource() {
        String database = "t_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        try (Connection connection = DriverManager.getConnection(url(""), "root", PASSWORD);
                Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE " + database
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not create test database " + database, e);
        }
        DataSource dataSource = new DriverManagerDataSource(url(database), "root", PASSWORD);
        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate();
        return dataSource;
    }
}
