package com.exoverse.topics.search.api.dto;

import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.ResearchStatus;
import org.jspecify.annotations.Nullable;

/**
 * Summary item returned by {@code GET /api/v1/topics/search} and by the topic list,
 * {@code GET /api/v1/topics} (M4 Explore page).
 *
 * <p>{@code hook} maps from {@code topic.short_description} (nullable when a topic has no short
 * description). {@code evidenceLabel} and {@code researchStatus} remain separate scientific
 * honesty axes (Blueprint v0.4 section 3.2). Hero media is omitted until the media API arrives.
 */
public record TopicSearchItemDto(
        String slug,
        String name,
        CategoryDto category,
        @Nullable String hook,
        EvidenceLabel evidenceLabel,
        ResearchStatus researchStatus) {
}
