package com.exoverse.topics.service;

import static com.exoverse.topics.TestEntities.event;
import static com.exoverse.topics.TestEntities.measurement;
import static com.exoverse.topics.TestEntities.property;
import static com.exoverse.topics.TestEntities.source;
import static com.exoverse.topics.TestEntities.topic;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import com.exoverse.experiences.service.ExperienceService;
import com.exoverse.experiences.service.MultiplePublishedExperiencesException;
import com.exoverse.topics.api.dto.Agreement;
import com.exoverse.topics.api.dto.DiscoveryEventDto;
import com.exoverse.topics.api.dto.KeyPropertyDto;
import com.exoverse.topics.api.dto.SourceDto;
import com.exoverse.topics.api.dto.TopicDetailDto;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.PropertyDefinition;
import com.exoverse.topics.domain.Source;
import com.exoverse.topics.domain.Topic;
import com.exoverse.topics.domain.TopicMeasurement;
import com.exoverse.topics.mapper.TopicMapper;
import com.exoverse.topics.repository.DiscoveryEventRepository;
import com.exoverse.topics.repository.TopicMeasurementRepository;
import com.exoverse.topics.repository.TopicRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TopicServiceImplTest {

    @Mock
    private TopicRepository topics;

    @Mock
    private TopicMeasurementRepository measurements;

    @Mock
    private DiscoveryEventRepository events;

    @Mock
    private ExperienceService experiences;

    private TopicService service() {
        return new TopicServiceImpl(topics, measurements, events, experiences, new TopicMapper());
    }

    private final Topic topic = topic("trappist-1e");
    private final Source paper = source(7L, "Agol et al. 2021", "10.3847/psj/abd022");
    private final PropertyDefinition radius = property(3L, "planet_radius", "Planet radius", "Earth radii", 10);
    private final PropertyDefinition mass = property(4L, "planet_mass", "Planet mass", "Earth masses", 20);

    private void givenTopicWith(List<TopicMeasurement> rows) {
        when(topics.findPublishedBySlug("trappist-1e")).thenReturn(Optional.of(topic));
        when(measurements.findCurrentPublishedByTopicId(topic.getId())).thenReturn(rows);
        when(events.findTimelineByTopicId(topic.getId())).thenReturn(List.of());
    }

    // ---- not found ---------------------------------------------------------------------------

    @Test
    void anUnknownOrUnpublishedSlugIsNotFoundAndNothingElseIsQueried() {
        when(topics.findPublishedBySlug("draft-topic")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().getBySlug("draft-topic"))
                .isInstanceOf(TopicNotFoundException.class)
                .hasMessage("No published topic with slug 'draft-topic'.")
                .extracting(e -> ((TopicNotFoundException) e).getSlug()).isEqualTo("draft-topic");
        verifyNoInteractions(measurements, events, experiences);
    }

    // ---- experience summary ------------------------------------------------------------------

    private final ExperienceSummaryDto summary =
            new ExperienceSummaryDto("syn-viewer", "Synthetic viewer", "SYNTHETIC_TYPE");

    @Test
    void aPublishedExperienceIsIncludedAsItsSummary() {
        givenTopicWith(List.of());
        when(experiences.findPublishedSummaryByTopicId(topic.getId())).thenReturn(Optional.of(summary));

        assertThat(service().getBySlug("trappist-1e").experience()).isSameAs(summary);
    }

    @Test
    void noPublishedExperienceMeansANullExperienceAndTheRestIsUnchanged() {
        TopicMeasurement primary = measurement(1L, topic, radius, paper).value("0.92").unit("Earth radii").primary().build();
        givenTopicWith(List.of(primary));
        when(experiences.findPublishedSummaryByTopicId(topic.getId())).thenReturn(Optional.empty());

        TopicDetailDto detail = service().getBySlug("trappist-1e");

        assertThat(detail.experience()).isNull();
        assertThat(detail.slug()).isEqualTo("trappist-1e");
        assertThat(detail.keyProperties()).extracting(KeyPropertyDto::key).containsExactly("planet_radius");
        assertThat(detail.media()).isEmpty();
    }

    @Test
    void moreThanOnePublishedExperienceFailsTheRequestInsteadOfPickingOne() {
        givenTopicWith(List.of());
        when(experiences.findPublishedSummaryByTopicId(topic.getId()))
                .thenThrow(new MultiplePublishedExperiencesException(topic.getId()));

        assertThatThrownBy(() -> service().getBySlug("trappist-1e"))
                .isInstanceOf(MultiplePublishedExperiencesException.class);
    }

    // ---- key properties ----------------------------------------------------------------------

    @Test
    void showsThePrimaryRowAndCountsEveryCurrentPublishedRowOfTheProperty() {
        TopicMeasurement alternate = measurement(1L, topic, radius, paper).value("0.918").unit("Earth radii").build();
        TopicMeasurement primary = measurement(2L, topic, radius, paper).value("0.92").unit("Earth radii").primary().build();
        TopicMeasurement other = measurement(3L, topic, radius, paper).value("0.91").unit("Earth radii").build();
        givenTopicWith(List.of(alternate, primary, other));

        List<KeyPropertyDto> properties = service().getBySlug("trappist-1e").keyProperties();

        assertThat(properties).hasSize(1);
        assertThat(properties.get(0).value()).isEqualByComparingTo("0.92");
        assertThat(properties.get(0).measurementCount()).isEqualTo(3);
        assertThat(properties.get(0).agreement()).isNull();
    }

    @Test
    void aSingleMeasurementHasCountOneAndAgreementSingle() {
        givenTopicWith(List.of(measurement(1L, topic, radius, paper).value("0.92").unit("Earth radii").primary().build()));

        KeyPropertyDto property = service().getBySlug("trappist-1e").keyProperties().get(0);

        assertThat(property.measurementCount()).isEqualTo(1);
        assertThat(property.agreement()).isEqualTo(Agreement.SINGLE);
    }

    @Test
    void aPropertyWithPublishedRowsButNoPrimaryIsOmittedBecauseCodeNeverPicksOne() {
        TopicMeasurement notPrimary = measurement(1L, topic, radius, paper).value("0.92").unit("Earth radii").build();
        TopicMeasurement primaryMass = measurement(2L, topic, mass, paper).value("0.69").unit("Earth masses").primary().build();
        givenTopicWith(List.of(notPrimary, primaryMass));

        List<KeyPropertyDto> properties = service().getBySlug("trappist-1e").keyProperties();

        assertThat(properties).extracting(KeyPropertyDto::key).containsExactly("planet_mass");
    }

    @Test
    void aTopicWithNoMeasurementsHasNoKeyPropertiesAndNothingIsInvented() {
        givenTopicWith(List.of());

        TopicDetailDto detail = service().getBySlug("trappist-1e");

        assertThat(detail.keyProperties()).isEmpty();
    }

    @Test
    void propertiesKeepTheRepositoryOrderWhichIsTheDisplayOrder() {
        TopicMeasurement first = measurement(1L, topic, radius, paper).value("0.92").unit("Earth radii").primary().build();
        TopicMeasurement second = measurement(2L, topic, mass, paper).value("0.69").unit("Earth masses").primary().build();
        givenTopicWith(List.of(first, second));

        assertThat(service().getBySlug("trappist-1e").keyProperties()).extracting(KeyPropertyDto::key)
                .containsExactly("planet_radius", "planet_mass");
    }

    @Test
    void absentUncertaintyAndValuesStayNullAndARealZeroStaysZero() {
        TopicMeasurement limit = measurement(1L, topic, radius, paper).value("0.085").unit("dimensionless")
                .limit(LimitFlag.UPPER).primary().build();
        TopicMeasurement zero = measurement(2L, topic, mass, paper).value("0").unit("Earth masses").primary().build();
        givenTopicWith(List.of(limit, zero));

        List<KeyPropertyDto> properties = service().getBySlug("trappist-1e").keyProperties();

        assertThat(properties.get(0).uncertainty()).isNull();
        assertThat(properties.get(0).limit()).isEqualTo(LimitFlag.UPPER);
        assertThat(properties.get(1).value()).isNotNull().isEqualByComparingTo("0");
    }

    @Test
    void reportsEachRowsOwnEvidenceLabelNotTheTopics() {
        givenTopicWith(List.of(measurement(1L, topic, radius, paper).value("0.92").unit("Earth radii")
                .label(EvidenceLabel.ESTABLISHED).primary().build()));

        TopicDetailDto detail = service().getBySlug("trappist-1e");

        assertThat(detail.evidenceLabel()).isEqualTo(EvidenceLabel.OBSERVED);
        assertThat(detail.keyProperties().get(0).evidenceLabel()).isEqualTo(EvidenceLabel.ESTABLISHED);
    }

    // ---- sources and timeline ----------------------------------------------------------------

    @Test
    void includesTheTopicsSourcesAndTimeline() {
        topic.getSources().add(paper);
        when(topics.findPublishedBySlug("trappist-1e")).thenReturn(Optional.of(topic));
        when(measurements.findCurrentPublishedByTopicId(topic.getId())).thenReturn(List.of());
        when(events.findTimelineByTopicId(topic.getId())).thenReturn(List.of(
                event(1L, topic, 2017, null, paper), event(2L, topic, null, LocalDate.of(2021, 1, 22), null)));

        TopicDetailDto detail = service().getBySlug("trappist-1e");

        assertThat(detail.sources()).extracting(SourceDto::referenceLabel).containsExactly("Agol et al. 2021");
        assertThat(detail.discoveryTimeline()).extracting(DiscoveryEventDto::year).containsExactly(2017, 2021);
        assertThat(detail.media()).isEmpty();
    }
}
