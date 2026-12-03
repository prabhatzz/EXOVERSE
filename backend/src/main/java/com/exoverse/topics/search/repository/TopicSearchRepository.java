package com.exoverse.topics.search.repository;

import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import java.util.List;

/**
 * Read-only persistence port for F3.2 topic search over {@code topic} and {@code topic_alias}.
 */
public interface TopicSearchRepository {

    /**
     * Returns one page of distinct {@code PUBLISHED} topics matching {@code query} (exact name/alias
     * or {@code NATURAL LANGUAGE MODE} FULLTEXT) or {@code escapedLikePrefix} (escaped {@code LIKE}
     * prefix with {@code '!'} as the escape character), ordered deterministically.
     */
    List<TopicSearchItemDto> findPage(String query, String escapedLikePrefix, int size, long offset);

    /**
     * Counts distinct {@code PUBLISHED} topics matching the same predicates as {@link #findPage}.
     */
    long countMatching(String query, String escapedLikePrefix);
}
