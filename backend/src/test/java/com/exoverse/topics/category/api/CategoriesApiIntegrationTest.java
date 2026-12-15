package com.exoverse.topics.category.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.category.api.dto.CategoriesDto;
import com.exoverse.topics.category.api.dto.CategorySummaryDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Full-stack HTTP test for {@code GET /api/v1/categories} against Flyway-migrated MySQL 8.4. All rows
 * use the {@code it-categories-} prefix, are synthetic, and are deleted after each test. Other test
 * classes share this database, so assertions look only at this class's own rows.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class CategoriesApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        MySqlTestDatabase.registerSpringProperties(registry);
    }

    @BeforeEach
    void startClean() {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM category WHERE slug LIKE 'it-categories-%'",
                Integer.class)).isZero();
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM topic WHERE slug LIKE 'it-categories-%'");
        jdbc.update("DELETE FROM category WHERE slug LIKE 'it-categories-%'");
    }

    @Test
    void returnsEveryCategoryWithItsPublishedTopicCountInDisplayOrder() {
        SchemaFixture db = SchemaFixture.on(jdbc);
        long first = db.insert("category", "slug", "it-categories-first", "name", "IT first", "display_order", -20);
        db.insert("category", "slug", "it-categories-empty", "name", "IT empty", "display_order", -10);
        db.insert("topic", "slug", "it-categories-pub", "name", "IT published", "category_id", first,
                "evidence_label", "OBSERVED", "publication_status", "PUBLISHED");
        db.insert("topic", "slug", "it-categories-draft", "name", "IT draft", "category_id", first,
                "evidence_label", "OBSERVED", "publication_status", "DRAFT");

        CategoriesDto body = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build()
                .get().uri("/api/v1/categories").accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CategoriesDto.class)
                .returnResult().getResponseBody();

        assertThat(body).isNotNull();
        assertThat(body.items()).filteredOn(c -> c.slug().startsWith("it-categories-"))
                .containsExactly(
                        new CategorySummaryDto("it-categories-first", "IT first", 1),
                        new CategorySummaryDto("it-categories-empty", "IT empty", 0));
    }
}
