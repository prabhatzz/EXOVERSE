package com.exoverse.experiences.repository;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import java.util.List;
import java.util.Optional;

/** Read-only persistence port over the {@code experience} table. */
public interface ExperienceRepository {

    /** The PUBLISHED experience with this slug, or empty (missing, draft or retired). One query. */
    Optional<ExperienceDetailDto> findPublishedBySlug(String slug);

    /**
     * Summaries of the PUBLISHED experiences linked to a topic, at most two. Two rows are enough to
     * tell "one" from "more than one"; the caller never needs the rest. One query.
     */
    List<ExperienceSummaryDto> findPublishedSummariesByTopicId(long topicId);
}
