package com.exoverse.experiences.service;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import java.util.Optional;

/** Read-only use case behind {@code GET /api/v1/experiences/{slug}} (F3.6). */
public interface ExperienceService {

    /** @throws ExperienceNotFoundException when no PUBLISHED experience has this slug */
    ExperienceDetailDto getBySlug(String slug);

    /**
     * The summary of the one PUBLISHED experience linked to the topic, or empty when there is none
     * (no link, DRAFT or RETIRED). The caller is the Topics module, which passes the id of a topic it
     * has already found. The "at most one published per topic" rule is not enforced by the schema;
     * the Slice 3 seed loader must enforce it on import.
     *
     * @throws MultiplePublishedExperiencesException when more than one is published for the topic
     */
    Optional<ExperienceSummaryDto> findPublishedSummaryByTopicId(long topicId);
}
