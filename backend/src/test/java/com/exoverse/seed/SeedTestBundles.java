package com.exoverse.seed;

import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.MeasurementHash;
import com.exoverse.topics.domain.SourceIdentity;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.json.JsonMapper;

/**
 * Builds clearly <b>synthetic</b> seed bundles for tests. Nothing here is scientific data: names,
 * DOIs and numbers are invented ("synthetic-world", DOI prefix 10.9999) so they can never be
 * mistaken for approved TRAPPIST-1e content.
 */
final class SeedTestBundles {

    static final String DOI_A = "10.9999/synthetic.a";
    static final String DOI_B = "10.9999/synthetic.b";
    static final String ID_A = "doi:" + DOI_A;
    static final String ID_B = "doi:" + DOI_B;
    /** Synthetic: new-style arXiv ids began in 2007, so a 9912 (December 1999) one cannot exist. */
    static final String ARXIV_C = "9912.00001";
    static final String URL_D = "https://example.org/synthetic-source-d";
    static final String ID_C = "arxiv:" + ARXIV_C;
    static final String ID_D = "url:" + URL_D;

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private SeedTestBundles() {
    }

    /** The two JSON documents of a bundle, as mutable maps. */
    static final class Bundle {

        final Map<String, Object> bundle = new LinkedHashMap<>();
        final Map<String, Object> measurements = new LinkedHashMap<>();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> list(String key) {
            Object value = bundle.containsKey(key) ? bundle.get(key) : measurements.get(key);
            return (List<Map<String, Object>>) value;
        }

        Map<String, Object> topic() {
            return list("topics").get(0);
        }

        Map<String, Object> source(int index) {
            return list("sources").get(index);
        }

        Map<String, Object> property(String key) {
            return list("properties").stream().filter(p -> key.equals(p.get("key"))).findFirst().orElseThrow();
        }

        Map<String, Object> measurement(int index) {
            return list("measurements").get(index);
        }

        void addMeasurement(Map<String, Object> measurement) {
            list("measurements").add(measurement);
        }

        /** Recomputes the expected hash of one measurement from its current fields. */
        void rehash(Map<String, Object> m) {
            m.put("expectedHash", hashOf(m));
        }

        void rehashAll() {
            list("measurements").forEach(this::rehash);
        }

        Path write(Path directory) {
            try {
                Files.createDirectories(directory);
                Files.writeString(directory.resolve(SeedBundleReader.BUNDLE_FILE), MAPPER.writeValueAsString(bundle));
                Files.writeString(directory.resolve(SeedBundleReader.MEASUREMENTS_FILE),
                        MAPPER.writeValueAsString(measurements));
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            return directory;
        }

        SeedBundle read(Path directory) {
            return SeedBundleReader.read(write(directory));
        }
    }

    static Map<String, Object> map(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], pairs[i + 1]);
        }
        return map;
    }

    static Map<String, Object> approval() {
        return map("reference", "synthetic selection record, section 1", "date", "2026-01-01");
    }

    static String hashOf(Map<String, Object> m) {
        String identity = (String) m.get("sourceIdentity");
        String value = identity.substring(identity.indexOf(':') + 1);
        SourceIdentity source = identity.startsWith("doi:") ? SourceIdentity.of(value, null, null)
                : identity.startsWith("arxiv:") ? SourceIdentity.of(null, value, null)
                : SourceIdentity.of(null, null, value);
        return MeasurementHash.compute(new MeasurementHash.Fields(
                (String) m.get("topicSlug"), (String) m.get("propertyKey"), source,
                decimal(m.get("valueNumber")), (String) m.get("valueText"), (String) m.get("unit"),
                decimal(m.get("uncertaintyPlus")), decimal(m.get("uncertaintyMinus")),
                LimitFlag.valueOf((String) m.get("limitFlag")), (String) m.get("originalValue"),
                (String) m.get("originalUnit")));
    }

    private static BigDecimal decimal(Object value) {
        return value == null ? null : new BigDecimal((String) value);
    }

    static Map<String, Object> paperMeasurement(String property, String sourceIdentity, String value, String unit,
            boolean primary) {
        return measurement(property, sourceIdentity, value, unit, primary,
                map("type", "paper", "fixtureFile", null, "record", null, "field", null,
                        "location", "Table 1 (synthetic)", "reason", "synthetic value for tests"), null, null);
    }

    /** A fixture-origin origin block pointing into the synthetic fixture. */
    static Map<String, Object> fixtureOrigin(String record, String field) {
        return map("type", "fixture", "fixtureFile", SeedTestFixtures.FILE, "record", record, "field", field,
                "location", null, "reason", null);
    }

    static Map<String, Object> measurement(String property, String sourceIdentity, String value, String unit,
            boolean primary, Map<String, Object> origin, String retrievedAt, String rawSha256) {
        Map<String, Object> m = map(
                "topicSlug", "synthetic-world",
                "propertyKey", property,
                "sourceIdentity", sourceIdentity,
                "valueNumber", value,
                "valueText", null,
                "unit", unit,
                "uncertaintyPlus", null,
                "uncertaintyMinus", null,
                "limitFlag", "NONE",
                "originalValue", null,
                "originalUnit", null,
                "valueKind", "MEASURED",
                "evidenceLabel", "ESTABLISHED",
                "verificationStatus", "VERIFIED",
                "publicationStatus", "PUBLISHED",
                "primary", primary,
                "selectionNote", null,
                "expectedHash", "",
                "publishedAt", "2026-01-01T00:00:00",
                "retrievedAt", retrievedAt,
                "rawSha256", rawSha256,
                "origin", origin,
                "approval", approval());
        m.put("expectedHash", hashOf(m));
        return m;
    }

    /**
     * The valid bundle with source A identified by an arXiv id ({@link #ID_C}) and source B by a
     * URL ({@link #ID_D}) instead of DOIs, every reference to them rewritten and every hash
     * recomputed.
     */
    @SuppressWarnings("unchecked")
    static Bundle withArxivAndUrlSources() {
        Bundle b = valid();
        b.source(0).put("doi", null);
        b.source(0).put("arxivId", ARXIV_C);
        b.source(0).put("sourceType", "PREPRINT");
        b.source(1).put("doi", null);
        b.source(1).put("url", URL_D);
        b.source(1).put("sourceType", "AGENCY_PAGE");
        Map<String, String> renamed = Map.of(ID_A, ID_C, ID_B, ID_D);
        List<String> topicSources = (List<String>) b.topic().get("sourceIdentities");
        topicSources.replaceAll(renamed::get);
        for (Map<String, Object> event : (List<Map<String, Object>>) b.topic().get("events")) {
            event.put("sourceIdentity", renamed.get((String) event.get("sourceIdentity")));
        }
        for (Map<String, Object> m : b.list("measurements")) {
            m.put("sourceIdentity", renamed.get((String) m.get("sourceIdentity")));
        }
        b.rehashAll();
        return b;
    }

    /** A valid synthetic bundle: 1 category, 2 properties, 2 sources, 1 topic, 4 measurements. */
    static Bundle valid() {
        Bundle b = new Bundle();
        b.bundle.put("bundleVersion", "synthetic-1");
        b.bundle.put("categories", new ArrayList<>(List.of(
                map("slug", "synthetic-category", "name", "Synthetic category", "displayOrder", 1))));
        b.bundle.put("properties", new ArrayList<>(List.of(
                map("key", "synthetic_radius", "label", "Synthetic radius", "canonicalUnit", "Earth radii",
                        "valueType", "NUMBER", "displayOrder", 1, "description", null,
                        "valueZeroPolicy", "INVALID", "uncertaintyZeroPolicy", "INVALID",
                        "min", "0", "minInclusive", false, "max", null, "maxInclusive", false, "noPrimary", false,
                        "noMeasurements", false),
                map("key", "synthetic_count", "label", "Synthetic count", "canonicalUnit", "count",
                        "valueType", "NUMBER", "displayOrder", 2, "description", null,
                        "valueZeroPolicy", "ALLOWED", "uncertaintyZeroPolicy", "ALLOWED",
                        "min", null, "minInclusive", false, "max", null, "maxInclusive", false, "noPrimary", false,
                        "noMeasurements", false))));
        b.bundle.put("sources", new ArrayList<>(List.of(
                map("referenceLabel", "Synthetic A 2020", "title", "A synthetic paper A", "publisher", null,
                        "sourceType", "JOURNAL_ARTICLE", "doi", DOI_A, "arxivId", null, "url", null,
                        "retrievedOn", null, "publishedOn", "2020-01-01", "publishedOnPrecision", "YEAR",
                        "licenseNote", null, "verificationStatus", "VERIFIED", "approval", approval()),
                map("referenceLabel", "Synthetic B 2021", "title", "A synthetic paper B", "publisher", null,
                        "sourceType", "JOURNAL_ARTICLE", "doi", DOI_B, "arxivId", null, "url", null,
                        "retrievedOn", null, "publishedOn", "2021-03-01", "publishedOnPrecision", "MONTH",
                        "licenseNote", null, "verificationStatus", "VERIFIED", "approval", approval()))));
        b.bundle.put("topics", new ArrayList<>(List.of(
                map("slug", "synthetic-world", "name", "Synthetic World", "categorySlug", "synthetic-category",
                        "shortDescription", "A synthetic topic used only in tests.", "longDescription", null,
                        "evidenceLabel", "OBSERVED", "researchStatus", "NONE", "researchStatusNote", null,
                        "publicationStatus", "PUBLISHED",
                        "aliases", new ArrayList<>(List.of("Synthetic World", "synthetic 1")),
                        "sourceIdentities", new ArrayList<>(List.of(ID_A, ID_B)),
                        "events", new ArrayList<>(List.of(
                                map("year", 2020, "date", null, "type", "DETECTION",
                                        "description", "A synthetic event", "sourceIdentity", ID_A))),
                        "approval", approval()))));

        b.measurements.put("bundleVersion", "synthetic-1");
        List<Map<String, Object>> rows = new ArrayList<>();
        // Unmistakably artificial numbers: no real measurement is anywhere near these.
        Map<String, Object> radius = paperMeasurement("synthetic_radius", ID_A, "777.25", "Earth radii", true);
        radius.put("uncertaintyPlus", "0.125");
        radius.put("uncertaintyMinus", "0.0625");
        radius.put("originalValue", "777.25");
        radius.put("originalUnit", "R_synthetic");
        b.rehash(radius);
        rows.add(radius);

        // index 1: a fixture-origin row, checked against the synthetic fixture (record B, field syn_radius)
        Map<String, Object> alternate = measurement("synthetic_radius", ID_B, "888.5", "Earth radii", false,
                fixtureOrigin(SeedTestFixtures.RECORD_B, "syn_radius"),
                SeedTestFixtures.RETRIEVED_AT, SeedTestFixtures.SHA256);
        alternate.put("uncertaintyPlus", "0.5");
        alternate.put("uncertaintyMinus", "0.5");
        b.rehash(alternate);
        rows.add(alternate);

        rows.add(paperMeasurement("synthetic_count", ID_A, "0", "count", true));

        // index 3: a fixture-origin upper limit (the archive's limit flag 1), no uncertainty
        Map<String, Object> limit = measurement("synthetic_count", ID_B, "5", "count", false,
                fixtureOrigin(SeedTestFixtures.RECORD_B, "syn_count"),
                SeedTestFixtures.RETRIEVED_AT, SeedTestFixtures.SHA256);
        limit.put("limitFlag", "UPPER");
        b.rehash(limit);
        rows.add(limit);

        b.measurements.put("measurements", rows);
        return b;
    }
}
