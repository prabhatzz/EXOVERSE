package com.exoverse.topics.graph.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Verifies the graph SQL against real MySQL 8.4 (a private Flyway-migrated database): the root
 * lookup, both directions in one batched query, every visibility filter of the related-topics
 * query, and the ordering. All data is synthetic.
 */
class JdbcGraphRepositoryTest {

    private static final Logger log = LoggerFactory.getLogger(JdbcGraphRepositoryTest.class);

    private static JdbcTemplate jdbc;
    private static NamedParameterJdbcTemplate namedJdbc;
    private static SchemaFixture db;
    private static JdbcGraphRepository repository;

    private long categoryId;
    private long verifiedSource;
    private long type;

    @BeforeAll
    static void migrateOnce() {
        DataSource dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        namedJdbc = new NamedParameterJdbcTemplate(jdbc);
        db = SchemaFixture.on(jdbc);
        repository = new JdbcGraphRepository(namedJdbc);
    }

    @BeforeEach
    void resetTables() {
        jdbc.update("DELETE FROM topic_relationship");
        jdbc.update("DELETE FROM relationship_type");
        jdbc.update("DELETE FROM source");
        jdbc.update("DELETE FROM topic");
        jdbc.update("DELETE FROM category");
        categoryId = db.insert("category", "slug", "syn-category", "name", "Synthetic category");
        verifiedSource = source("10.9999/syn.verified", "VERIFIED");
        type = type("SYN_ORBITS", "synthetic forward", "synthetic inverse");
    }

    // ---- helpers ------------------------------------------------------------------------------

    private long topic(String slug, String name, String status) {
        return db.insert("topic", "slug", slug, "name", name, "category_id", categoryId,
                "evidence_label", "OBSERVED", "publication_status", status);
    }

    private long published(String slug, String name) {
        return topic(slug, name, "PUBLISHED");
    }

    private long source(String doi, String verification) {
        return db.insert("source", "reference_label", "Synthetic " + doi, "title", "Synthetic title " + doi,
                "source_type", "JOURNAL_ARTICLE", "doi", doi, "verification_status", verification);
    }

    private long type(String code, String label, String inverse) {
        return db.insert("relationship_type", "code", code, "label", label, "inverse_label", inverse);
    }

    private long edge(long from, long to, long typeId, String explanation, int priority, Long sourceId) {
        return db.insert("topic_relationship", "source_topic_id", from, "target_topic_id", to,
                "relationship_type_id", typeId, "explanation", explanation, "source_id", sourceId,
                "display_priority", priority);
    }

    private long edge(long from, long to, int priority) {
        return edge(from, to, type, "Synthetic explanation.", priority, verifiedSource);
    }

    private static List<String> neighbours(List<GraphRelationship> rows) {
        return rows.stream().map(GraphRelationship::neighbourSlug).toList();
    }

    // ---- root ---------------------------------------------------------------------------------

    @Test
    void findsOnlyPublishedRootsWithTheirCategorySlug() {
        long a = published("syn-a", "A");
        topic("syn-draft", "Draft", "DRAFT");
        topic("syn-retired", "Retired", "RETIRED");

        assertThat(repository.findPublishedRoot("syn-a")).contains(new GraphRoot(a, "syn-a", "A", "syn-category"));
        assertThat(repository.findPublishedRoot("syn-draft")).isEmpty();
        assertThat(repository.findPublishedRoot("syn-retired")).isEmpty();
        assertThat(repository.findPublishedRoot("syn-unknown")).isEmpty();
    }

    // ---- directions and mapping ---------------------------------------------------------------

    @Test
    void returnsBothDirectionsWithOriginDirectionAndNeighbourFields() {
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        long c = published("syn-c", "C");
        long ab = edge(a, b, 1); // outgoing for a
        long ca = edge(c, a, 2); // incoming for a

        List<GraphRelationship> rows = repository.findVisibleRelationships(List.of(a));

        assertThat(rows).containsExactly(
                new GraphRelationship(ab, a, b, "syn-b", "B", "syn-category", "SYN_ORBITS",
                        "Synthetic explanation.", true),
                new GraphRelationship(ca, a, c, "syn-c", "C", "syn-category", "SYN_ORBITS",
                        "Synthetic explanation.", false));
    }

    @Test
    void anEmptyFrontierQueriesNothing() {
        assertThat(repository.findVisibleRelationships(List.of())).isEmpty();
    }

    // ---- directional labels -------------------------------------------------------------------

    @Test
    void aNullInverseLabelHidesTheIncomingRowAndNeverImpliesSymmetry() {
        long noInverse = type("SYN_ONE_WAY", "synthetic one way", null);
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        edge(a, b, noInverse, "Synthetic explanation.", 1, verifiedSource);

        assertThat(neighbours(repository.findVisibleRelationships(List.of(a)))).containsExactly("syn-b");
        assertThat(repository.findVisibleRelationships(List.of(b))).isEmpty();
    }

    @Test
    void aBlankInverseOrBlankLabelHidesOnlyTheRowInThatDirection() {
        long blankInverse = type("SYN_BLANK_INVERSE", "synthetic label", "   ");
        long blankLabel = type("SYN_BLANK_LABEL", "   ", "synthetic inverse");
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        long c = published("syn-c", "C");
        edge(a, b, blankInverse, "Synthetic explanation.", 1, verifiedSource);
        edge(a, c, blankLabel, "Synthetic explanation.", 2, verifiedSource);

        assertThat(neighbours(repository.findVisibleRelationships(List.of(a)))).containsExactly("syn-b");
        assertThat(repository.findVisibleRelationships(List.of(b))).isEmpty();
        assertThat(neighbours(repository.findVisibleRelationships(List.of(c)))).containsExactly("syn-a");
    }

    // ---- visibility filters -------------------------------------------------------------------

    @Test
    void unpublishedTopicsAreExcludedInBothDirections() {
        long a = published("syn-a", "A");
        long draft = topic("syn-draft", "Draft", "DRAFT");
        long retired = topic("syn-retired", "Retired", "RETIRED");
        edge(a, draft, 1);
        edge(retired, a, 2);
        edge(a, published("syn-visible", "Visible"), 3);

        assertThat(neighbours(repository.findVisibleRelationships(List.of(a)))).containsExactly("syn-visible");
    }

    @Test
    void relationshipsWithoutAVerifiedSourceAreExcluded() {
        long unverified = source("10.9999/syn.unverified", "UNVERIFIED");
        long disputed = source("10.9999/syn.disputed", "DISPUTED");
        long a = published("syn-a", "A");
        edge(a, published("syn-b", "B"), type, "Synthetic explanation.", 1, unverified);
        edge(a, published("syn-c", "C"), type, "Synthetic explanation.", 2, disputed);
        edge(a, published("syn-d", "D"), type, "Synthetic explanation.", 3, null);
        edge(published("syn-e", "E"), a, type, "Synthetic explanation.", 4, unverified);
        edge(a, published("syn-ok", "Ok"), type, "Synthetic explanation.", 5, verifiedSource);

        assertThat(neighbours(repository.findVisibleRelationships(List.of(a)))).containsExactly("syn-ok");
    }

    @Test
    void relationshipsWithoutAnExplanationAreExcludedInBothDirections() {
        long a = published("syn-a", "A");
        edge(a, published("syn-null", "Null"), type, null, 1, verifiedSource);
        edge(a, published("syn-blank", "Blank"), type, "   ", 2, verifiedSource);
        edge(published("syn-in-blank", "In blank"), a, type, " ", 3, verifiedSource);
        edge(a, published("syn-good", "Good"), type, "Synthetic explanation.", 4, verifiedSource);

        assertThat(neighbours(repository.findVisibleRelationships(List.of(a)))).containsExactly("syn-good");
    }

    // ---- ordering and batching ----------------------------------------------------------------

    @Test
    void ordersEachOriginByPriorityThenNameSlugTypeAndOutgoingFirst() {
        long other = type("SYN_ALSO", "synthetic also", "synthetic also inverse");
        long a = published("syn-a", "A");
        long late = published("syn-late", "Aardvark");
        long zebra = published("syn-zebra", "Zebra");
        long mango2 = published("syn-mango-2", "Mango");
        long mango1 = published("syn-mango-1", "Mango");
        long first = published("syn-first", "Zulu");
        edge(a, late, 5);
        edge(a, zebra, 2);
        edge(mango2, a, 2);
        edge(a, mango1, 2);
        edge(first, a, -3);
        edge(a, zebra, other, "Synthetic explanation.", 2, verifiedSource); // same topic, later type code
        edge(zebra, a, 2);                                                 // same type, incoming after outgoing

        assertThat(repository.findVisibleRelationships(List.of(a)))
                .extracting(GraphRelationship::neighbourSlug, GraphRelationship::typeCode, GraphRelationship::outgoing)
                .containsExactly(
                        tuple("syn-first", "SYN_ORBITS", false),
                        tuple("syn-mango-1", "SYN_ORBITS", true),
                        tuple("syn-mango-2", "SYN_ORBITS", false),
                        tuple("syn-zebra", "SYN_ALSO", true),
                        tuple("syn-zebra", "SYN_ORBITS", true),
                        tuple("syn-zebra", "SYN_ORBITS", false),
                        tuple("syn-late", "SYN_ORBITS", true));
    }

    @Test
    void oneQueryCoversTheWholeFrontierGroupedByOrigin() {
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        long c = published("syn-c", "C");
        long lonely = published("syn-lonely", "Lonely");
        long x = published("syn-x", "X");
        long ab = edge(a, b, 1);
        edge(a, x, 2);
        edge(x, c, 1);

        List<GraphRelationship> rows = repository.findVisibleRelationships(List.of(c, a, lonely, b));

        // ordered by origin id; a relationship between two frontier topics appears once from each end
        assertThat(rows).extracting(GraphRelationship::originTopicId, GraphRelationship::neighbourSlug,
                        GraphRelationship::outgoing)
                .containsExactly(
                        tuple(a, "syn-b", true),
                        tuple(a, "syn-x", true),
                        tuple(b, "syn-a", false),
                        tuple(c, "syn-x", false));
        assertThat(rows.get(0).relationshipId()).isEqualTo(ab).isEqualTo(rows.get(2).relationshipId());
    }

    @Test
    void differentTypesBetweenTheSameTopicsAreSeparateRows() {
        long other = type("SYN_OTHER", "synthetic other", "synthetic other inverse");
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        long first = edge(a, b, type, "Synthetic explanation.", 1, verifiedSource);
        long second = edge(a, b, other, "Synthetic explanation.", 2, verifiedSource);

        assertThat(repository.findVisibleRelationships(List.of(a)))
                .extracting(GraphRelationship::relationshipId, GraphRelationship::typeCode)
                .containsExactly(tuple(first, "SYN_ORBITS"), tuple(second, "SYN_OTHER"));
    }

    @Test
    void bothBranchesReadTopicRelationshipThroughAnIndex() {
        long[] ids = new long[40];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = published(String.format("syn-explain-%02d", i), "Explain " + i);
        }
        for (int i = 0; i < ids.length; i++) {
            for (int step = 1; step <= 5; step++) {
                edge(ids[i], ids[(i + step) % ids.length], step);
            }
        }
        jdbc.execute("ANALYZE TABLE topic, topic_relationship, relationship_type, source, category");

        List<Map<String, Object>> plan = namedJdbc.queryForList("EXPLAIN " + JdbcGraphRepository.VISIBLE_RELATIONSHIPS_SQL,
                new MapSqlParameterSource("topicIds", List.of(ids[0], ids[7], ids[21])));
        List<String> relationshipAccess = plan.stream()
                .filter(row -> "tr".equals(row.get("table")))
                .map(row -> row.get("type") + ":" + row.get("key"))
                .toList();
        log.info("M4 graph EXPLAIN (topic_relationship access per branch): {}", relationshipAccess);

        assertThat(relationshipAccess).hasSize(2).noneMatch(access -> access.startsWith("ALL"));
        assertThat(relationshipAccess).anyMatch(access -> access.endsWith(":idx_rel_target"));
        assertThat(relationshipAccess).anyMatch(access -> access.endsWith(":idx_rel_source_priority")
                || access.endsWith(":uk_rel_edge"));
    }
}
