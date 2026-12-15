package com.exoverse.topics.graph.service;

import com.exoverse.topics.graph.api.dto.GraphDto;
import com.exoverse.topics.graph.api.dto.GraphEdgeDto;
import com.exoverse.topics.graph.api.dto.GraphNodeDto;
import com.exoverse.topics.graph.repository.GraphRelationship;
import com.exoverse.topics.graph.repository.GraphRepository;
import com.exoverse.topics.graph.repository.GraphRoot;
import com.exoverse.topics.service.TopicNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GraphServiceImpl implements GraphService {

    public static final int DEFAULT_DEPTH = 1;
    public static final int MAX_DEPTH = 2;
    public static final int DEFAULT_LIMIT = 25;
    public static final int MAX_LIMIT = 25;

    private final GraphRepository repository;

    public GraphServiceImpl(GraphRepository repository) {
        this.repository = repository;
    }

    /**
     * Breadth-first expansion, one repository query per level. Read-only so every level sees one
     * consistent snapshot.
     *
     * <p>{@code nodes} is both the result and the visited set, keyed by topic id in discovery order,
     * so a topic is added once and cycles end. A frontier is expanded in BFS order and each topic's
     * relationships keep the repository's order, so the result is deterministic. A relationship
     * reached from both of its ends is kept once (by its stored row).
     */
    @Override
    @Transactional(readOnly = true)
    public GraphDto expand(String slug, int depth, int limit) {
        if (depth < 1 || depth > MAX_DEPTH) {
            throw new IllegalArgumentException("depth must be between 1 and " + MAX_DEPTH);
        }
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new IllegalArgumentException("limit must be between 1 and " + MAX_LIMIT);
        }
        GraphRoot root = repository.findPublishedRoot(slug).orElseThrow(() -> new TopicNotFoundException(slug));

        Map<Long, GraphNodeDto> nodes = new LinkedHashMap<>();
        nodes.put(root.id(), new GraphNodeDto(root.slug(), root.name(), root.categorySlug()));
        List<GraphEdgeDto> edges = new ArrayList<>();
        Set<Long> seenRelationships = new HashSet<>();
        boolean truncated = false;

        List<Long> frontier = List.of(root.id());
        for (int level = 0; level < depth && !frontier.isEmpty(); level++) {
            Map<Long, List<GraphRelationship>> byOrigin = repository.findVisibleRelationships(frontier).stream()
                    .collect(Collectors.groupingBy(GraphRelationship::originTopicId, LinkedHashMap::new,
                            Collectors.toList()));
            List<Long> next = new ArrayList<>();
            for (long origin : frontier) {
                String originSlug = nodes.get(origin).slug();
                for (GraphRelationship relationship : byOrigin.getOrDefault(origin, List.of())) {
                    long neighbour = relationship.neighbourTopicId();
                    if (!nodes.containsKey(neighbour)) {
                        if (nodes.size() >= limit) {
                            truncated = true; // a visible neighbour left out by the node limit
                            continue;
                        }
                        nodes.put(neighbour, new GraphNodeDto(relationship.neighbourSlug(),
                                relationship.neighbourName(), relationship.neighbourCategorySlug()));
                        next.add(neighbour);
                    }
                    if (seenRelationships.add(relationship.relationshipId())) {
                        edges.add(edge(originSlug, relationship));
                    }
                }
            }
            frontier = next;
        }
        return new GraphDto(root.slug(), List.copyOf(nodes.values()), List.copyOf(edges), truncated);
    }

    /** The stored direction, whichever end the traversal came from. */
    private static GraphEdgeDto edge(String originSlug, GraphRelationship relationship) {
        String from = relationship.outgoing() ? originSlug : relationship.neighbourSlug();
        String to = relationship.outgoing() ? relationship.neighbourSlug() : originSlug;
        return new GraphEdgeDto(from, to, relationship.typeCode(), relationship.explanation());
    }
}
