package com.exoverse.experiences.repository;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import java.util.Optional;

/** Read-only persistence port over the {@code experience} table. */
public interface ExperienceRepository {

    /** The PUBLISHED experience with this slug, or empty (missing, draft or retired). One query. */
    Optional<ExperienceDetailDto> findPublishedBySlug(String slug);
}
