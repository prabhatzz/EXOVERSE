package com.exoverse.experiences.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.common.domain.EvidenceLabel;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

/**
 * Verifies the experience lookup against real MySQL 8.4 (a private Flyway-migrated database).
 * Everything runs on one connection so MySQL's per-session {@code Com_select} counter can prove
 * the lookup is a single statement. All data is synthetic.
 */
class JdbcExperienceRepositoryTest {

    private static SingleConnectionDataSource dataSource;
    private static JdbcTemplate jdbc;
    private static SchemaFixture db;
    private static JdbcExperienceRepository repository;

    @BeforeAll
    static void migrateOnce() throws SQLException {
        dataSource = new SingleConnectionDataSource(
                MySqlTestDatabase.freshMigratedDataSource().getConnection(), true);
        jdbc = new JdbcTemplate(dataSource);
        db = SchemaFixture.on(jdbc);
        repository = new JdbcExperienceRepository(new NamedParameterJdbcTemplate(jdbc));
    }

    @AfterAll
    static void closeConnection() {
        dataSource.destroy();
    }

    @BeforeEach
    void resetTable() {
        jdbc.update("DELETE FROM experience");
    }

    private void experience(String slug, String status, String description) {
        db.insert("experience", "slug", slug, "title", "Title " + slug, "experience_type", "SYNTHETIC_TYPE",
                "evidence_label", "THEORETICAL", "description", description,
                "config", "{\"synthetic\": true}", "publication_status", status);
    }

    private long selectCount() {
        return jdbc.queryForObject("SHOW SESSION STATUS LIKE 'Com_select'", (rs, n) -> rs.getLong("Value"));
    }

    @Test
    void returnsAPublishedExperienceWithOnlyTheContractColumns() {
        experience("syn-published", "PUBLISHED", "Synthetic description.");

        assertThat(repository.findPublishedBySlug("syn-published")).contains(new ExperienceDetailDto(
                "syn-published", "Title syn-published", "SYNTHETIC_TYPE", EvidenceLabel.THEORETICAL,
                "Synthetic description."));
    }

    @Test
    void aNullDescriptionStaysNull() {
        experience("syn-no-description", "PUBLISHED", null);

        assertThat(repository.findPublishedBySlug("syn-no-description"))
                .get().extracting(ExperienceDetailDto::description).isNull();
    }

    @Test
    void draftRetiredAndUnknownSlugsAreNotFound() {
        experience("syn-draft", "DRAFT", null);
        experience("syn-retired", "RETIRED", null);

        assertThat(repository.findPublishedBySlug("syn-draft")).isEmpty();
        assertThat(repository.findPublishedBySlug("syn-retired")).isEmpty();
        assertThat(repository.findPublishedBySlug("syn-unknown")).isEmpty();
    }

    @Test
    void theLookupIsExactlyOneSelectStatement() {
        experience("syn-published", "PUBLISHED", null);

        long before = selectCount();
        assertThat(repository.findPublishedBySlug("syn-published")).isPresent();
        long after = selectCount();

        assertThat(after - before).isEqualTo(1);
    }
}
