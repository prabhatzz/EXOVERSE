package com.exoverse.topics.graph.repository;

/**
 * One visible relationship as seen from {@code originTopicId}, the topic being expanded. Internal:
 * the ids never leave the service.
 *
 * @param relationshipId the stored row's id, so a relationship reached from both ends is kept once
 * @param outgoing true when the origin is the stored source topic, false when it is the target
 */
public record GraphRelationship(
        long relationshipId,
        long originTopicId,
        long neighbourTopicId,
        String neighbourSlug,
        String neighbourName,
        String neighbourCategorySlug,
        String typeCode,
        String explanation,
        boolean outgoing) {
}
