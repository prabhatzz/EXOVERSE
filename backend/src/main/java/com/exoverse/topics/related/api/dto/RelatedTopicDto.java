package com.exoverse.topics.related.api.dto;

/**
 * One related topic as seen from the requested topic. {@code relationshipLabel} is already the
 * label for the viewed direction (the type's label for an outgoing edge, its inverse label for an
 * incoming one), so no direction field is needed.
 */
public record RelatedTopicDto(
        String slug,
        String name,
        String relationshipType,
        String relationshipLabel,
        String explanation,
        RelatedSourceDto source) {
}
