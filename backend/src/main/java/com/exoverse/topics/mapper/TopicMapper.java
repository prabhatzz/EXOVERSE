package com.exoverse.topics.mapper;

import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import com.exoverse.topics.api.dto.Agreement;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.api.dto.DiscoveryEventDto;
import com.exoverse.topics.api.dto.KeyPropertyDto;
import com.exoverse.topics.api.dto.ReferenceDto;
import com.exoverse.topics.api.dto.SourceDto;
import com.exoverse.topics.api.dto.TopicDetailDto;
import com.exoverse.topics.api.dto.UncertaintyDto;
import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.topics.domain.DiscoveryEvent;
import com.exoverse.topics.domain.Source;
import com.exoverse.topics.domain.Topic;
import com.exoverse.topics.domain.TopicMeasurement;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * Pure mapping from entities to the public DTOs; no entity or database id leaves this class.
 * Absent values stay null. Numbers lose database padding ({@code 0.9200000000} becomes
 * {@code 0.92}) so the API never shows false precision.
 */
@Component
public class TopicMapper {

    public TopicDetailDto toDetail(Topic topic, List<KeyPropertyDto> keyProperties, List<DiscoveryEvent> events,
            @Nullable ExperienceSummaryDto experience) {
        return new TopicDetailDto(
                topic.getSlug(),
                topic.getName(),
                new CategoryDto(topic.getCategory().getSlug(), topic.getCategory().getName()),
                topic.getEvidenceLabel(),
                topic.getResearchStatus(),
                topic.getResearchStatusNote(),
                topic.getShortDescription(),
                topic.getLongDescription(),
                keyProperties,
                events.stream().map(this::toEvent).toList(),
                topic.getSources().stream().map(this::toSource).toList(),
                List.of(),
                experience);
    }

    /** The primary measurement of a property, with the number of current published rows. */
    public KeyPropertyDto toKeyProperty(TopicMeasurement primary, int measurementCount) {
        return new KeyPropertyDto(
                primary.getProperty().getKey(),
                primary.getProperty().getLabel(),
                plain(primary.getValueNumber()),
                primary.getValueText(),
                primary.getUnit(),
                toUncertainty(primary.getUncertaintyPlus(), primary.getUncertaintyMinus()),
                primary.getLimitFlag(),
                primary.getValueKind(),
                primary.getEvidenceLabel(),
                toReference(primary.getSource()),
                measurementCount,
                measurementCount == 1 ? Agreement.SINGLE : null);
    }

    public ReferenceDto toReference(Source source) {
        return new ReferenceDto(
                source.getReferenceLabel(),
                source.getDoi(),
                source.getArxivId(),
                source.getUrl(),
                formatPublicationDate(source.getPublishedOn(), source.getPublishedOnPrecision()),
                source.getPublishedOnPrecision());
    }

    public SourceDto toSource(Source source) {
        return new SourceDto(
                source.getReferenceLabel(),
                source.getTitle(),
                source.getSourceType(),
                source.getPublisher(),
                source.getDoi(),
                source.getArxivId(),
                source.getUrl(),
                formatPublicationDate(source.getPublishedOn(), source.getPublishedOnPrecision()),
                source.getPublishedOnPrecision(),
                source.getRetrievedOn(),
                source.getVerificationStatus());
    }

    public DiscoveryEventDto toEvent(DiscoveryEvent event) {
        Integer year = event.getEventYear() != null ? event.getEventYear() : event.getEventDate().getYear();
        return new DiscoveryEventDto(
                year,
                event.getEventDate(),
                event.getEventType(),
                event.getDescription(),
                event.getSource() == null ? null : toReference(event.getSource()));
    }

    /**
     * Writes a stored publication date at its true precision: "2017", "2017-02" or "2017-02-23".
     * The database stores YEAR as January 1 and MONTH as the first of the month; the filler
     * day is never shown.
     */
    public static String formatPublicationDate(LocalDate date, DatePrecision precision) {
        if (date == null || precision == null) {
            return null;
        }
        return switch (precision) {
            case YEAR -> String.valueOf(date.getYear());
            case MONTH -> "%04d-%02d".formatted(date.getYear(), date.getMonthValue());
            case DAY -> date.toString();
        };
    }

    private static UncertaintyDto toUncertainty(BigDecimal plus, BigDecimal minus) {
        if (plus == null && minus == null) {
            return null;
        }
        return new UncertaintyDto(plain(plus), plain(minus));
    }

    /** Removes trailing zeros without switching to exponent notation; null stays null. */
    private static BigDecimal plain(BigDecimal value) {
        if (value == null) {
            return null;
        }
        if (value.signum() == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }
}
