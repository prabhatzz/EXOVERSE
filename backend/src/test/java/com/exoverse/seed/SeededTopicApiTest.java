package com.exoverse.seed;

import com.exoverse.support.MySqlTestDatabase;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * End to end: a synthetic bundle loaded by the seed loader into its own freshly migrated
 * database, then read back through the real HTTP API. It proves the loader writes rows the
 * existing read path understands. The data is synthetic and the database is private to this class.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SeededTopicApiTest {

    private static final DriverManagerDataSource DATABASE = seededDatabase();

    @LocalServerPort
    private int port;

    private static DriverManagerDataSource seededDatabase() {
        try {
            DriverManagerDataSource dataSource = (DriverManagerDataSource) MySqlTestDatabase.freshMigratedDataSource();
            Path directory = Files.createTempDirectory("synthetic-seed");
            SeedBundle bundle = SeedTestBundles.valid().read(directory);
            Path fixtures = SeedTestFixtures.write(directory.resolve("fixtures"));
            try (Connection connection = dataSource.getConnection()) {
                new SeedLoader(connection, fixtures).apply(bundle);
            }
            return dataSource;
        } catch (Exception e) {
            throw new IllegalStateException("Could not seed the synthetic database", e);
        }
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", DATABASE::getUrl);
        registry.add("spring.datasource.username", DATABASE::getUsername);
        registry.add("spring.datasource.password", DATABASE::getPassword);
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void theSeededTopicIsServedWithItsPrimariesCountsAndNoDatabaseIds() {
        client().get().uri("/api/v1/topics/synthetic-world").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.slug").isEqualTo("synthetic-world")
                .jsonPath("$.evidenceLabel").isEqualTo("OBSERVED")
                .jsonPath("$.id").doesNotExist()
                .jsonPath("$.keyProperties.length()").isEqualTo(2)
                .jsonPath("$.keyProperties[0].key").isEqualTo("synthetic_radius")
                .jsonPath("$.keyProperties[0].value").isEqualTo(777.25)
                .jsonPath("$.keyProperties[0].unit").isEqualTo("Earth radii")
                .jsonPath("$.keyProperties[0].uncertainty.plus").isEqualTo(0.125)
                .jsonPath("$.keyProperties[0].uncertainty.minus").isEqualTo(0.0625)
                .jsonPath("$.keyProperties[0].valueKind").isEqualTo("MEASURED")
                .jsonPath("$.keyProperties[0].evidenceLabel").isEqualTo("ESTABLISHED")
                .jsonPath("$.keyProperties[0].measurementCount").isEqualTo(2)
                .jsonPath("$.keyProperties[1].key").isEqualTo("synthetic_count")
                .jsonPath("$.keyProperties[1].value").isEqualTo(0)
                .jsonPath("$.keyProperties[1].measurementCount").isEqualTo(2)
                .jsonPath("$.sources.length()").isEqualTo(2)
                .jsonPath("$.discoveryTimeline.length()").isEqualTo(1);
    }

    @Test
    void anUnknownSlugIsStillNotFound() {
        client().get().uri("/api/v1/topics/synthetic-nothing").exchange().expectStatus().isNotFound();
    }
}
