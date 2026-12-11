package com.exoverse.topics.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.AbstractDatabaseTest;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.PublicationStatus;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.domain.Source;
import com.exoverse.topics.domain.SourceType;
import com.exoverse.topics.domain.Topic;
import com.exoverse.topics.domain.VerificationStatus;
import java.sql.Date;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class TopicRepositoryTest extends AbstractDatabaseTest {

    @Autowired
    private TopicRepository topics;

    private long topic(SchemaFixture db, String slug, String status, Object... extra) {
        Object[] base = {"slug", slug, "name", "Name of " + slug, "category_id", db.category(),
                "evidence_label", "OBSERVED", "publication_status", status};
        Object[] all = new Object[base.length + extra.length];
        System.arraycopy(base, 0, all, 0, base.length);
        System.arraycopy(extra, 0, all, base.length, extra.length);
        return db.insert("topic", all);
    }

    @Test
    void findsAPublishedTopicBySlugWithItsCategoryAndLabels() {
        SchemaFixture db = db();
        long category = db.insert("category", "slug", "exoplanets-test", "name", "Exoplanets & Search for Life");
        db.insert("topic", "slug", "repo-published", "name", "Repo Published", "category_id", category,
                "short_description", "A short description.", "evidence_label", "HYPOTHESIS",
                "research_status", "UNDER_INVESTIGATION", "research_status_note", "Under study",
                "publication_status", "PUBLISHED");

        Optional<Topic> found = topics.findPublishedBySlug("repo-published");

        assertThat(found).isPresent();
        Topic topic = found.get();
        assertThat(topic.getSlug()).isEqualTo("repo-published");
        assertThat(topic.getName()).isEqualTo("Repo Published");
        assertThat(topic.getCategory().getSlug()).isEqualTo("exoplanets-test");
        assertThat(topic.getCategory().getName()).isEqualTo("Exoplanets & Search for Life");
        assertThat(topic.getShortDescription()).isEqualTo("A short description.");
        assertThat(topic.getLongDescription()).isNull();
        assertThat(topic.getEvidenceLabel()).isEqualTo(EvidenceLabel.HYPOTHESIS);
        assertThat(topic.getResearchStatus()).isEqualTo(ResearchStatus.UNDER_INVESTIGATION);
        assertThat(topic.getResearchStatusNote()).isEqualTo("Under study");
        assertThat(topic.getPublicationStatus()).isEqualTo(PublicationStatus.PUBLISHED);
    }

    @Test
    void researchStatusDefaultsToNoneAndEvidenceLabelStaysSeparate() {
        SchemaFixture db = db();
        topic(db, "repo-defaults", "PUBLISHED", "evidence_label", "ESTABLISHED");

        Topic topic = topics.findPublishedBySlug("repo-defaults").orElseThrow();

        assertThat(topic.getEvidenceLabel()).isEqualTo(EvidenceLabel.ESTABLISHED);
        assertThat(topic.getResearchStatus()).isEqualTo(ResearchStatus.NONE);
        assertThat(topic.getResearchStatusNote()).isNull();
    }

    @Test
    void draftAndRetiredTopicsAreNotFound() {
        SchemaFixture db = db();
        topic(db, "repo-draft", "DRAFT");
        topic(db, "repo-retired", "RETIRED");

        assertThat(topics.findPublishedBySlug("repo-draft")).isEmpty();
        assertThat(topics.findPublishedBySlug("repo-retired")).isEmpty();
    }

    @Test
    void anUnknownSlugIsNotFound() {
        assertThat(topics.findPublishedBySlug("does-not-exist")).isEmpty();
    }

    @Test
    void loadsLinkedSourcesWithTheirIdentityAndDatePrecision() {
        SchemaFixture db = db();
        long topic = topic(db, "repo-sources", "PUBLISHED");
        long source = db.insert("source", "reference_label", "Gillon et al. 2017", "title", "Seven temperate planets",
                "source_type", "JOURNAL_ARTICLE", "doi", "10.1038/nature21360",
                "url", "https://doi.org/10.1038/nature21360",
                "published_on", Date.valueOf("2017-02-01"), "published_on_precision", "MONTH",
                "verification_status", "VERIFIED");
        db.insert("topic_source", "topic_id", topic, "source_id", source);

        Topic found = topics.findPublishedBySlug("repo-sources").orElseThrow();

        assertThat(found.getSources()).hasSize(1);
        Source loaded = found.getSources().iterator().next();
        assertThat(loaded.getReferenceLabel()).isEqualTo("Gillon et al. 2017");
        assertThat(loaded.getTitle()).isEqualTo("Seven temperate planets");
        assertThat(loaded.getSourceType()).isEqualTo(SourceType.JOURNAL_ARTICLE);
        assertThat(loaded.getDoi()).isEqualTo("10.1038/nature21360");
        assertThat(loaded.getArxivId()).isNull();
        assertThat(loaded.getUrl()).isEqualTo("https://doi.org/10.1038/nature21360");
        assertThat(loaded.getPublishedOn()).hasToString("2017-02-01");
        assertThat(loaded.getPublishedOnPrecision()).isEqualTo(DatePrecision.MONTH);
        assertThat(loaded.getRetrievedOn()).isNull();
        assertThat(loaded.getVerificationStatus()).isEqualTo(VerificationStatus.VERIFIED);
    }

    @Test
    void sourcesAreOrderedByPublicationDateThenReferenceLabel() {
        SchemaFixture db = db();
        long topic = topic(db, "repo-source-order", "PUBLISHED");
        long late = source(db, "Zeta 2021", "10.1000/order.late", "2021-01-22", "DAY");
        long laterLabel = source(db, "Beta 2017", "10.1000/order.beta", "2017-02-01", "MONTH");
        long earlierLabel = source(db, "Alpha 2017", "10.1000/order.alpha", "2017-02-01", "MONTH");
        for (long source : new long[] {late, laterLabel, earlierLabel}) {
            db.insert("topic_source", "topic_id", topic, "source_id", source);
        }

        Topic found = topics.findPublishedBySlug("repo-source-order").orElseThrow();

        assertThat(found.getSources()).extracting(Source::getReferenceLabel)
                .containsExactly("Alpha 2017", "Beta 2017", "Zeta 2021");
    }

    private long source(SchemaFixture db, String label, String doi, String publishedOn, String precision) {
        return db.insert("source", "reference_label", label, "title", "Title of " + label,
                "source_type", "JOURNAL_ARTICLE", "doi", doi,
                "published_on", Date.valueOf(publishedOn), "published_on_precision", precision);
    }

    @Test
    void aSourceWithoutADateKeepsBothDateFieldsNull() {
        SchemaFixture db = db();
        long topic = topic(db, "repo-nodate", "PUBLISHED");
        long source = db.source();
        db.insert("topic_source", "topic_id", topic, "source_id", source);

        Source loaded = topics.findPublishedBySlug("repo-nodate").orElseThrow().getSources().iterator().next();

        assertThat(loaded.getPublishedOn()).isNull();
        assertThat(loaded.getPublishedOnPrecision()).isNull();
    }

    @Test
    void aTopicWithoutSourcesHasAnEmptyCollection() {
        topic(db(), "repo-nosources", "PUBLISHED");
        assertThat(topics.findPublishedBySlug("repo-nosources").orElseThrow().getSources()).isEmpty();
    }

    @Test
    void loadingATopicWithCategoryAndSourcesNeedsAtMostTwoStatements() {
        SchemaFixture db = db();
        long topic = topic(db, "repo-statements", "PUBLISHED");
        for (int i = 0; i < 4; i++) {
            db.insert("topic_source", "topic_id", topic, "source_id", db.source());
        }
        statistics().clear();

        Topic found = topics.findPublishedBySlug("repo-statements").orElseThrow();
        assertThat(found.getCategory().getName()).isNotNull();
        assertThat(found.getSources()).hasSize(4);

        assertThat(statistics().getPrepareStatementCount()).isLessThanOrEqualTo(2);
    }
}
