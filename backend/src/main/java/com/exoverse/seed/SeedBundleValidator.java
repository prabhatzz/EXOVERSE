package com.exoverse.seed;

import com.exoverse.seed.SeedBundle.Category;
import com.exoverse.seed.SeedBundle.Event;
import com.exoverse.seed.SeedBundle.Measurement;
import com.exoverse.seed.SeedBundle.Property;
import com.exoverse.seed.SeedBundle.Source;
import com.exoverse.seed.SeedBundle.Topic;
import com.exoverse.seed.SeedBundle.ZeroPolicy;
import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.MeasurementHash;
import com.exoverse.topics.domain.PublicationStatus;
import com.exoverse.topics.domain.SourceIdentity;
import com.exoverse.topics.domain.UnidentifiableSourceException;
import com.exoverse.topics.domain.ValueType;
import com.exoverse.topics.domain.VerificationStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Checks a parsed bundle without touching the database. All problems are collected, so a
 * reviewer sees every one at once.
 *
 * <p>These rules mirror and extend the schema's own CHECK constraints, so that a bad bundle is
 * refused before any statement runs. Zero is never rejected as a blanket rule: whether a zero is
 * a missing-value placeholder is decided per property by its {@link ZeroPolicy}.
 */
public final class SeedBundleValidator {

    private static final Pattern TOPIC_SLUG = Pattern.compile("^[a-z0-9-]{1,120}$");
    private static final Pattern PROPERTY_KEY = Pattern.compile("^[a-z0-9_]{1,80}$");
    private static final Pattern HEX64 = Pattern.compile("^[0-9a-f]{64}$");

    private SeedBundleValidator() {
    }

    /** @throws SeedBundleException listing every problem found */
    public static void validate(SeedBundle bundle) {
        List<String> errors = check(bundle);
        if (!errors.isEmpty()) {
            throw new SeedBundleException("The seed bundle is invalid:\n - " + String.join("\n - ", errors));
        }
    }

    public static List<String> check(SeedBundle bundle) {
        List<String> errors = new ArrayList<>();

        Map<String, Category> categories = index(errors, "category", bundle.categories(), Category::slug);
        Map<String, Property> properties = index(errors, "property", bundle.properties(), Property::key);
        Map<String, Topic> topics = index(errors, "topic", bundle.topics(), Topic::slug);

        Map<String, Source> sources = new LinkedHashMap<>();
        Map<String, SourceIdentity> identities = new HashMap<>();
        for (Source source : bundle.sources()) {
            try {
                SourceIdentity identity = SourceIdentity.of(source.doi(), source.arxivId(), source.url());
                if (sources.put(identity.value(), source) != null) {
                    errors.add("duplicate source identity " + identity.value());
                }
                identities.put(identity.value(), identity);
            } catch (UnidentifiableSourceException e) {
                errors.add("source '" + source.referenceLabel() + "': " + e.getMessage());
            }
            checkSource(errors, source);
        }

        for (Category category : bundle.categories()) {
            if (!TOPIC_SLUG.matcher(category.slug()).matches()) {
                errors.add("category slug '" + category.slug() + "' must match ^[a-z0-9-]{1,120}$");
            }
        }
        for (Property property : bundle.properties()) {
            checkProperty(errors, property);
        }
        for (Topic topic : bundle.topics()) {
            checkTopic(errors, topic, categories, sources);
        }

        Set<String> hashes = new HashSet<>();
        Map<String, Integer> primaries = new HashMap<>();
        for (Measurement measurement : bundle.measurements()) {
            String label = measurementLabel(measurement);
            Topic topic = topics.get(measurement.topicSlug());
            Property property = properties.get(measurement.propertyKey());
            Source source = sources.get(measurement.sourceIdentity());
            if (topic == null) {
                errors.add(label + ": unknown topic '" + measurement.topicSlug() + "'");
            }
            if (property == null) {
                errors.add(label + ": unknown property '" + measurement.propertyKey() + "'");
            }
            if (source == null) {
                errors.add(label + ": unknown source '" + measurement.sourceIdentity() + "'");
            }
            checkStatuses(errors, label, measurement, source);
            if (property != null) {
                checkValues(errors, label, measurement, property);
            }
            checkOrigin(errors, label, measurement);
            if (measurement.primary()) {
                if (property != null && property.noPrimary()) {
                    errors.add(label + ": property '" + property.key() + "' has no primary by owner decision");
                }
                if (primaries.merge(measurement.topicSlug() + "|" + measurement.propertyKey(), 1, Integer::sum) > 1) {
                    errors.add(label + ": a second primary for the same topic and property");
                }
            }
            SourceIdentity identity = identities.get(measurement.sourceIdentity());
            if (identity != null) {
                checkHash(errors, label, measurement, identity, hashes);
            }
        }
        return errors;
    }

    // ---- categories, properties, sources, topics ----------------------------------------------

    private static void checkProperty(List<String> errors, Property property) {
        String label = "property '" + property.key() + "'";
        if (!PROPERTY_KEY.matcher(property.key()).matches()) {
            errors.add(label + ": key must match ^[a-z0-9_]{1,80}$");
        }
        if (property.valueType() == ValueType.NUMBER && property.canonicalUnit() == null) {
            errors.add(label + ": a NUMBER property needs a canonical unit");
        }
        if (property.min() != null && property.max() != null && property.min().compareTo(property.max()) > 0) {
            errors.add(label + ": min is greater than max");
        }
    }

    private static void checkSource(List<String> errors, Source source) {
        String label = "source '" + source.referenceLabel() + "'";
        if ((source.publishedOn() == null) != (source.publishedOnPrecision() == null)) {
            errors.add(label + ": publishedOn and publishedOnPrecision must both be present or both absent");
        }
        if (source.publishedOn() != null && source.publishedOnPrecision() != null) {
            if (source.publishedOnPrecision() == DatePrecision.MONTH && source.publishedOn().getDayOfMonth() != 1) {
                errors.add(label + ": a MONTH-precision date is stored as the first of the month");
            }
            if (source.publishedOnPrecision() == DatePrecision.YEAR
                    && (source.publishedOn().getMonthValue() != 1 || source.publishedOn().getDayOfMonth() != 1)) {
                errors.add(label + ": a YEAR-precision date is stored as January 1");
            }
        }
    }

    private static void checkTopic(List<String> errors, Topic topic, Map<String, Category> categories,
            Map<String, Source> sources) {
        String label = "topic '" + topic.slug() + "'";
        if (!TOPIC_SLUG.matcher(topic.slug()).matches()) {
            errors.add(label + ": slug must match ^[a-z0-9-]{1,120}$");
        }
        if (!categories.containsKey(topic.categorySlug())) {
            errors.add(label + ": unknown category '" + topic.categorySlug() + "'");
        }
        if (topic.publicationStatus() != PublicationStatus.PUBLISHED) {
            errors.add(label + ": only approved, PUBLISHED topics are seeded (found " + topic.publicationStatus() + ")");
        }
        if (topic.researchStatusNote() != null && topic.researchStatus() == com.exoverse.topics.domain.ResearchStatus.NONE) {
            errors.add(label + ": a research status note needs a research status other than NONE");
        }
        Set<String> aliases = new HashSet<>();
        for (String alias : topic.aliases()) {
            if (!aliases.add(alias)) {
                errors.add(label + ": duplicate alias '" + alias + "'");
            }
        }
        Set<String> listed = new HashSet<>();
        for (String identity : topic.sourceIdentities()) {
            if (!listed.add(identity)) {
                errors.add(label + ": source " + identity + " is listed twice");
            }
            requireVerifiedSource(errors, label + " lists", identity, sources);
        }
        for (Event event : topic.events()) {
            String eventLabel = label + " event '" + event.description() + "'";
            if (event.year() == null && event.date() == null) {
                errors.add(eventLabel + ": needs a year or a date");
            }
            if (event.year() != null && event.date() != null && event.year() != event.date().getYear()) {
                errors.add(eventLabel + ": the year and the date disagree");
            }
            if (event.sourceIdentity() != null) {
                requireVerifiedSource(errors, eventLabel + " cites", event.sourceIdentity(), sources);
            }
        }
    }

    private static void requireVerifiedSource(List<String> errors, String what, String identity,
            Map<String, Source> sources) {
        Source source = sources.get(identity);
        if (source == null) {
            errors.add(what + " an unknown source " + identity);
        } else if (source.verificationStatus() != VerificationStatus.VERIFIED) {
            errors.add(what + " source " + identity + ", which is " + source.verificationStatus() + " (a published "
                    + "topic needs VERIFIED sources)");
        }
    }

    // ---- measurements -------------------------------------------------------------------------

    private static void checkStatuses(List<String> errors, String label, Measurement m, Source source) {
        if (m.publicationStatus() != PublicationStatus.PUBLISHED) {
            errors.add(label + ": only approved, PUBLISHED measurements are seeded (found " + m.publicationStatus()
                    + ")");
        }
        if (m.publicationStatus() == PublicationStatus.PUBLISHED && m.verificationStatus() != VerificationStatus.VERIFIED) {
            errors.add(label + ": a published measurement must be VERIFIED (found " + m.verificationStatus() + ")");
        }
        if (source != null && source.verificationStatus() != VerificationStatus.VERIFIED) {
            errors.add(label + ": its source is " + source.verificationStatus() + ", not VERIFIED");
        }
        if (m.publishedAt() == null) {
            errors.add(label + ": publishedAt is required for a published measurement");
        }
    }

    private static void checkValues(List<String> errors, String label, Measurement m, Property property) {
        boolean hasNumber = m.valueNumber() != null;
        boolean hasText = m.valueText() != null;
        if (hasNumber == hasText) {
            errors.add(label + ": exactly one of valueNumber and valueText is required");
        }
        if (property.valueType() == ValueType.NUMBER && !hasNumber) {
            errors.add(label + ": property '" + property.key() + "' is numeric and needs valueNumber");
        }
        if (property.valueType() == ValueType.TEXT && !hasText) {
            errors.add(label + ": property '" + property.key() + "' is text and needs valueText");
        }
        if (hasNumber) {
            if (m.unit() == null) {
                errors.add(label + ": a numeric value needs a unit");
            } else if (!m.unit().equals(property.canonicalUnit())) {
                if (m.conversion() == null) {
                    errors.add(label + ": unit '" + m.unit() + "' differs from the canonical unit '"
                            + property.canonicalUnit() + "' and no approved conversion is recorded");
                } else if (m.originalValue() == null || m.originalUnit() == null) {
                    errors.add(label + ": a converted value must keep originalValue and originalUnit");
                }
            }
            checkRange(errors, label, m.valueNumber(), property);
            if (m.valueNumber().signum() == 0 && property.valueZeroPolicy() == ZeroPolicy.INVALID) {
                errors.add(label + ": zero is not a valid value for '" + property.key() + "' (a missing-value placeholder)");
            }
        }
        for (BigDecimal uncertainty : new BigDecimal[] {m.uncertaintyPlus(), m.uncertaintyMinus()}) {
            if (uncertainty == null) {
                continue;
            }
            if (uncertainty.signum() < 0) {
                errors.add(label + ": uncertainties are non-negative magnitudes");
            }
            if (uncertainty.signum() == 0 && property.uncertaintyZeroPolicy() == ZeroPolicy.INVALID) {
                errors.add(label + ": a zero uncertainty is not valid for '" + property.key() + "'");
            }
        }
        if (m.limitFlag() != LimitFlag.NONE && (m.uncertaintyPlus() != null || m.uncertaintyMinus() != null)) {
            errors.add(label + ": a limit (" + m.limitFlag() + ") carries no uncertainty");
        }
    }

    private static void checkRange(List<String> errors, String label, BigDecimal value, Property property) {
        if (property.min() != null) {
            int c = value.compareTo(property.min());
            if (c < 0 || (c == 0 && !property.minInclusive())) {
                errors.add(label + ": value " + value.toPlainString() + " is below the valid range of '"
                        + property.key() + "'");
            }
        }
        if (property.max() != null) {
            int c = value.compareTo(property.max());
            if (c > 0 || (c == 0 && !property.maxInclusive())) {
                errors.add(label + ": value " + value.toPlainString() + " is above the valid range of '"
                        + property.key() + "'");
            }
        }
    }

    private static void checkOrigin(List<String> errors, String label, Measurement m) {
        SeedBundle.Origin origin = m.origin();
        switch (origin.type()) {
            case "fixture" -> {
                if (origin.field() == null) {
                    errors.add(label + ": a fixture origin names the fixture field");
                }
                if (m.rawSha256() == null || !HEX64.matcher(m.rawSha256()).matches()) {
                    errors.add(label + ": a fixture row needs rawSha256 (64 lowercase hex characters)");
                }
                if (m.retrievedAt() == null) {
                    errors.add(label + ": a fixture row needs retrievedAt");
                }
            }
            case "paper" -> {
                if (origin.location() == null || origin.reason() == null) {
                    errors.add(label + ": a paper origin needs the location in the paper and the reason it differs"
                            + " from the archive");
                }
                if (m.rawSha256() != null || m.retrievedAt() != null) {
                    errors.add(label + ": a paper-sourced row has no archive checksum or retrieval time");
                }
            }
            default -> errors.add(label + ": origin type must be 'fixture' or 'paper' (found '" + origin.type() + "')");
        }
    }

    private static void checkHash(List<String> errors, String label, Measurement m, SourceIdentity identity,
            Set<String> hashes) {
        String computed = MeasurementHash.compute(new MeasurementHash.Fields(
                m.topicSlug(), m.propertyKey(), identity, m.valueNumber(), m.valueText(), m.unit(),
                m.uncertaintyPlus(), m.uncertaintyMinus(), m.limitFlag(), m.originalValue(), m.originalUnit()));
        if (!computed.equals(m.expectedHash())) {
            errors.add(label + ": expectedHash does not match the recomputed measurement hash");
        }
        if (!hashes.add(computed)) {
            errors.add(label + ": duplicate measurement (same hash as another row in the bundle)");
        }
    }

    // ---- helpers ------------------------------------------------------------------------------

    private static <T> Map<String, T> index(List<String> errors, String what, List<T> items,
            java.util.function.Function<T, String> key) {
        Map<String, T> index = new LinkedHashMap<>();
        for (T item : items) {
            if (index.put(key.apply(item), item) != null) {
                errors.add("duplicate " + what + " '" + key.apply(item) + "'");
            }
        }
        return index;
    }

    private static String measurementLabel(Measurement m) {
        return "measurement " + m.topicSlug() + " / " + m.propertyKey() + " / " + m.sourceIdentity();
    }
}
