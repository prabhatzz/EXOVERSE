package com.exoverse.seed;

import com.exoverse.seed.SeedBundle.Approval;
import com.exoverse.seed.SeedBundle.Category;
import com.exoverse.seed.SeedBundle.Conversion;
import com.exoverse.seed.SeedBundle.Event;
import com.exoverse.seed.SeedBundle.Measurement;
import com.exoverse.seed.SeedBundle.Origin;
import com.exoverse.seed.SeedBundle.Property;
import com.exoverse.seed.SeedBundle.Source;
import com.exoverse.seed.SeedBundle.Topic;
import com.exoverse.seed.SeedBundle.ZeroPolicy;
import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.topics.domain.EventType;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.PublicationStatus;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.domain.SourceType;
import com.exoverse.topics.domain.ValueKind;
import com.exoverse.topics.domain.ValueType;
import com.exoverse.topics.domain.VerificationStatus;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reads a seed bundle directory ({@code bundle.json} and {@code measurements.json}) into a
 * {@link SeedBundle}. The reader is strict by design:
 *
 * <ul>
 *   <li>an unknown field is an error, so a bundle cannot smuggle in data the loader does not
 *       know about (media, relationships, an external record id, a dataset id, ...);
 *   <li>a reviewer-set field that is missing is an error, never a default;
 *   <li>decimals must be JSON strings (exact digits, no floating point), and a blank string is
 *       an error rather than a zero or an empty value.
 * </ul>
 */
public final class SeedBundleReader {

    public static final String BUNDLE_FILE = "bundle.json";
    public static final String MEASUREMENTS_FILE = "measurements.json";

    /**
     * Duplicate keys are rejected: by default Jackson keeps the last one silently, so a bundle
     * could carry {@code "verificationStatus": "UNVERIFIED"} and a later {@code "VERIFIED"} and a
     * reviewer reading the first would approve something the loader does not read.
     */
    private static final JsonMapper MAPPER = JsonMapper.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .build();

    private SeedBundleReader() {
    }

    public static SeedBundle read(Path directory) {
        byte[] bundleBytes = bytes(directory.resolve(BUNDLE_FILE));
        byte[] measurementBytes = bytes(directory.resolve(MEASUREMENTS_FILE));

        Fields root = Fields.of(parse(bundleBytes, BUNDLE_FILE), BUNDLE_FILE);
        String version = root.string("bundleVersion");
        List<Category> categories = root.objects("categories").stream().map(SeedBundleReader::category).toList();
        List<Property> properties = root.objects("properties").stream().map(SeedBundleReader::property).toList();
        List<Source> sources = root.objects("sources").stream().map(SeedBundleReader::source).toList();
        List<Topic> topics = root.objects("topics").stream().map(SeedBundleReader::topic).toList();
        root.done();

        Fields measurementRoot = Fields.of(parse(measurementBytes, MEASUREMENTS_FILE), MEASUREMENTS_FILE);
        String measurementVersion = measurementRoot.string("bundleVersion");
        if (!version.equals(measurementVersion)) {
            throw new SeedBundleException("bundleVersion differs between " + BUNDLE_FILE + " (" + version + ") and "
                    + MEASUREMENTS_FILE + " (" + measurementVersion + ")");
        }
        List<Measurement> measurements =
                measurementRoot.objects("measurements").stream().map(SeedBundleReader::measurement).toList();
        measurementRoot.done();

        return new SeedBundle(version, checksum(bundleBytes, measurementBytes), categories, properties, sources,
                topics, measurements);
    }

    // ---- records ------------------------------------------------------------------------------

    private static Approval approval(Fields parent) {
        Fields f = parent.object("approval");
        Approval approval = new Approval(f.string("reference"), f.date("date", true));
        f.done();
        return approval;
    }

    private static Category category(Fields f) {
        Category category = new Category(f.string("slug"), f.string("name"), f.requiredInteger("displayOrder"));
        f.done();
        return category;
    }

    private static Property property(Fields f) {
        Property property = new Property(
                f.string("key"),
                f.string("label"),
                f.optString("canonicalUnit"),
                f.enumValue("valueType", ValueType.class),
                f.requiredInteger("displayOrder"),
                f.optString("description"),
                f.enumValue("valueZeroPolicy", ZeroPolicy.class),
                f.enumValue("uncertaintyZeroPolicy", ZeroPolicy.class),
                f.decimal("min"),
                f.bool("minInclusive", true),
                f.decimal("max"),
                f.bool("maxInclusive", true),
                f.bool("noPrimary", true),
                f.bool("noMeasurements", true));
        f.done();
        return property;
    }

    private static Source source(Fields f) {
        Source source = new Source(
                f.string("referenceLabel"),
                f.string("title"),
                f.optString("publisher"),
                f.enumValue("sourceType", SourceType.class),
                f.optString("doi"),
                f.optString("arxivId"),
                f.optString("url"),
                f.date("retrievedOn", false),
                f.date("publishedOn", false),
                f.optEnum("publishedOnPrecision", DatePrecision.class),
                f.optString("licenseNote"),
                f.enumValue("verificationStatus", VerificationStatus.class),
                approval(f));
        f.done();
        return source;
    }

    private static Event event(Fields f) {
        Event event = new Event(
                f.optInteger("year"),
                f.date("date", false),
                f.enumValue("type", EventType.class),
                f.string("description"),
                f.optString("sourceIdentity"));
        f.done();
        return event;
    }

    private static Topic topic(Fields f) {
        Topic topic = new Topic(
                f.string("slug"),
                f.string("name"),
                f.string("categorySlug"),
                f.optString("shortDescription"),
                f.optString("longDescription"),
                f.enumValue("evidenceLabel", EvidenceLabel.class),
                f.enumValue("researchStatus", ResearchStatus.class),
                f.optString("researchStatusNote"),
                f.enumValue("publicationStatus", PublicationStatus.class),
                f.strings("aliases"),
                f.strings("sourceIdentities"),
                f.objects("events").stream().map(SeedBundleReader::event).toList(),
                approval(f));
        f.done();
        return topic;
    }

    private static Origin origin(Fields parent) {
        Fields f = parent.object("origin");
        Origin origin = new Origin(f.string("type"), f.optString("fixtureFile"), f.optString("record"),
                f.optString("field"), f.optString("location"), f.optString("reason"));
        f.done();
        return origin;
    }

    private static Conversion conversion(Fields parent) {
        if (!parent.has("conversion")) {
            return null;
        }
        Fields f = parent.object("conversion");
        Conversion conversion = new Conversion(f.string("constant"), f.string("basis"));
        f.done();
        return conversion;
    }

    private static Measurement measurement(Fields f) {
        Measurement measurement = new Measurement(
                f.string("topicSlug"),
                f.string("propertyKey"),
                f.string("sourceIdentity"),
                f.decimal("valueNumber"),
                f.optString("valueText"),
                f.optString("unit"),
                f.decimal("uncertaintyPlus"),
                f.decimal("uncertaintyMinus"),
                f.enumValue("limitFlag", LimitFlag.class),
                f.optString("originalValue"),
                f.optString("originalUnit"),
                f.enumValue("valueKind", ValueKind.class),
                f.enumValue("evidenceLabel", EvidenceLabel.class),
                f.enumValue("verificationStatus", VerificationStatus.class),
                f.enumValue("publicationStatus", PublicationStatus.class),
                f.bool("primary", true),
                f.optString("selectionNote"),
                f.string("expectedHash"),
                f.dateTime("publishedAt"),
                f.dateTime("retrievedAt"),
                f.optString("rawSha256"),
                origin(f),
                conversion(f),
                approval(f));
        f.done();
        return measurement;
    }

    // ---- files --------------------------------------------------------------------------------

    static byte[] bytes(Path file) {
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new SeedBundleException("Cannot read " + file + ": " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> parse(byte[] content, String name) {
        try {
            Object parsed = MAPPER.readValue(new String(content, StandardCharsets.UTF_8), Object.class);
            if (!(parsed instanceof Map<?, ?> map)) {
                throw new SeedBundleException(name + " must contain a JSON object at the top level");
            }
            return (Map<String, Object>) map;
        } catch (JacksonException e) {
            throw new SeedBundleException(name + " is not valid JSON: " + e.getOriginalMessage(), e);
        }
    }

    static String checksum(byte[]... parts) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (byte[] part : parts) {
                digest.update(part);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the JDK", e);
        }
    }

    // ---- strict field access ------------------------------------------------------------------

    /** A JSON object that remembers which keys were read, so leftovers can be rejected. */
    static final class Fields {

        private final Map<String, Object> map;
        private final String path;
        private final Set<String> used = new HashSet<>();

        private Fields(Map<String, Object> map, String path) {
            this.map = map;
            this.path = path;
        }

        @SuppressWarnings("unchecked")
        static Fields of(Object value, String path) {
            if (!(value instanceof Map<?, ?> map)) {
                throw new SeedBundleException(path + " must be a JSON object");
            }
            return new Fields((Map<String, Object>) map, path);
        }

        boolean has(String key) {
            used.add(key);
            return map.get(key) != null;
        }

        void done() {
            for (String key : map.keySet()) {
                if (!used.contains(key)) {
                    throw new SeedBundleException(path + ": unknown field '" + key + "'");
                }
            }
        }

        private Object raw(String key) {
            used.add(key);
            return map.get(key);
        }

        private String where(String key) {
            return path + "." + key;
        }

        String string(String key) {
            String value = optString(key);
            if (value == null) {
                throw new SeedBundleException(where(key) + " is required");
            }
            return value;
        }

        String optString(String key) {
            Object value = raw(key);
            if (value == null) {
                return null;
            }
            if (!(value instanceof String text)) {
                throw new SeedBundleException(where(key) + " must be a string");
            }
            if (text.isBlank()) {
                throw new SeedBundleException(where(key) + " must not be blank (use null for an absent value)");
            }
            return text;
        }

        BigDecimal decimal(String key) {
            Object value = raw(key);
            if (value == null) {
                return null;
            }
            if (!(value instanceof String text) || text.isBlank()) {
                throw new SeedBundleException(where(key) + " must be a decimal written as a JSON string, or null");
            }
            try {
                return new BigDecimal(text.trim());
            } catch (NumberFormatException e) {
                throw new SeedBundleException(where(key) + " is not a decimal number: " + text);
            }
        }

        boolean bool(String key, boolean required) {
            Object value = raw(key);
            if (value == null) {
                if (required) {
                    throw new SeedBundleException(where(key) + " is required");
                }
                return false;
            }
            if (!(value instanceof Boolean flag)) {
                throw new SeedBundleException(where(key) + " must be true or false");
            }
            return flag;
        }

        /** An integer that must be written explicitly; there is no silent default. */
        int requiredInteger(String key) {
            Integer value = optInteger(key);
            if (value == null) {
                throw new SeedBundleException(where(key) + " is required");
            }
            return value;
        }

        Integer optInteger(String key) {
            Object value = raw(key);
            if (value == null) {
                return null;
            }
            if (!(value instanceof Integer number)) {
                throw new SeedBundleException(where(key) + " must be an integer");
            }
            return number;
        }

        LocalDate date(String key, boolean required) {
            String text = required ? string(key) : optString(key);
            if (text == null) {
                return null;
            }
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                throw new SeedBundleException(where(key) + " is not an ISO date (yyyy-mm-dd): " + text);
            }
        }

        /** Optional ISO local date-time, read as UTC (the database runs at +00:00). */
        LocalDateTime dateTime(String key) {
            String text = optString(key);
            if (text == null) {
                return null;
            }
            try {
                return LocalDateTime.parse(text);
            } catch (DateTimeParseException e) {
                throw new SeedBundleException(where(key) + " is not an ISO date-time (yyyy-mm-ddThh:mm:ss): " + text);
            }
        }

        <E extends Enum<E>> E enumValue(String key, Class<E> type) {
            E value = optEnum(key, type);
            if (value == null) {
                throw new SeedBundleException(where(key) + " is required (one of "
                        + List.of(type.getEnumConstants()) + ")");
            }
            return value;
        }

        <E extends Enum<E>> E optEnum(String key, Class<E> type) {
            String text = optString(key);
            if (text == null) {
                return null;
            }
            try {
                return Enum.valueOf(type, text);
            } catch (IllegalArgumentException e) {
                throw new SeedBundleException(where(key) + " has an unknown value '" + text + "' (one of "
                        + List.of(type.getEnumConstants()) + ")");
            }
        }

        Fields object(String key) {
            Object value = raw(key);
            if (value == null) {
                throw new SeedBundleException(where(key) + " is required");
            }
            return Fields.of(value, where(key));
        }

        List<Fields> objects(String key) {
            Object value = raw(key);
            if (!(value instanceof List<?> list)) {
                throw new SeedBundleException(where(key) + " must be a JSON array");
            }
            List<Fields> result = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                result.add(Fields.of(list.get(i), where(key) + "[" + i + "]"));
            }
            return result;
        }

        List<String> strings(String key) {
            Object value = raw(key);
            if (!(value instanceof List<?> list)) {
                throw new SeedBundleException(where(key) + " must be a JSON array");
            }
            List<String> result = new ArrayList<>();
            for (Object item : list) {
                if (!(item instanceof String text) || text.isBlank()) {
                    throw new SeedBundleException(where(key) + " must contain only non-blank strings");
                }
                result.add(text);
            }
            return result;
        }
    }
}
