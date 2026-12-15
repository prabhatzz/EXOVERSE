package com.exoverse.topics.graph.api.dto;

/** One topic in a graph response. {@code category} is the category slug. No database id is exposed. */
public record GraphNodeDto(String slug, String name, String category) {
}
