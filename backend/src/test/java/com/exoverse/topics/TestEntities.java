package com.exoverse.topics;

import com.exoverse.topics.domain.Category;
import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.topics.domain.DiscoveryEvent;
import com.exoverse.topics.domain.EventType;
import com.exoverse.topics.domain.EvidenceLabel;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.PropertyDefinition;
import com.exoverse.topics.domain.PublicationStatus;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.domain.Source;
import com.exoverse.topics.domain.SourceType;
import com.exoverse.topics.domain.Topic;
import com.exoverse.topics.domain.TopicMeasurement;
import com.exoverse.topics.domain.ValueKind;
import com.exoverse.topics.domain.ValueType;
import com.exoverse.topics.domain.VerificationStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import org.springframework.beans.BeanUtils;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Builds read-only entities for unit tests that must not touch a database. The entities have no
 * public constructors or setters (they are read-only in M3), so fields are set by reflection.
 */
public final class TestEntities {

    private TestEntities() {
    }

    private static <T> T create(Class<T> type, Object... fieldValues) {
        T instance = BeanUtils.instantiateClass(type);
        for (int i = 0; i < fieldValues.length; i += 2) {
            ReflectionTestUtils.setField(instance, (String) fieldValues[i], fieldValues[i + 1]);
        }
        return instance;
    }

    public static Category category(String slug, String name) {
        return create(Category.class, "id", 1L, "slug", slug, "name", name, "displayOrder", 0);
    }

    public static Topic topic(long id, String slug, Category category) {
        return create(Topic.class, "id", id, "slug", slug, "name", "Name of " + slug, "category", category,
                "evidenceLabel", EvidenceLabel.OBSERVED, "researchStatus", ResearchStatus.NONE,
                "publicationStatus", PublicationStatus.PUBLISHED, "sources", new LinkedHashSet<Source>());
    }

    public static Topic topic(String slug) {
        return topic(1L, slug, category("exoplanets-life", "Exoplanets & Search for Life"));
    }

    public static Source source(long id, String label, String doi) {
        return create(Source.class, "id", id, "referenceLabel", label, "title", "Title of " + label,
                "sourceType", SourceType.JOURNAL_ARTICLE, "doi", doi,
                "verificationStatus", VerificationStatus.VERIFIED);
    }

    public static Source sourceWithDate(long id, String label, String doi, LocalDate published, DatePrecision precision) {
        Source source = source(id, label, doi);
        ReflectionTestUtils.setField(source, "publishedOn", published);
        ReflectionTestUtils.setField(source, "publishedOnPrecision", precision);
        return source;
    }

    public static PropertyDefinition property(long id, String key, String label, String unit, int displayOrder) {
        return create(PropertyDefinition.class, "id", id, "key", key, "label", label, "canonicalUnit", unit,
                "valueType", ValueType.NUMBER, "displayOrder", displayOrder);
    }

    public static DiscoveryEvent event(long id, Topic topic, Integer year, LocalDate date, Source source) {
        return create(DiscoveryEvent.class, "id", id, "topic", topic, "eventYear", year, "eventDate", date,
                "eventType", EventType.DETECTION, "description", "Event " + id, "source", source);
    }

    public static MeasurementBuilder measurement(long id, Topic topic, PropertyDefinition property, Source source) {
        return new MeasurementBuilder(id, topic, property, source);
    }

    /** Fluent builder for a published, verified measurement with sensible defaults. */
    public static final class MeasurementBuilder {

        private final TopicMeasurement measurement;

        private MeasurementBuilder(long id, Topic topic, PropertyDefinition property, Source source) {
            this.measurement = create(TopicMeasurement.class, "id", id, "topic", topic, "property", property,
                    "source", source, "limitFlag", LimitFlag.NONE, "valueKind", ValueKind.MEASURED,
                    "evidenceLabel", EvidenceLabel.OBSERVED, "verificationStatus", VerificationStatus.VERIFIED,
                    "publicationStatus", PublicationStatus.PUBLISHED, "primary", false);
        }

        private MeasurementBuilder set(String field, Object value) {
            ReflectionTestUtils.setField(measurement, field, value);
            return this;
        }

        public MeasurementBuilder value(String number) {
            return set("valueNumber", number == null ? null : new BigDecimal(number));
        }

        public MeasurementBuilder text(String text) {
            return set("valueText", text);
        }

        public MeasurementBuilder unit(String unit) {
            return set("unit", unit);
        }

        public MeasurementBuilder plus(String number) {
            return set("uncertaintyPlus", number == null ? null : new BigDecimal(number));
        }

        public MeasurementBuilder minus(String number) {
            return set("uncertaintyMinus", number == null ? null : new BigDecimal(number));
        }

        public MeasurementBuilder limit(LimitFlag limit) {
            return set("limitFlag", limit);
        }

        public MeasurementBuilder kind(ValueKind kind) {
            return set("valueKind", kind);
        }

        public MeasurementBuilder label(EvidenceLabel label) {
            return set("evidenceLabel", label);
        }

        public MeasurementBuilder primary() {
            return set("primary", true);
        }

        public TopicMeasurement build() {
            return measurement;
        }
    }
}
