package com.exoverse.experiences.service;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;

/** Read-only use case behind {@code GET /api/v1/experiences/{slug}} (F3.6). */
public interface ExperienceService {

    /** @throws ExperienceNotFoundException when no PUBLISHED experience has this slug */
    ExperienceDetailDto getBySlug(String slug);
}
