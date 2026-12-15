package com.exoverse.topics.graph.repository;

/** The published topic a graph starts from. Internal: the id never leaves the service. */
public record GraphRoot(long id, String slug, String name, String categorySlug) {
}
