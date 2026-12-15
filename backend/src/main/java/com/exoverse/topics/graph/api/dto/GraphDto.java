package com.exoverse.topics.graph.api.dto;

import java.util.List;

/**
 * Response of {@code GET /api/v1/graph/{slug}} (Blueprint v0.3 section 7). {@code center} is the
 * requested topic's slug; it is also the first node. {@code truncated} is true only when a visible
 * neighbour was left out because of the node limit.
 */
public record GraphDto(String center, List<GraphNodeDto> nodes, List<GraphEdgeDto> edges, boolean truncated) {
}
