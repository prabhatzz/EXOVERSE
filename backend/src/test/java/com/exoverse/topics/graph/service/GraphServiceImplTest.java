package com.exoverse.topics.graph.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.exoverse.topics.graph.api.dto.GraphDto;
import com.exoverse.topics.graph.api.dto.GraphEdgeDto;
import com.exoverse.topics.graph.api.dto.GraphNodeDto;
import com.exoverse.topics.graph.repository.GraphRelationship;
import com.exoverse.topics.graph.repository.GraphRepository;
import com.exoverse.topics.graph.repository.GraphRoot;
import com.exoverse.topics.service.TopicNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * BFS behaviour of {@link GraphServiceImpl} with a mocked repository. Topic {@code n} has the id
 * {@code n} and the slug {@code syn-n}; all data is synthetic.
 */
@ExtendWith(MockitoExtension.class)
class GraphServiceImplTest {

    private static final long ROOT = 1;

    @Mock
    private GraphRepository repository;

    private GraphServiceImpl service() {
        return new GraphServiceImpl(repository);
    }

    private void rootExists() {
        when(repository.findPublishedRoot("syn-1")).thenReturn(Optional.of(new GraphRoot(ROOT, "syn-1", "Topic 1", "syn-cat")));
    }

    /** A relationship seen from {@code origin}; {@code outgoing} means origin is the stored source. */
    private static GraphRelationship rel(long id, long origin, long neighbour, boolean outgoing) {
        return rel(id, origin, neighbour, outgoing, "SYN_TYPE");
    }

    private static GraphRelationship rel(long id, long origin, long neighbour, boolean outgoing, String type) {
        return new GraphRelationship(id, origin, neighbour, "syn-" + neighbour, "Topic " + neighbour, "syn-cat",
                type, "Explanation " + id + ".", outgoing);
    }

    private static List<String> nodeSlugs(GraphDto graph) {
        return graph.nodes().stream().map(GraphNodeDto::slug).toList();
    }

    private static List<String> edgeKeys(GraphDto graph) {
        return graph.edges().stream().map(e -> e.from() + ">" + e.to() + ":" + e.type()).toList();
    }

    // ---- bounds and not found -----------------------------------------------------------------

    @Test
    void theApprovedBoundsAreDepthOneToTwoAndLimitOneToTwentyFive() {
        assertThat(GraphServiceImpl.DEFAULT_DEPTH).isEqualTo(1);
        assertThat(GraphServiceImpl.MAX_DEPTH).isEqualTo(2);
        assertThat(GraphServiceImpl.DEFAULT_LIMIT).isEqualTo(25);
        assertThat(GraphServiceImpl.MAX_LIMIT).isEqualTo(25);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3, Integer.MAX_VALUE})
    void anOutOfBoundsDepthIsRejectedBeforeAnyQuery(int depth) {
        assertThatThrownBy(() -> service().expand("syn-1", depth, 25))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("depth must be between 1 and 2");
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 26, Integer.MAX_VALUE})
    void anOutOfBoundsLimitIsRejectedBeforeAnyQuery(int limit) {
        assertThatThrownBy(() -> service().expand("syn-1", 1, limit))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("limit must be between 1 and 25");
        verifyNoInteractions(repository);
    }

    @Test
    void aMissingOrUnpublishedRootIsNotFoundAndNothingElseIsQueried() {
        when(repository.findPublishedRoot("syn-missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().expand("syn-missing", 2, 25))
                .isInstanceOf(TopicNotFoundException.class)
                .hasMessageContaining("syn-missing");
        verify(repository).findPublishedRoot("syn-missing");
        verifyNoMoreInteractions(repository);
    }

    // ---- traversal ----------------------------------------------------------------------------

    @Test
    void aTopicWithNoVisibleRelationshipsGivesTheRootAloneAndNoEdges() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of());

        GraphDto graph = service().expand("syn-1", 2, 25);

        assertThat(graph).isEqualTo(new GraphDto("syn-1",
                List.of(new GraphNodeDto("syn-1", "Topic 1", "syn-cat")), List.of(), false));
        verify(repository).findVisibleRelationships(List.of(ROOT)); // nothing to expand at level 1
    }

    @Test
    void depthOneReturnsTheRootAndItsNeighboursWithStoredEdgeDirections() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(10, ROOT, 2, true),    // stored 1 -> 2
                rel(11, ROOT, 3, false))); // stored 3 -> 1, reached from 1

        GraphDto graph = service().expand("syn-1", 1, 25);

        assertThat(graph.center()).isEqualTo("syn-1");
        assertThat(graph.nodes()).containsExactly(
                new GraphNodeDto("syn-1", "Topic 1", "syn-cat"),
                new GraphNodeDto("syn-2", "Topic 2", "syn-cat"),
                new GraphNodeDto("syn-3", "Topic 3", "syn-cat"));
        assertThat(graph.edges()).containsExactly(
                new GraphEdgeDto("syn-1", "syn-2", "SYN_TYPE", "Explanation 10."),
                new GraphEdgeDto("syn-3", "syn-1", "SYN_TYPE", "Explanation 11."));
        assertThat(graph.truncated()).isFalse();
        // depth 1 expands only the root: one relationship query, never a second level
        verify(repository).findPublishedRoot("syn-1");
        verify(repository).findVisibleRelationships(List.of(ROOT));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void depthTwoExpandsTheWholeFirstLevelInOneBatchedQuery() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(10, ROOT, 2, true), rel(11, ROOT, 3, true)));
        when(repository.findVisibleRelationships(List.of(2L, 3L))).thenReturn(List.of(
                rel(10, 2, ROOT, false), rel(20, 2, 4, true),
                rel(11, 3, ROOT, false), rel(30, 3, 5, false)));

        GraphDto graph = service().expand("syn-1", 2, 25);

        assertThat(nodeSlugs(graph)).containsExactly("syn-1", "syn-2", "syn-3", "syn-4", "syn-5");
        assertThat(edgeKeys(graph)).containsExactly(
                "syn-1>syn-2:SYN_TYPE", "syn-1>syn-3:SYN_TYPE", "syn-2>syn-4:SYN_TYPE", "syn-5>syn-3:SYN_TYPE");
        InOrder order = inOrder(repository);
        order.verify(repository).findPublishedRoot("syn-1");
        order.verify(repository).findVisibleRelationships(List.of(ROOT));
        order.verify(repository).findVisibleRelationships(List.of(2L, 3L));
        verifyNoMoreInteractions(repository); // level 2 topics are never expanded
    }

    @Test
    void depthTwoStopsWhenTheFirstLevelIsEmpty() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of());

        service().expand("syn-1", 2, 25);

        verify(repository).findPublishedRoot("syn-1");
        verify(repository).findVisibleRelationships(List.of(ROOT));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void aCycleAddsEachTopicOnceAndEachStoredRelationshipOnce() {
        // stored triangle: 1 -> 2, 2 -> 3, 3 -> 1
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(12, ROOT, 2, true), rel(31, ROOT, 3, false)));
        when(repository.findVisibleRelationships(List.of(2L, 3L))).thenReturn(List.of(
                rel(12, 2, ROOT, false), rel(23, 2, 3, true),
                rel(31, 3, ROOT, true), rel(23, 3, 2, false)));

        GraphDto graph = service().expand("syn-1", 2, 25);

        assertThat(nodeSlugs(graph)).containsExactly("syn-1", "syn-2", "syn-3");
        assertThat(edgeKeys(graph)).containsExactly(
                "syn-1>syn-2:SYN_TYPE", "syn-3>syn-1:SYN_TYPE", "syn-2>syn-3:SYN_TYPE");
    }

    @Test
    void aTopicReachedFromTwoTopicsIsAddedOnceButBothRelationshipsAreKept() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(12, ROOT, 2, true), rel(13, ROOT, 3, true)));
        when(repository.findVisibleRelationships(List.of(2L, 3L))).thenReturn(List.of(
                rel(24, 2, 4, true), rel(34, 3, 4, true)));

        GraphDto graph = service().expand("syn-1", 2, 25);

        assertThat(nodeSlugs(graph)).containsExactly("syn-1", "syn-2", "syn-3", "syn-4");
        assertThat(edgeKeys(graph)).containsExactly("syn-1>syn-2:SYN_TYPE", "syn-1>syn-3:SYN_TYPE",
                "syn-2>syn-4:SYN_TYPE", "syn-3>syn-4:SYN_TYPE");
    }

    @Test
    void differentRelationshipsBetweenTheSameTopicsAreSeparateEdges() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(10, ROOT, 2, true, "SYN_A"),
                rel(11, ROOT, 2, true, "SYN_B"),
                rel(12, ROOT, 2, false, "SYN_A"))); // stored 2 -> 1 with the same type

        GraphDto graph = service().expand("syn-1", 1, 25);

        assertThat(nodeSlugs(graph)).containsExactly("syn-1", "syn-2");
        assertThat(edgeKeys(graph)).containsExactly("syn-1>syn-2:SYN_A", "syn-1>syn-2:SYN_B", "syn-2>syn-1:SYN_A");
    }

    // ---- node limit and truncation ------------------------------------------------------------

    @Test
    void theRootCountsTowardsTheLimit() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(10, ROOT, 2, true), rel(11, ROOT, 3, true)));

        GraphDto limitOne = service().expand("syn-1", 1, 1);
        assertThat(nodeSlugs(limitOne)).containsExactly("syn-1");
        assertThat(limitOne.edges()).isEmpty(); // an edge needs both ends in the response
        assertThat(limitOne.truncated()).isTrue();

        GraphDto limitTwo = service().expand("syn-1", 1, 2);
        assertThat(nodeSlugs(limitTwo)).containsExactly("syn-1", "syn-2");
        assertThat(edgeKeys(limitTwo)).containsExactly("syn-1>syn-2:SYN_TYPE");
        assertThat(limitTwo.truncated()).isTrue();
    }

    @Test
    void reachingTheLimitExactlyIsNotTruncation() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(10, ROOT, 2, true), rel(11, ROOT, 3, true)));

        GraphDto graph = service().expand("syn-1", 1, 3);

        assertThat(nodeSlugs(graph)).containsExactly("syn-1", "syn-2", "syn-3");
        assertThat(graph.truncated()).isFalse();
    }

    @Test
    void atTheLimitRelationshipsBetweenIncludedTopicsAreStillReturned() {
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(12, ROOT, 2, true), rel(13, ROOT, 3, true)));
        when(repository.findVisibleRelationships(List.of(2L, 3L))).thenReturn(List.of(
                rel(24, 2, 4, true),   // 4 does not fit
                rel(23, 2, 3, true),   // both ends included
                rel(23, 3, 2, false)));

        GraphDto graph = service().expand("syn-1", 2, 3);

        assertThat(nodeSlugs(graph)).containsExactly("syn-1", "syn-2", "syn-3");
        assertThat(edgeKeys(graph)).containsExactly("syn-1>syn-2:SYN_TYPE", "syn-1>syn-3:SYN_TYPE",
                "syn-2>syn-3:SYN_TYPE");
        assertThat(graph.truncated()).isTrue();
    }

    @Test
    void depthLimitsAreNotTruncation() {
        // Topic 2 has further neighbours, but depth 1 never asks for them.
        rootExists();
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(rel(12, ROOT, 2, true)));

        assertThat(service().expand("syn-1", 1, 25).truncated()).isFalse();
    }

    // ---- ordering -----------------------------------------------------------------------------

    @Test
    void theFrontierIsExpandedInDiscoveryOrderNotInRepositoryRowOrder() {
        rootExists();
        // the root reaches 5 before 3, so 5's neighbours come first even though rows are ordered by id
        when(repository.findVisibleRelationships(List.of(ROOT))).thenReturn(List.of(
                rel(15, ROOT, 5, true), rel(13, ROOT, 3, true)));
        when(repository.findVisibleRelationships(List.of(5L, 3L))).thenReturn(List.of(
                rel(37, 3, 7, true), rel(36, 3, 6, true),
                rel(59, 5, 9, true), rel(58, 5, 8, true)));

        GraphDto graph = service().expand("syn-1", 2, 25);

        assertThat(nodeSlugs(graph)).containsExactly("syn-1", "syn-5", "syn-3", "syn-9", "syn-8", "syn-7", "syn-6");
        assertThat(service().expand("syn-1", 2, 25)).isEqualTo(graph); // repeatable
    }
}
