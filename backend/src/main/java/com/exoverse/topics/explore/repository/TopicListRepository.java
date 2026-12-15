package com.exoverse.topics.explore.repository;

import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Read-only persistence port for the published topic list (M4 Explore page). */
public interface TopicListRepository {

    /**
     * One page of {@code PUBLISHED} topics ordered by name, then slug; in one category when
     * {@code categorySlug} is not null, otherwise across all categories.
     */
    List<TopicSearchItemDto> findPublishedPage(@Nullable String categorySlug, int size, long offset);

    /** Counts the topics {@link #findPublishedPage} pages through. */
    long countPublished(@Nullable String categorySlug);

    boolean categoryExists(String categorySlug);
}
