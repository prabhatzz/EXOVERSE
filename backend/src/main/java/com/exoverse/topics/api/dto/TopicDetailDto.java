package com.exoverse.topics.api.dto;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import com.exoverse.topics.domain.ResearchStatus;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Response of {@code GET /api/v1/topics/{slug}}. The evidence label and the research status are
 * separate fields. {@code hook} is the short description and {@code overview} the long one.
 * {@code experience} is the topic's one published experience, or an explicit {@code null}.
 */
public record TopicDetailDto(
        String slug,
        String name,
        CategoryDto category,
        EvidenceLabel evidenceLabel,
        ResearchStatus researchStatus,
        String researchStatusNote,
        String hook,
        String overview,
        List<KeyPropertyDto> keyProperties,
        List<DiscoveryEventDto> discoveryTimeline,
        List<SourceDto> sources,
        List<MediaDto> media,
        @Nullable ExperienceSummaryDto experience) {
}
