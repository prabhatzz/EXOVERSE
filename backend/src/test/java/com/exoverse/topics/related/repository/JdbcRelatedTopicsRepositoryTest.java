package com.exoverse.topics.related.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.MySqlTestDatabase;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.related.api.dto.RelatedSourceDto;
import com.exoverse.topics.related.api.dto.RelatedTopicDto;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * Verifies the related-topics SQL against real MySQL 8.4 (a private Flyway-migrated database):
 * both directions, directional labels, ordering, the bound after the union, and every visibility
 * filter. All data is synthetic.
 */
class JdbcRelatedTopicsRepositoryTest {

    private static JdbcTemplate jdbc;
    private static SchemaFixture db;
    private static JdbcRelatedTopicsRepository repository;

    private long categoryId;
    private long verifiedSource;
    private long type;

    @BeforeAll
    static void migrateOnce() {
        DataSource dataSource = MySqlTestDatabase.freshMigratedDataSource();
        jdbc = new JdbcTemplate(dataSource);
        db = SchemaFixture.on(jdbc);
        repository = new JdbcRelatedTopicsRepository(new NamedParameterJdbcTemplate(jdbc));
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

    private List<RelatedTopicDto> related(String slug, int limit) {
        long id = repository.findPublishedTopicId(slug).orElseThrow();
        return repository.findRelated(id, limit);
    }

    private static List<String> slugs(List<RelatedTopicDto> items) {
        return items.stream().map(RelatedTopicDto::slug).toList();
    }

    // ---- findPublishedTopicId -----------------------------------------------------------------

    @Test
    void findsOnlyPublishedTopics() {
        long a = published("syn-a", "A");
        topic("syn-draft", "Draft", "DRAFT");
        topic("syn-retired", "Retired", "RETIRED");

        assertThat(repository.findPublishedTopicId("syn-a")).contains(a);
        assertThat(repository.findPublishedTopicId("syn-draft")).isEmpty();
        assertThat(repository.findPublishedTopicId("syn-retired")).isEmpty();
        assertThat(repository.findPublishedTopicId("syn-unknown")).isEmpty();
    }

    // ---- directions and labels ----------------------------------------------------------------

    @Test
    void returnsBothDirectionsWithTheDirectionalLabel() {
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        long c = published("syn-c", "C");
        edge(a, b, 1); // a -> b: outgoing for a
        edge(c, a, 2); // c -> a: incoming for a

        List<RelatedTopicDto> fromA = related("syn-a", 25);
        assertThat(fromA).extracting(RelatedTopicDto::slug, RelatedTopicDto::relationshipLabel)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("syn-b", "synthetic forward"),
                        org.assertj.core.groups.Tuple.tuple("syn-c", "synthetic inverse"));

        // The same edge seen from the other end uses the other label.
        assertThat(related("syn-b", 25)).extracting(RelatedTopicDto::slug, RelatedTopicDto::relationshipLabel)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("syn-a", "synthetic inverse"));
        assertThat(related("syn-c", 25)).extracting(RelatedTopicDto::slug, RelatedTopicDto::relationshipLabel)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("syn-a", "synthetic forward"));
    }

    @Test
    void mapsTheTypeCodeExplanationAndCompactSource() {
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        edge(a, b, 1);

        RelatedTopicDto item = related("syn-a", 10).get(0);

        assertThat(item).isEqualTo(new RelatedTopicDto("syn-b", "B", "SYN_ORBITS", "synthetic forward",
                "Synthetic explanation.",
                new RelatedSourceDto("Synthetic 10.9999/syn.verified", "Synthetic title 10.9999/syn.verified",
                        "10.9999/syn.verified", null, null)));
    }

    @Test
    void mapsSourcesIdentifiedByArxivIdOrUrlOnly() {
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        long c = published("syn-c", "C");
        long arxiv = db.insert("source", "reference_label", "Synthetic arXiv", "title", "Synthetic preprint",
                "source_type", "PREPRINT", "arxiv_id", "2001.00001", "verification_status", "VERIFIED");
        long url = db.insert("source", "reference_label", "Synthetic page", "title", "Synthetic page title",
                "source_type", "AGENCY_PAGE", "url", "https://example.invalid/page", "verification_status",
                "VERIFIED");
        edge(a, b, type, "Via arXiv.", 1, arxiv);
        edge(a, c, type, "Via URL.", 2, url);

        List<RelatedTopicDto> items = related("syn-a", 10);

        assertThat(items.get(0).source()).isEqualTo(
                new RelatedSourceDto("Synthetic arXiv", "Synthetic preprint", null, "2001.00001", null));
        assertThat(items.get(1).source()).isEqualTo(
                new RelatedSourceDto("Synthetic page", "Synthetic page title", null, null,
                        "https://example.invalid/page"));
    }

    @Test
    void aNullInverseLabelHidesTheIncomingRowAndNeverImpliesSymmetry() {
        long noInverse = type("SYN_ONE_WAY", "synthetic one way", null);
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        edge(a, b, noInverse, "Synthetic explanation.", 1, verifiedSource);

        assertThat(slugs(related("syn-a", 10))).containsExactly("syn-b"); // outgoing label exists
        assertThat(related("syn-b", 10)).isEmpty(); // no inverse label: hidden, not replaced by the label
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

        assertThat(slugs(related("syn-a", 10))).containsExactly("syn-b"); // blank label hides a -> c
        assertThat(related("syn-b", 10)).isEmpty();
        assertThat(slugs(related("syn-c", 10))).containsExactly("syn-a"); // inverse is fine for c
    }

    // ---- explanation --------------------------------------------------------------------------

    @Test
    void relationshipsWithoutAnExplanationAreExcluded() {
        long a = published("syn-a", "A");
        long nullExplanation = published("syn-null", "Null");
        long blankExplanation = published("syn-blank", "Blank");
        long good = published("syn-good", "Good");
        edge(a, nullExplanation, type, null, 1, verifiedSource);
        edge(a, blankExplanation, type, "   ", 2, verifiedSource);
        edge(a, good, type, "Synthetic explanation.", 3, verifiedSource);

        assertThat(slugs(related("syn-a", 10))).containsExactly("syn-good");
        assertThat(related("syn-null", 10)).isEmpty();
    }

    // ---- publication and source filters -------------------------------------------------------

    @Test
    void unpublishedRelatedTopicsAreExcludedInBothDirections() {
        long a = published("syn-a", "A");
        long draft = topic("syn-draft", "Draft", "DRAFT");
        long retired = topic("syn-retired", "Retired", "RETIRED");
        long visible = published("syn-visible", "Visible");
        edge(a, draft, 1);
        edge(retired, a, 2);
        edge(a, visible, 3);

        assertThat(slugs(related("syn-a", 10))).containsExactly("syn-visible");
    }

    @Test
    void relationshipsWithoutAVerifiedSourceAreExcluded() {
        long unverified = source("10.9999/syn.unverified", "UNVERIFIED");
        long disputed = source("10.9999/syn.disputed", "DISPUTED");
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        long c = published("syn-c", "C");
        long d = published("syn-d", "D");
        long e = published("syn-e", "E");
        edge(a, b, type, "Synthetic explanation.", 1, unverified);
        edge(a, c, type, "Synthetic explanation.", 2, disputed);
        edge(a, d, type, "Synthetic explanation.", 3, null);
        edge(e, a, type, "Synthetic explanation.", 4, unverified);
        edge(a, published("syn-ok", "Ok"), type, "Synthetic explanation.", 5, verifiedSource);

        assertThat(slugs(related("syn-a", 10))).containsExactly("syn-ok");
    }

    @Test
    void aTopicWithNoRelationshipsGivesAnEmptyList() {
        published("syn-a", "A");

        assertThat(related("syn-a", 10)).isEmpty();
    }

    // ---- ordering and the bound ---------------------------------------------------------------

    @Test
    void ordersByPriorityAscendingThenNameThenSlug() {
        long a = published("syn-a", "A");
        long late = published("syn-late", "Aardvark");
        long zebra = published("syn-zebra", "Zebra");
        long mango1 = published("syn-mango-2", "Mango");
        long mango2 = published("syn-mango-1", "Mango");
        long first = published("syn-first", "Zulu");
        edge(a, late, 5);
        edge(a, zebra, 2);
        edge(mango1, a, 2);   // incoming, same priority as zebra
        edge(a, mango2, 2);
        edge(first, a, -3);   // a lower number sorts first, even if negative

        assertThat(slugs(related("syn-a", 25)))
                .containsExactly("syn-first", "syn-mango-1", "syn-mango-2", "syn-zebra", "syn-late");
    }

    @Test
    void sameTopicAndTypeInBothDirectionsAreBothListedOutgoingFirst() {
        // The database allows A->B and B->A with the same type; the seed loader rejects it. If it
        // exists anyway the API stays deterministic and shows both directional labels.
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        edge(a, b, 1);
        edge(b, a, 1);

        assertThat(related("syn-a", 10)).extracting(RelatedTopicDto::slug, RelatedTopicDto::relationshipLabel)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("syn-b", "synthetic forward"),
                        org.assertj.core.groups.Tuple.tuple("syn-b", "synthetic inverse"));
    }

    @Test
    void differentTypesBetweenTheSameTopicsAreSeparateResults() {
        long other = type("SYN_OTHER", "synthetic other", "synthetic other inverse");
        long a = published("syn-a", "A");
        long b = published("syn-b", "B");
        edge(a, b, type, "Synthetic explanation.", 1, verifiedSource);
        edge(a, b, other, "Synthetic explanation.", 2, verifiedSource);

        assertThat(related("syn-a", 10)).extracting(RelatedTopicDto::relationshipType)
                .containsExactly("SYN_ORBITS", "SYN_OTHER");
    }

    @Test
    void theLimitIsAppliedAfterTheTwoDirectionsAreCombined() {
        long a = published("syn-a", "A");
        for (int i = 0; i < 4; i++) {
            long out = published("syn-out-" + i, "Out " + i);
            long in = published("syn-in-" + i, "In " + i);
            edge(a, out, 10 + 2 * i); // 10, 12, 14, 16
            edge(in, a, 11 + 2 * i);  // 11, 13, 15, 17
        }

        assertThat(slugs(related("syn-a", 5)))
                .containsExactly("syn-out-0", "syn-in-0", "syn-out-1", "syn-in-1", "syn-out-2");
        assertThat(related("syn-a", 1)).hasSize(1);
        assertThat(related("syn-a", 25)).hasSize(8);
    }

    @Test
    void theMaximumLimitBoundsTheResult() {
        long a = published("syn-a", "A");
        for (int i = 0; i < 30; i++) {
            edge(a, published(String.format("syn-t-%02d", i), "T " + i), i);
        }

        assertThat(related("syn-a", 25)).hasSize(25);
        assertThat(related("syn-a", 10)).hasSize(10);
    }
}
