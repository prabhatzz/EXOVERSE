package com.exoverse.topics.explore.service;

import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import org.jspecify.annotations.Nullable;

/**
 * Read-only use case behind {@code GET /api/v1/topics} (M4 Explore page).
 *
 * <ul>
 *   <li>Only {@code PUBLISHED} topics are listed; {@code DRAFT} and {@code RETIRED} topics never appear.
 *   <li>Order: {@code name ASC}, then {@code slug ASC}, so pages are deterministic.
 *   <li>{@code categorySlug} is optional. An unknown category is a 404
 *       ({@link CategoryNotFoundException}); a known category without published topics is an empty page.
 *   <li>{@code page >= 0}; {@code size} in 1..50, as for search. A page past the end is an empty page.
 * </ul>
 */
public interface TopicListService {

    TopicSearchPageDto list(@Nullable String categorySlug, int page, int size);
}
