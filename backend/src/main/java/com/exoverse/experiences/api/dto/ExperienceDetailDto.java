package com.exoverse.experiences.api.dto;

import com.exoverse.common.domain.EvidenceLabel;
import org.jspecify.annotations.Nullable;

/**
 * Public metadata of one PUBLISHED experience, returned by {@code GET /api/v1/experiences/{slug}}.
 *
 * <p>{@code experienceType} is the stored text of {@code experience.experience_type}. The schema
 * keeps it as free text (no vocabulary yet), so it is not mapped to an enum here. The internal id,
 * {@code config}, publication status, linked topics and media are deliberately not exposed.
 */
public record ExperienceDetailDto(
        String slug,
        String title,
        String experienceType,
        EvidenceLabel evidenceLabel,
        @Nullable String description) {
}
