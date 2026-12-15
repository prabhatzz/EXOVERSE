package com.exoverse.topics.graph.api.dto;

/**
 * One stored relationship between two topics of the response. {@code from} and {@code to} are the
 * stored direction (source topic to target topic), whichever end the traversal reached it from.
 * {@code type} is the relationship type code.
 */
public record GraphEdgeDto(String from, String to, String type, String explanation) {
}
