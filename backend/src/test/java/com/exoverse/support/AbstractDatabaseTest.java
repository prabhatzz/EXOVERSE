package com.exoverse.support;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

/**
 * Base for tests that need the real Spring context against MySQL 8.4 (Flyway migrates, and
 * {@code ddl-auto: validate} checks every entity against the schema). Each test runs in a
 * transaction that is rolled back, so tests insert their own rows through SQL and leave
 * nothing behind.
 */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@ActiveProfiles("test")
@Transactional
public abstract class AbstractDatabaseTest {

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        MySqlTestDatabase.registerSpringProperties(registry);
    }

    protected SchemaFixture db() {
        return SchemaFixture.on(jdbc);
    }

    /** Hibernate statistics, used to prove a query does not cause N+1 SQL statements. */
    protected Statistics statistics() {
        return entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    }
}
