package com.exoverse.experiences.repository;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * MySQL 8.4 implementation of {@link ExperienceRepository}: one parameterized query that selects
 * only the response columns. The lookup uses the unique index {@code uk_experience_slug}; no index
 * is added.
 */
@Repository
public class JdbcExperienceRepository implements ExperienceRepository {

    public static final String PUBLISHED_BY_SLUG_SQL = """
            SELECT e.slug,
                   e.title,
                   e.experience_type,
                   e.evidence_label,
                   e.description
            FROM experience e
            WHERE e.slug = :slug
              AND e.publication_status = 'PUBLISHED'
            """;

    /**
     * Reads {@code experience_topic} by {@code topic_id}, which the foreign-key index
     * {@code fk_exp_topic_topic} serves. {@code LIMIT 2}: see the repository interface.
     */
    public static final String PUBLISHED_SUMMARIES_BY_TOPIC_SQL = """
            SELECT e.slug,
                   e.title,
                   e.experience_type
            FROM experience_topic et
            JOIN experience e ON e.id = et.experience_id
            WHERE et.topic_id = :topicId
              AND e.publication_status = 'PUBLISHED'
            LIMIT 2
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcExperienceRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<ExperienceDetailDto> findPublishedBySlug(String slug) {
        return jdbc.query(PUBLISHED_BY_SLUG_SQL, new MapSqlParameterSource("slug", slug),
                JdbcExperienceRepository::mapRow).stream().findFirst();
    }

    private static ExperienceDetailDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new ExperienceDetailDto(
                rs.getString("slug"),
                rs.getString("title"),
                rs.getString("experience_type"),
                EvidenceLabel.valueOf(rs.getString("evidence_label")),
                rs.getString("description"));
    }

    @Override
    public List<ExperienceSummaryDto> findPublishedSummariesByTopicId(long topicId) {
        return jdbc.query(PUBLISHED_SUMMARIES_BY_TOPIC_SQL, new MapSqlParameterSource("topicId", topicId),
                (rs, rowNum) -> new ExperienceSummaryDto(
                        rs.getString("slug"), rs.getString("title"), rs.getString("experience_type")));
    }
}
