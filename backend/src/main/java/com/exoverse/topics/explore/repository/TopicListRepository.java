package com.exoverse.topics.explore.repository;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Read-only persistence port for the published topic list (M4 Explore page). */
public interface TopicListRepository {

    /**
     * One page of {@code PUBLISHED} topics ordered by name, then slug; in one category when
     * {@code categorySlug} is not null, otherwise across all categories; and with that evidence label
     * when {@code evidence} is not null.
     */
    List<TopicSearchItemDto> findPublishedPage(@Nullable String categorySlug, @Nullable EvidenceLabel evidence,
            int size, long offset);

    /** Counts the topics {@link #findPublishedPage} pages through, with the same filters. */
    long countPublished(@Nullable String categorySlug, @Nullable EvidenceLabel evidence);

    boolean categoryExists(String categorySlug);
}
