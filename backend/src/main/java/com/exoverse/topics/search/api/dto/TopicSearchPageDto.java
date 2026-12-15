package com.exoverse.topics.search.api.dto;

import java.util.List;

/**
 * Page envelope for {@code GET /api/v1/topics/search} and {@code GET /api/v1/topics}, matching
 * Blueprint v0.3 section 7 ({@code items}, {@code page}, {@code size}, {@code totalItems},
 * {@code totalPages}).
 */
public record TopicSearchPageDto(
        List<TopicSearchItemDto> items,
        int page,
        int size,
        long totalItems,
        int totalPages) {
}
