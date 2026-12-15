package com.exoverse.topics.graph.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Read-only persistence port for the bounded knowledge graph over {@code topic_relationship}. */
public interface GraphRepository {

    /** The PUBLISHED topic with this slug, or empty (missing, draft or retired). */
    Optional<GraphRoot> findPublishedRoot(String slug);

    /**
     * Every visible relationship of the given topics, in both directions, in one query. A
     * relationship is visible from a topic only when the other topic is PUBLISHED, its source is
     * VERIFIED, its explanation is non-blank, and the label for that direction is non-blank (the
     * type's label outgoing, its inverse label incoming; symmetry is never inferred). Rows are
     * ordered by origin topic, then display priority ascending, neighbour name, neighbour slug,
     * type code, and outgoing before incoming.
     */
    List<GraphRelationship> findVisibleRelationships(Collection<Long> topicIds);
}
