package com.exoverse.topics.mapper;

import static com.exoverse.topics.TestEntities.event;
import static com.exoverse.topics.TestEntities.measurement;
import static com.exoverse.topics.TestEntities.property;
import static com.exoverse.topics.TestEntities.source;
import static com.exoverse.topics.TestEntities.sourceWithDate;
import static com.exoverse.topics.TestEntities.topic;
import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import com.exoverse.topics.api.dto.Agreement;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.api.dto.DiscoveryEventDto;
import com.exoverse.topics.api.dto.KeyPropertyDto;
import com.exoverse.topics.api.dto.MediaDto;
import com.exoverse.topics.api.dto.ReferenceDto;
import com.exoverse.topics.api.dto.SourceDto;
import com.exoverse.topics.api.dto.TopicDetailDto;
import com.exoverse.topics.api.dto.UncertaintyDto;
import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.PropertyDefinition;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.domain.Source;
import com.exoverse.topics.domain.SourceType;
import com.exoverse.topics.domain.Topic;
import com.exoverse.topics.domain.TopicMeasurement;
import com.exoverse.topics.domain.ValueKind;
import com.exoverse.topics.domain.VerificationStatus;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class TopicMapperTest {

    private final TopicMapper mapper = new TopicMapper();

    private final Topic topic = topic("trappist-1e");
    private final Source paper = sourceWithDate(7L, "Agol et al. 2021", "10.3847/psj/abd022",
            LocalDate.of(2021, 1, 22), DatePrecision.DAY);
    private final PropertyDefinition radius = property(3L, "planet_radius", "Planet radius", "Earth radii", 10);

    private KeyPropertyDto keyProperty(TopicMeasurement primary, int count) {
        return mapper.toKeyProperty(primary, count);
    }

    // ---- key properties ----------------------------------------------------------------------

    @Test
    void mapsAPrimaryMeasurementWithItsUnitUncertaintyKindLabelAndReference() {
        TopicMeasurement row = measurement(1L, topic, radius, paper).value("0.92").unit("Earth radii")
                .plus("0.013").minus("0.012").kind(ValueKind.MEASURED).label(EvidenceLabel.OBSERVED)
                .primary().build();

        KeyPropertyDto dto = keyProperty(row, 1);

        assertThat(dto.key()).isEqualTo("planet_radius");
        assertThat(dto.label()).isEqualTo("Planet radius");
        assertThat(dto.value()).isEqualTo(new BigDecimal("0.92"));
        assertThat(dto.valueText()).isNull();
        assertThat(dto.unit()).isEqualTo("Earth radii");
        assertThat(dto.uncertainty()).isEqualTo(new UncertaintyDto(new BigDecimal("0.013"), new BigDecimal("0.012")));
        assertThat(dto.limit()).isEqualTo(LimitFlag.NONE);
        assertThat(dto.valueKind()).isEqualTo(ValueKind.MEASURED);
        assertThat(dto.evidenceLabel()).isEqualTo(EvidenceLabel.OBSERVED);
        assertThat(dto.reference().referenceLabel()).isEqualTo("Agol et al. 2021");
        assertThat(dto.reference().doi()).isEqualTo("10.3847/psj/abd022");
        assertThat(dto.measurementCount()).isEqualTo(1);
    }

    @Test
    void databaseScaleDoesNotCreateFalsePrecision() {
        TopicMeasurement row = measurement(1L, topic, radius, paper).value("0.9200000000").unit("u")
                .plus("0.0130000000").minus("0.0120000000").primary().build();

        KeyPropertyDto dto = keyProperty(row, 1);

        assertThat(dto.value()).isEqualTo(new BigDecimal("0.92"));
        assertThat(dto.uncertainty().plus()).isEqualTo(new BigDecimal("0.013"));
        assertThat(dto.uncertainty().minus()).isEqualTo(new BigDecimal("0.012"));
    }

    @Test
    void wholeNumbersAreNotWrittenWithExponents() {
        TopicMeasurement row = measurement(1L, topic, radius, paper).value("1000.0000000000").unit("u").primary().build();

        BigDecimal value = keyProperty(row, 1).value();

        assertThat(value).isEqualTo(new BigDecimal("1000"));
        assertThat(value.toString()).isEqualTo("1000");
    }

    @Test
    void aMeasuredZeroStaysZeroAndIsNotNull() {
        TopicMeasurement row = measurement(1L, topic, radius, paper).value("0.0000000000").unit("u")
                .plus("0.0000000000").primary().build();

        KeyPropertyDto dto = keyProperty(row, 1);

        assertThat(dto.value()).isNotNull().isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(dto.uncertainty().plus()).isNotNull().isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void anAbsentValueStaysNullNeverZero() {
        TopicMeasurement row = measurement(1L, topic, radius, paper).value(null).text("Mass").unit(null).primary().build();

        KeyPropertyDto dto = keyProperty(row, 1);

        assertThat(dto.value()).isNull();
        assertThat(dto.valueText()).isEqualTo("Mass");
        assertThat(dto.unit()).isNull();
        assertThat(dto.uncertainty()).isNull();
    }

    @Test
    void uncertaintyIsNullWhenBothBoundsAreAbsent() {
        TopicMeasurement row = measurement(1L, topic, radius, paper).value("0.085").unit("dimensionless")
                .limit(LimitFlag.UPPER).primary().build();

        KeyPropertyDto dto = keyProperty(row, 1);

        assertThat(dto.limit()).isEqualTo(LimitFlag.UPPER);
        assertThat(dto.uncertainty()).isNull();
    }

    @Test
    void aSingleAbsentBoundStaysNullInsideTheUncertainty() {
        TopicMeasurement row = measurement(1L, topic, radius, paper).value("1").unit("u").plus(null).minus("0.012")
                .primary().build();

        UncertaintyDto uncertainty = keyProperty(row, 1).uncertainty();

        assertThat(uncertainty.plus()).isNull();
        assertThat(uncertainty.minus()).isEqualTo(new BigDecimal("0.012"));
    }

    @Test
    void agreementIsSingleForOneMeasurementAndNotComputedForMoreInM3() {
        TopicMeasurement row = measurement(1L, topic, radius, paper).value("1").unit("u").primary().build();

        assertThat(keyProperty(row, 1).agreement()).isEqualTo(Agreement.SINGLE);
        assertThat(keyProperty(row, 3).agreement()).isNull();
        assertThat(keyProperty(row, 3).measurementCount()).isEqualTo(3);
    }

    // ---- publication dates -------------------------------------------------------------------

    @Test
    void publicationDatesAreShownAtTheirTruePrecision() {
        assertThat(TopicMapper.formatPublicationDate(LocalDate.of(2017, 1, 1), DatePrecision.YEAR)).isEqualTo("2017");
        assertThat(TopicMapper.formatPublicationDate(LocalDate.of(2017, 2, 1), DatePrecision.MONTH)).isEqualTo("2017-02");
        assertThat(TopicMapper.formatPublicationDate(LocalDate.of(2021, 1, 22), DatePrecision.DAY)).isEqualTo("2021-01-22");
        assertThat(TopicMapper.formatPublicationDate(null, null)).isNull();
    }

    @Test
    void aReferenceCarriesTheDateAtItsPrecisionAndAllIdentifiers() {
        Source monthly = sourceWithDate(8L, "Gillon et al. 2017", "10.1038/nature21360", LocalDate.of(2017, 2, 1),
                DatePrecision.MONTH);
        ReflectionTestUtils.setField(monthly, "arxivId", "1702.01528");
        ReflectionTestUtils.setField(monthly, "url", "https://doi.org/10.1038/nature21360");

        ReferenceDto reference = mapper.toReference(monthly);

        assertThat(reference).isEqualTo(new ReferenceDto("Gillon et al. 2017", "10.1038/nature21360", "1702.01528",
                "https://doi.org/10.1038/nature21360", "2017-02", DatePrecision.MONTH));
    }

    @Test
    void aSourceWithoutADateHasNoDateAndNoPrecision() {
        ReferenceDto reference = mapper.toReference(source(9L, "Undated", "10.1000/undated"));

        assertThat(reference.publishedOn()).isNull();
        assertThat(reference.publishedOnPrecision()).isNull();
    }

    // ---- sources and timeline ----------------------------------------------------------------

    @Test
    void mapsAFullSourceWithoutItsDatabaseId() {
        Source full = sourceWithDate(7L, "Agol et al. 2021", "10.3847/psj/abd022", LocalDate.of(2021, 1, 22),
                DatePrecision.DAY);
        ReflectionTestUtils.setField(full, "publisher", "IOP Publishing");
        ReflectionTestUtils.setField(full, "retrievedOn", LocalDate.of(2026, 11, 27));

        SourceDto dto = mapper.toSource(full);

        assertThat(dto.referenceLabel()).isEqualTo("Agol et al. 2021");
        assertThat(dto.title()).isEqualTo("Title of Agol et al. 2021");
        assertThat(dto.sourceType()).isEqualTo(SourceType.JOURNAL_ARTICLE);
        assertThat(dto.publisher()).isEqualTo("IOP Publishing");
        assertThat(dto.doi()).isEqualTo("10.3847/psj/abd022");
        assertThat(dto.publishedOn()).isEqualTo("2021-01-22");
        assertThat(dto.publishedOnPrecision()).isEqualTo(DatePrecision.DAY);
        assertThat(dto.retrievedOn()).isEqualTo(LocalDate.of(2026, 11, 27));
        assertThat(dto.verificationStatus()).isEqualTo(VerificationStatus.VERIFIED);
    }

    @Test
    void aYearOnlyEventKeepsItsYearAndNoDate() {
        DiscoveryEventDto dto = mapper.toEvent(event(1L, topic, 2017, null, paper));

        assertThat(dto.year()).isEqualTo(2017);
        assertThat(dto.date()).isNull();
        assertThat(dto.source().referenceLabel()).isEqualTo("Agol et al. 2021");
    }

    @Test
    void aDateOnlyEventShowsTheYearOfItsDateAndKeepsTheDate() {
        DiscoveryEventDto dto = mapper.toEvent(event(1L, topic, null, LocalDate.of(2017, 2, 22), null));

        assertThat(dto.year()).isEqualTo(2017);
        assertThat(dto.date()).isEqualTo(LocalDate.of(2017, 2, 22));
        assertThat(dto.source()).isNull();
    }

    // ---- topic detail ------------------------------------------------------------------------

    @Test
    void mapsTheTopicWithSeparateEvidenceLabelAndResearchStatus() {
        ReflectionTestUtils.setField(topic, "evidenceLabel", EvidenceLabel.HYPOTHESIS);
        ReflectionTestUtils.setField(topic, "researchStatus", ResearchStatus.UNDER_INVESTIGATION);
        ReflectionTestUtils.setField(topic, "researchStatusNote", "Follow-up observations are planned");
        ReflectionTestUtils.setField(topic, "shortDescription", "A short hook.");
        ReflectionTestUtils.setField(topic, "longDescription", "A longer overview.");

        TopicDetailDto dto = mapper.toDetail(topic, List.of(), List.of(), null);

        assertThat(dto.slug()).isEqualTo("trappist-1e");
        assertThat(dto.name()).isEqualTo("Name of trappist-1e");
        assertThat(dto.category()).isEqualTo(new CategoryDto("exoplanets-life", "Exoplanets & Search for Life"));
        assertThat(dto.evidenceLabel()).isEqualTo(EvidenceLabel.HYPOTHESIS);
        assertThat(dto.researchStatus()).isEqualTo(ResearchStatus.UNDER_INVESTIGATION);
        assertThat(dto.researchStatusNote()).isEqualTo("Follow-up observations are planned");
        assertThat(dto.hook()).isEqualTo("A short hook.");
        assertThat(dto.overview()).isEqualTo("A longer overview.");
    }

    @Test
    void absentDescriptionsStayNull() {
        TopicDetailDto dto = mapper.toDetail(topic, List.of(), List.of(), null);

        assertThat(dto.hook()).isNull();
        assertThat(dto.overview()).isNull();
        assertThat(dto.researchStatus()).isEqualTo(ResearchStatus.NONE);
        assertThat(dto.researchStatusNote()).isNull();
    }

    @Test
    void theExperienceSummaryIsPassedThroughAndAbsenceStaysNull() {
        ExperienceSummaryDto summary = new ExperienceSummaryDto("syn-viewer", "Synthetic viewer", "SYNTHETIC_TYPE");

        assertThat(mapper.toDetail(topic, List.of(), List.of(), summary).experience()).isSameAs(summary);
        assertThat(mapper.toDetail(topic, List.of(), List.of(), null).experience()).isNull();
    }

    @Test
    void mediaIsAnEmptyCollectionNotNull() {
        TopicDetailDto dto = mapper.toDetail(topic, List.of(), List.of(), null);

        assertThat(dto.media()).isNotNull().isEmpty();
        assertThat(dto.keyProperties()).isNotNull().isEmpty();
        assertThat(dto.discoveryTimeline()).isNotNull().isEmpty();
        assertThat(dto.sources()).isNotNull().isEmpty();
    }

    @Test
    void mapsSourcesTimelineAndKeyPropertiesInOrder() {
        topic.getSources().add(paper);
        topic.getSources().add(source(8L, "Second", "10.1000/second"));
        TopicMeasurement row = measurement(1L, topic, radius, paper).value("0.92").unit("Earth radii").primary().build();
        KeyPropertyDto key = keyProperty(row, 1);
        List<com.exoverse.topics.domain.DiscoveryEvent> events = List.of(
                event(1L, topic, 2016, null, null), event(2L, topic, 2017, null, null));

        TopicDetailDto dto = mapper.toDetail(topic, List.of(key), events, null);

        assertThat(dto.sources()).extracting(SourceDto::referenceLabel).containsExactly("Agol et al. 2021", "Second");
        assertThat(dto.discoveryTimeline()).extracting(DiscoveryEventDto::year).containsExactly(2016, 2017);
        assertThat(dto.keyProperties()).containsExactly(key);
    }

    // ---- the public contract never exposes database ids --------------------------------------

    @Test
    void noDtoExposesADatabaseId() {
        Stream.of(TopicDetailDto.class, CategoryDto.class, KeyPropertyDto.class, UncertaintyDto.class,
                        ReferenceDto.class, SourceDto.class, DiscoveryEventDto.class, MediaDto.class,
                        ExperienceSummaryDto.class)
                .flatMap(type -> Stream.of(type.getRecordComponents()))
                .map(RecordComponent::getName)
                .filter(name -> !name.equals("arxivId")) // a public arXiv identifier, not a database id
                .forEach(name -> assertThat(name).as("DTO field %s", name).isNotEqualToIgnoringCase("id")
                        .doesNotEndWith("Id"));
    }

    @Test
    void theApiNamesTheAxesEvidenceLabelAndResearchStatus() {
        assertThat(Stream.of(TopicDetailDto.class.getRecordComponents()).map(RecordComponent::getName))
                .contains("evidenceLabel", "researchStatus")
                .doesNotContain("evidenceStatus");
        assertThat(Stream.of(KeyPropertyDto.class.getRecordComponents()).map(RecordComponent::getName))
                .contains("evidenceLabel", "valueKind")
                .doesNotContain("evidenceStatus", "provider");
    }
}
