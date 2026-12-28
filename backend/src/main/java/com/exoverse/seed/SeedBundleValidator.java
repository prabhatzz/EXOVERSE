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
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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

    /**
     * Column sizes from {@code V1__core_schema.sql}, so a value that would not fit is refused
     * before any statement runs. VARCHAR sizes count characters; {@code topic.long_description}
     * is a TEXT column measured in UTF-8 bytes. A database test compares this table with the
     * migrated schema, so it cannot drift silently.
     */
    static final Map<String, Integer> COLUMN_LIMITS = Map.ofEntries(
            Map.entry("category.slug", 120), Map.entry("category.name", 120),
            Map.entry("property_definition.property_key", 80), Map.entry("property_definition.label", 120),
            Map.entry("property_definition.canonical_unit", 60), Map.entry("property_definition.description", 500),
            Map.entry("source.reference_label", 120), Map.entry("source.title", 500),
            Map.entry("source.publisher", 255), Map.entry("source.doi", 255), Map.entry("source.arxiv_id", 40),
            Map.entry("source.url", 1000), Map.entry("source.license_note", 500),
            Map.entry("topic.slug", 120), Map.entry("topic.name", 255), Map.entry("topic.short_description", 500),
            Map.entry("topic.long_description", 65535), Map.entry("topic.research_status_note", 255),
            Map.entry("topic_alias.alias", 255), Map.entry("discovery_event.description", 1000),
            Map.entry("topic_measurement.unit", 60), Map.entry("topic_measurement.value_text", 500),
            Map.entry("topic_measurement.original_value", 100), Map.entry("topic_measurement.original_unit", 60),
            Map.entry("topic_measurement.selection_note", 500));

    /** Columns whose limit is in bytes rather than characters. */
    private static final Set<String> BYTE_LIMITED = Set.of("topic.long_description");

    /** topic_measurement numbers are DECIMAL(24, 10): at most 14 integer digits and 10 decimal places. */
    static final int DECIMAL_SCALE = 10;
    static final int DECIMAL_INTEGER_DIGITS = 14;

    private SeedBundleValidator() {
    }

    /**
     * An approximation of MySQL's {@code utf8mb4_0900_ai_ci} comparison (accent- and
     * case-insensitive): two strings with the same key are the same value to a unique index.
     * It catches case and accent differences; a rarer collation equivalence it misses is still
     * stopped by the database's unique key and rolls the run back. A database test checks it
     * against the real collation.
     */
    static String collationKey(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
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
                requireCanonicalIdentifier(errors, source, identity);
            } catch (UnidentifiableSourceException e) {
                errors.add("source '" + source.referenceLabel() + "': " + e.getMessage());
            }
            checkSource(errors, source);
        }

        for (Category category : bundle.categories()) {
            if (!TOPIC_SLUG.matcher(category.slug()).matches()) {
                errors.add("category slug '" + category.slug() + "' must match ^[a-z0-9-]{1,120}$");
            }
            String what = "category '" + category.slug() + "'";
            limit(errors, what, "category.slug", category.slug());
            limit(errors, what, "category.name", category.name());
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
                if (property.noMeasurements()) {
                    errors.add(label + ": property '" + property.key() + "' has no measurements by owner decision");
                }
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
        limit(errors, label, "property_definition.property_key", property.key());
        limit(errors, label, "property_definition.label", property.label());
        limit(errors, label, "property_definition.canonical_unit", property.canonicalUnit());
        limit(errors, label, "property_definition.description", property.description());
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

    /**
     * The identifier that forms a source's identity (its DOI, else its arXiv id, else its URL) must
     * be written in the canonical form {@link SourceIdentity} reduces it to. The loader finds an
     * existing source by the stored column value, so a second spelling of the same identity (an
     * {@code arXiv:} prefix, a version suffix, an upper-case host, a trailing slash) would insert a
     * duplicate source row, and the relationship loader, which looks sources up by the canonical
     * value, could not find it.
     */
    private static void requireCanonicalIdentifier(List<String> errors, Source source, SourceIdentity identity) {
        String field = source.doi() != null ? "doi" : source.arxivId() != null ? "arxivId" : "url";
        String written = source.doi() != null ? source.doi() : source.arxivId() != null ? source.arxivId() : source.url();
        String canonical = identity.value().substring(identity.value().indexOf(':') + 1);
        if (!written.equals(canonical)) {
            errors.add("source '" + source.referenceLabel() + "': " + field + " '" + written
                    + "' is not in canonical form; write it as '" + canonical + "' (identity " + identity.value() + ")");
        }
    }

    private static void checkSource(List<String> errors, Source source) {
        String label = "source '" + source.referenceLabel() + "'";
        limit(errors, label, "source.reference_label", source.referenceLabel());
        limit(errors, label, "source.title", source.title());
        limit(errors, label, "source.publisher", source.publisher());
        limit(errors, label, "source.doi", source.doi());
        limit(errors, label, "source.arxiv_id", source.arxivId());
        limit(errors, label, "source.url", source.url());
        limit(errors, label, "source.license_note", source.licenseNote());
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
        limit(errors, label, "topic.slug", topic.slug());
        limit(errors, label, "topic.name", topic.name());
        limit(errors, label, "topic.short_description", topic.shortDescription());
        limit(errors, label, "topic.long_description", topic.longDescription());
        limit(errors, label, "topic.research_status_note", topic.researchStatusNote());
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
        Map<String, String> aliases = new HashMap<>();
        for (String alias : topic.aliases()) {
            limit(errors, label, "topic_alias.alias", alias);
            String earlier = aliases.put(collationKey(alias), alias);
            if (earlier != null && earlier.equals(alias)) {
                errors.add(label + ": duplicate alias '" + alias + "'");
            } else if (earlier != null) {
                errors.add(label + ": aliases '" + earlier + "' and '" + alias + "' differ only in case or accents, "
                        + "which MySQL's collation treats as the same value");
            }
        }
        // M4 curation checklist: each listed source must also be VERIFIED (requireVerifiedSource below)
        if (topic.sourceIdentities().isEmpty()) {
            errors.add(label + ": lists no sources (a published topic needs at least one VERIFIED source)");
        }
        Set<String> listed = new HashSet<>();
        for (String identity : topic.sourceIdentities()) {
            if (!listed.add(identity)) {
                errors.add(label + ": source " + identity + " is listed twice");
            }
            requireVerifiedSource(errors, label + " lists", identity, sources);
        }
        Map<String, String> eventKeys = new HashMap<>();
        for (Event event : topic.events()) {
            String eventLabel = label + " event '" + event.description() + "'";
            limit(errors, eventLabel, "discovery_event.description", event.description());
            // the loader finds an event by (year, type, description), compared like the database does
            String key = event.year() + "|" + event.type() + "|" + collationKey(event.description());
            String earlierEvent = eventKeys.put(key, event.description());
            if (earlierEvent != null) {
                errors.add(eventLabel + ": the same year, type and description as '" + earlierEvent
                        + "' (a duplicate, or a difference only in case or accents)");
            }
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
        limit(errors, label, "topic_measurement.unit", m.unit());
        limit(errors, label, "topic_measurement.value_text", m.valueText());
        limit(errors, label, "topic_measurement.original_value", m.originalValue());
        limit(errors, label, "topic_measurement.original_unit", m.originalUnit());
        limit(errors, label, "topic_measurement.selection_note", m.selectionNote());
        decimalFits(errors, label, "valueNumber", m.valueNumber());
        decimalFits(errors, label, "uncertaintyPlus", m.uncertaintyPlus());
        decimalFits(errors, label, "uncertaintyMinus", m.uncertaintyMinus());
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
                if (origin.fixtureFile() == null || origin.record() == null || origin.field() == null) {
                    errors.add(label + ": a fixture origin names the fixtureFile, the record (its refstr) and the "
                            + "field, so the value can be checked against the committed fixture");
                }
                if (origin.location() != null || origin.reason() != null) {
                    errors.add(label + ": a fixture origin has no paper location or reason");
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
                if (origin.fixtureFile() != null || origin.record() != null || origin.field() != null) {
                    errors.add(label + ": a paper origin names no fixture file, record or field");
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

    private static void limit(List<String> errors, String what, String column, String value) {
        if (value == null) {
            return;
        }
        boolean bytes = BYTE_LIMITED.contains(column);
        int size = bytes ? value.getBytes(StandardCharsets.UTF_8).length : value.codePointCount(0, value.length());
        int limit = COLUMN_LIMITS.get(column);
        if (size > limit) {
            errors.add(what + ": " + column + " is " + size + (bytes ? " bytes" : " characters")
                    + " but the column holds at most " + limit);
        }
    }

    /** MySQL rounds extra decimal places silently, which would store a different number than the hash covers. */
    private static void decimalFits(List<String> errors, String what, String name, BigDecimal value) {
        if (value == null) {
            return;
        }
        BigDecimal stripped = value.stripTrailingZeros();
        if (stripped.scale() > DECIMAL_SCALE) {
            errors.add(what + ": " + name + " has more than " + DECIMAL_SCALE
                    + " decimal places; MySQL would round it silently");
        }
        int integerDigits = stripped.precision() - stripped.scale();
        if (integerDigits > DECIMAL_INTEGER_DIGITS) {
            errors.add(what + ": " + name + " has more than " + DECIMAL_INTEGER_DIGITS + " integer digits");
        }
    }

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
