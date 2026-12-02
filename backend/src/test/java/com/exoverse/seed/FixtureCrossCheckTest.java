package com.exoverse.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.seed.SeedTestBundles.Bundle;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Fixture-origin rows are checked against the fixture file itself (plan R17 and T14). Most tests
 * use a synthetic fixture so every mismatch can be made on purpose; one test checks the real
 * committed NASA fixture, reading the expected numbers from it at run time so no real value is
 * written into this source.
 */
class FixtureCrossCheckTest {

    @TempDir
    Path directory;

    private Path fixtures() {
        return SeedTestFixtures.write(directory.resolve("fixtures"));
    }

    private List<String> check(Consumer<Bundle> change) {
        Bundle bundle = SeedTestBundles.valid();
        change.accept(bundle);
        return FixtureCrossCheck.check(bundle.read(directory.resolve("bundle")), fixtures());
    }

    private void assertMismatch(Consumer<Bundle> change, String expectedFragment) {
        assertThat(check(change)).anySatisfy(problem -> assertThat(problem).contains(expectedFragment));
    }

    // ---- positive ---------------------------------------------------------------------------

    @Test
    void aBundleWhoseFixtureRowsMatchTheFixtureHasNoProblems() {
        assertThat(check(bundle -> { })).isEmpty();
    }

    @Test
    void theArchivesLimitFlagAndNegativeLowerErrorAreMappedNotCopied() {
        // row 1: lim 0, err1 +0.5, err2 -0.5 (negative in the archive, a positive magnitude in the bundle)
        // row 3: lim 1 means an upper limit, with no uncertainty
        Bundle bundle = SeedTestBundles.valid();
        SeedBundle read = bundle.read(directory.resolve("bundle"));

        assertThat(read.measurements().get(1).uncertaintyMinus()).isEqualByComparingTo("0.5");
        assertThat(read.measurements().get(3).limitFlag().name()).isEqualTo("UPPER");
        assertThat(FixtureCrossCheck.check(read, fixtures())).isEmpty();
    }

    @Test
    void paperRowsAreNotTouchedAndNeedNoFixtureDirectory() {
        Bundle bundle = SeedTestBundles.valid();
        bundle.list("measurements").removeIf(m -> "fixture".equals(((Map<?, ?>) m.get("origin")).get("type")));
        SeedBundle read = bundle.read(directory.resolve("bundle"));

        assertThat(FixtureCrossCheck.check(read, null)).isEmpty();
        assertThat(FixtureCrossCheck.check(read, directory.resolve("no-such-directory"))).isEmpty();
    }

    // ---- value, uncertainty, limit ------------------------------------------------------------

    @Test
    void aWrongValueIsRejected() {
        assertMismatch(b -> {
            b.measurement(1).put("valueNumber", "888.6");
            b.rehash(b.measurement(1));
        }, "valueNumber is 888.6 but the fixture has 888.5");
    }

    @Test
    void aWrongUncertaintyIsRejected() {
        assertMismatch(b -> {
            b.measurement(1).put("uncertaintyPlus", "0.6");
            b.rehash(b.measurement(1));
        }, "uncertaintyPlus is 0.6 but the fixture has 0.5");
        assertMismatch(b -> {
            b.measurement(1).put("uncertaintyMinus", "0.4");
            b.rehash(b.measurement(1));
        }, "uncertaintyMinus is 0.4 but the fixture has 0.5");
        assertMismatch(b -> {
            b.measurement(1).put("uncertaintyPlus", null);
            b.rehash(b.measurement(1));
        }, "uncertaintyPlus is absent but the fixture has 0.5");
    }

    @Test
    void aWrongLimitFlagIsRejectedInBothDirections() {
        assertMismatch(b -> {
            b.measurement(3).put("limitFlag", "NONE");
            b.rehash(b.measurement(3));
        }, "limitFlag is NONE but the fixture's 'syn_countlim' means UPPER");
        assertMismatch(b -> {
            b.measurement(1).put("limitFlag", "UPPER");
            b.measurement(1).put("uncertaintyPlus", null);
            b.measurement(1).put("uncertaintyMinus", null);
            b.rehash(b.measurement(1));
        }, "limitFlag is UPPER but the fixture's 'syn_radiuslim' means NONE");
    }

    @Test
    void aValueTextOrAWrongOriginalValueOnAFixtureRowIsRejected() {
        assertMismatch(b -> {
            b.measurement(1).put("valueText", "a note");
            b.rehash(b.measurement(1));
        }, "numeric value, not valueText");
        assertMismatch(b -> {
            b.measurement(1).put("originalValue", "1.5");
            b.rehash(b.measurement(1));
        }, "originalValue '1.5' is not the fixture's value 888.5");
    }

    // ---- provenance --------------------------------------------------------------------------

    @Test
    void aWrongChecksumOrRetrievalTimeIsRejected() {
        assertMismatch(b -> b.measurement(1).put("rawSha256", "b".repeat(64)), "rawSha256 is");
        assertMismatch(b -> b.measurement(1).put("retrievedAt", "2001-01-01T00:00:00.000"),
                "retrievedAt is 2001-01-01T00:00");
    }

    // ---- record and field ---------------------------------------------------------------------

    @Test
    void anUnknownRecordFieldOrBlankFieldIsRejected() {
        assertMismatch(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("record", "NO_SUCH_REF"),
                "0 fixture records carry the reference 'NO_SUCH_REF'");
        assertMismatch(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("field", "no_such_column"),
                "'no_such_column' is not a column of the fixture");
        assertMismatch(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("field", "syn_blank"),
                "has no value in 'syn_blank'");
    }

    @Test
    void aReferenceThatMatchesTwoRecordsIsRejectedAsAmbiguous() throws IOException {
        String twice = SeedTestFixtures.FIXTURE_JSON.replace("SYNTHETIC_A_2020", "SYNTHETIC_B_2021");
        Path fixtures = SeedTestFixtures.write(directory.resolve("fixtures"), twice,
                SeedTestFixtures.metadataJson(SeedTestFixtures.sha256(twice.getBytes(StandardCharsets.UTF_8)), 2));
        SeedBundle bundle = SeedTestBundles.valid().read(directory.resolve("bundle"));

        assertThat(FixtureCrossCheck.check(bundle, fixtures))
                .anySatisfy(problem -> assertThat(problem).contains("2 fixture records carry the reference"));
    }

    @Test
    void aReferenceTokenIsMatchedWholeNotAsAPrefix() {
        assertMismatch(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("record", "SYNTHETIC_B"),
                "0 fixture records carry the reference 'SYNTHETIC_B'");
    }

    // ---- the fixture file itself --------------------------------------------------------------

    @Test
    void aFixtureThatNoLongerMatchesItsMetadataChecksumIsRejected() {
        SeedTestFixtures.write(directory.resolve("fixtures"), SeedTestFixtures.FIXTURE_JSON.replace("888.5000", "999.5"),
                SeedTestFixtures.metadataJson(SeedTestFixtures.SHA256, 2));
        SeedBundle bundle = SeedTestBundles.valid().read(directory.resolve("bundle"));

        assertThat(FixtureCrossCheck.check(bundle, directory.resolve("fixtures")))
                .singleElement().asString().contains("the fixture has been modified");
    }

    @Test
    void aRecordCountThatDisagreesWithTheMetadataIsRejected() {
        SeedTestFixtures.write(directory.resolve("fixtures"), SeedTestFixtures.FIXTURE_JSON,
                SeedTestFixtures.metadataJson(SeedTestFixtures.SHA256, 7));
        SeedBundle bundle = SeedTestBundles.valid().read(directory.resolve("bundle"));

        assertThat(FixtureCrossCheck.check(bundle, directory.resolve("fixtures")))
                .singleElement().asString().contains("has 2 records but the metadata says 7");
    }

    @Test
    void aMissingFixtureOrMetadataFileIsRejected() throws IOException {
        Path fixtures = fixtures();
        Files.delete(fixtures.resolve(SeedTestFixtures.METADATA_FILE));
        SeedBundle bundle = SeedTestBundles.valid().read(directory.resolve("bundle"));

        assertThat(FixtureCrossCheck.check(bundle, fixtures))
                .singleElement().asString().contains("cannot read the fixture or its metadata");

        assertThat(FixtureCrossCheck.check(bundle, directory.resolve("nowhere")))
                .singleElement().asString().contains("cannot read the fixture or its metadata");
    }

    @Test
    void aFixtureFileNameThatEscapesTheDirectoryIsRejected() {
        assertMismatch(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("fixtureFile", "../escape.json"),
                "plain .json file name inside the fixture directory");
    }

    @Test
    void aFixtureWithDuplicateKeysIsRejectedRatherThanReadWithTheLastValue() {
        String duplicated = SeedTestFixtures.FIXTURE_JSON.replace("\"syn_radius\": 888.5000",
                "\"syn_radius\": 1.0, \"syn_radius\": 888.5000");
        SeedTestFixtures.write(directory.resolve("fixtures"), duplicated,
                SeedTestFixtures.metadataJson(SeedTestFixtures.sha256(duplicated.getBytes(StandardCharsets.UTF_8)), 2));
        SeedBundle bundle = SeedTestBundles.valid().read(directory.resolve("bundle"));

        assertThat(FixtureCrossCheck.check(bundle, directory.resolve("fixtures")))
                .singleElement().asString().contains("is not valid JSON").contains("Duplicate");
    }

    @Test
    void aBundleWithFixtureRowsAndNoFixtureDirectoryIsRejected() {
        SeedBundle bundle = SeedTestBundles.valid().read(directory.resolve("bundle"));

        assertThat(FixtureCrossCheck.check(bundle, null))
                .singleElement().asString().contains("no fixture directory was given");
        assertThatThrownBy(() -> FixtureCrossCheck.validate(bundle, null)).isInstanceOf(SeedBundleException.class);
    }

    // ---- the real committed fixture ------------------------------------------------------------

    @Test
    void theCommittedNasaFixtureVerifiesAndAnyChangeToAFixtureRowIsCaught() throws Exception {
        Path real = Path.of("src/test/resources/fixtures/nasa");
        byte[] bytes = Files.readAllBytes(real.resolve("trappist-1e-ps.json"));
        JsonMapper mapper = JsonMapper.builder()
                .enable(tools.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS).build();
        JsonNode records = mapper.readTree(new String(bytes, StandardCharsets.UTF_8));
        JsonNode metadata = mapper.readTree(Files.readString(real.resolve("trappist-1e-ps-metadata.json")));

        // Take the first record that has a radius, and read its numbers from the fixture itself.
        JsonNode record = null;
        for (JsonNode candidate : records) {
            if (!candidate.get("pl_rade").isNull()) {
                record = candidate;
                break;
            }
        }
        assertThat(record).as("the committed fixture has a record with pl_rade").isNotNull();
        Matcher reference = Pattern.compile("refstr=(\\S+)").matcher(record.get("pl_refname").asString());
        assertThat(reference.find()).isTrue();

        Bundle bundle = SeedTestBundles.valid();
        bundle.list("measurements").remove(3); // the other synthetic fixture row points at the synthetic file
        Map<String, Object> row = bundle.measurement(1);
        row.put("valueNumber", record.get("pl_rade").decimalValue().toPlainString());
        row.put("uncertaintyPlus", record.get("pl_radeerr1").isNull() ? null
                : record.get("pl_radeerr1").decimalValue().toPlainString());
        row.put("uncertaintyMinus", record.get("pl_radeerr2").isNull() ? null
                : record.get("pl_radeerr2").decimalValue().abs().toPlainString());
        row.put("rawSha256", SeedTestFixtures.sha256(bytes));
        row.put("retrievedAt", LocalDateTime.ofInstant(Instant.parse(metadata.get("retrievedAtUtc").asString()),
                ZoneOffset.UTC).truncatedTo(ChronoUnit.MILLIS).toString());
        Map<String, Object> origin = SeedTestBundles.map("type", "fixture", "fixtureFile", "trappist-1e-ps.json",
                "record", reference.group(1), "field", "pl_rade", "location", null, "reason", null);
        row.put("origin", origin);
        bundle.rehash(row);

        assertThat(FixtureCrossCheck.check(bundle.read(directory.resolve("real")), real)).isEmpty();

        row.put("valueNumber", new BigDecimal(row.get("valueNumber").toString()).add(BigDecimal.ONE).toPlainString());
        bundle.rehash(row);
        assertThat(FixtureCrossCheck.check(bundle.read(directory.resolve("real")), real))
                .anySatisfy(problem -> assertThat(problem).contains("valueNumber is"));
    }
}
