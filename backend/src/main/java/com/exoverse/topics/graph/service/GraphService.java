package com.exoverse.topics.graph.service;

import com.exoverse.topics.graph.api.dto.GraphDto;

/**
 * Read-only use case behind {@code GET /api/v1/graph/{slug}} (FR-06, Blueprint v0.3 section 7): a
 * bounded piece of the knowledge graph around one PUBLISHED topic, never the whole graph.
 *
 * <p>Breadth-first: the root is level 0; only topics shallower than {@code depth} (1 or 2) are
 * expanded. At most {@code limit} nodes (1 to 25), root included. A relationship is returned only
 * when both of its topics are returned; edges keep their stored direction. A missing or
 * unpublished root is not found.
 */
public interface GraphService {

    GraphDto expand(String slug, int depth, int limit);
}
