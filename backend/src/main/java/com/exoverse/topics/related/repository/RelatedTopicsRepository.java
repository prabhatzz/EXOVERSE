package com.exoverse.topics.related.repository;

import com.exoverse.topics.related.api.dto.RelatedTopicDto;
import java.util.List;
import java.util.Optional;

/** Read-only persistence port for F3.3 over {@code topic_relationship}. */
public interface RelatedTopicsRepository {

    /** The id of the PUBLISHED topic with this slug, or empty (missing, draft or retired). */
    Optional<Long> findPublishedTopicId(String slug);

    /**
     * At most {@code limit} publicly visible relationships of the topic, in both directions,
     * ordered deterministically. A relationship is visible only when the other topic is PUBLISHED,
     * its source is VERIFIED, and the label for the viewed direction and the explanation are
     * non-blank.
     */
    List<RelatedTopicDto> findRelated(long topicId, int limit);
}
