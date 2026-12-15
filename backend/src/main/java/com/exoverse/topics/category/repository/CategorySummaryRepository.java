package com.exoverse.topics.category.repository;

import com.exoverse.topics.category.api.dto.CategorySummaryDto;
import java.util.List;

/** Read-only persistence port over {@code category} and the published part of {@code topic}. */
public interface CategorySummaryRepository {

    /**
     * Every category with its number of PUBLISHED topics (zero included), ordered by
     * {@code display_order}, then name, then slug.
     */
    List<CategorySummaryDto> findAllWithPublishedTopicCounts();
}
