package com.exoverse.topics.related.api.dto;

import java.util.List;

/** Response envelope of {@code GET /api/v1/topics/{slug}/related}. Bounded, never paginated. */
public record RelatedTopicsDto(List<RelatedTopicDto> items) {
}
