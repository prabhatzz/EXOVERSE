package com.exoverse.experiences.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import java.util.List;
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
 * Full-stack HTTP tests for {@code GET /api/v1/experiences/{slug}} against Flyway-migrated MySQL
 * 8.4. All rows use the {@code it-experience-} prefix, are synthetic, and are deleted after each test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ExperienceApiIntegrationTest {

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
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM experience WHERE slug LIKE 'it-experience-%'", Integer.class)).isZero();
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM experience WHERE slug LIKE 'it-experience-%'");
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    private void experience(String slug, String status) {
        SchemaFixture.on(jdbc).insert("experience", "slug", slug, "title", "Synthetic " + slug,
                "experience_type", "SYNTHETIC_TYPE", "evidence_label", "SPECULATIVE",
                "description", "Synthetic description.", "config", "{\"synthetic\": true}",
                "publication_status", status);
    }

    @Test
    void returnsAPublishedExperience() {
        experience("it-experience-published", "PUBLISHED");

        client().get().uri("/api/v1/experiences/it-experience-published")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.slug").isEqualTo("it-experience-published")
                .jsonPath("$.title").isEqualTo("Synthetic it-experience-published")
                .jsonPath("$.experienceType").isEqualTo("SYNTHETIC_TYPE")
                .jsonPath("$.evidenceLabel").isEqualTo("SPECULATIVE")
                .jsonPath("$.description").isEqualTo("Synthetic description.")
                .jsonPath("$.id").doesNotExist()
                .jsonPath("$.config").doesNotExist()
                .jsonPath("$.publicationStatus").doesNotExist();
    }

    @Test
    void unknownDraftAndRetiredExperiencesReturnTheExperienceNotFoundProblem() {
        experience("it-experience-draft", "DRAFT");
        experience("it-experience-retired", "RETIRED");

        for (String slug : List.of("it-experience-unknown", "it-experience-draft", "it-experience-retired")) {
            client().get().uri("/api/v1/experiences/" + slug)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                    .expectBody()
                    .jsonPath("$.type").isEqualTo("urn:exoverse:error:experience-not-found")
                    .jsonPath("$.code").isEqualTo("EXPERIENCE_NOT_FOUND");
        }
    }

    @Test
    void anInvalidSlugReturnsTheValidationProblem() {
        client().get().uri("/api/v1/experiences/Not_A_Slug")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.type").isEqualTo("urn:exoverse:error:validation-failed");
    }
}
