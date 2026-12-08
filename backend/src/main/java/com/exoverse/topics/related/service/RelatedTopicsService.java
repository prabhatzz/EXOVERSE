package com.exoverse.topics.related.service;

import com.exoverse.topics.related.api.dto.RelatedTopicsDto;

/**
 * Read-only use case behind {@code GET /api/v1/topics/{slug}/related} (F3.3).
 *
 * <p>Both relationship directions are returned, ordered by display priority ascending (lower number
 * first), then name, slug and type code. At most {@code limit} items (1 to 25) are returned; there
 * is no pagination and no graph traversal. A missing or unpublished source topic is not found.
 */
public interface RelatedTopicsService {

    RelatedTopicsDto findRelated(String slug, int limit);
}
