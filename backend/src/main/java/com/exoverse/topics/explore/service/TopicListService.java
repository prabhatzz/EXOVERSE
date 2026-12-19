package com.exoverse.topics.explore.service;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import org.jspecify.annotations.Nullable;

/**
 * Read-only use case behind {@code GET /api/v1/topics} (M4 Explore page).
 *
 * <ul>
 *   <li>Only {@code PUBLISHED} topics are listed; {@code DRAFT} and {@code RETIRED} topics never appear.
 *   <li>Order: {@code name ASC}, then {@code slug ASC}, so pages are deterministic.
 *   <li>{@code categorySlug} is optional. An unknown category is a 400 validation failure
 *       ({@link com.exoverse.common.exception.InvalidRequestParameterException} on {@code category},
 *       Blueprint v0.3 section 7); a known category without published topics is an empty page.
 *   <li>{@code evidence} is optional: only topics with that evidence label. It combines with the
 *       category, and the total counts the same filtered set.
 *   <li>{@code page >= 0}; {@code size} in 1..50, as for search. A page past the end is an empty page.
 * </ul>
 */
public interface TopicListService {

    TopicSearchPageDto list(@Nullable String categorySlug, @Nullable EvidenceLabel evidence, int page, int size);
}
