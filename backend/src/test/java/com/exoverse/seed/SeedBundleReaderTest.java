package com.exoverse.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.seed.SeedTestBundles.Bundle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The reader refuses what it could silently misread: duplicate JSON keys (Jackson keeps the last
 * one by default) and structural fields that used to default quietly.
 */
class SeedBundleReaderTest {

    @TempDir
    Path directory;

    /** Writes a valid bundle, then edits one of its files as plain text. */
    private Path bundleWithEditedText(String file, UnaryOperator<String> edit) throws IOException {
        Bundle bundle = SeedTestBundles.valid();
        bundle.write(directory);
        Path path = directory.resolve(file);
        Files.writeString(path, edit.apply(Files.readString(path)));
        return directory;
    }

    private static String duplicateFirst(String text, String original, String replacement) {
        int at = text.indexOf(original);
        assertThat(at).as("the text to duplicate must exist: " + original).isGreaterThanOrEqualTo(0);
        return text.substring(0, at) + replacement + text.substring(at + original.length());
    }

    // ---- duplicate keys (M1) ------------------------------------------------------------------

    @Test
    void aBundleWithoutDuplicateKeysStillReads() throws IOException {
        Path path = bundleWithEditedText(SeedBundleReader.MEASUREMENTS_FILE, text -> text);

        assertThat(SeedBundleReader.read(path).measurements()).hasSize(4);
    }

    @Test
    void contradictoryDuplicateStatusesInAMeasurementAreRejectedInEitherOrder() throws IOException {
        for (String duplicated : new String[] {
                "\"verificationStatus\":\"UNVERIFIED\",\"verificationStatus\":\"VERIFIED\"",
                "\"verificationStatus\":\"VERIFIED\",\"verificationStatus\":\"UNVERIFIED\""}) {
            Path path = bundleWithEditedText(SeedBundleReader.MEASUREMENTS_FILE,
                    text -> duplicateFirst(text, "\"verificationStatus\":\"VERIFIED\"", duplicated));

            assertThatThrownBy(() -> SeedBundleReader.read(path))
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining(SeedBundleReader.MEASUREMENTS_FILE)
                    .hasMessageContaining("Duplicate");
        }
    }

    @Test
    void anIdenticalDuplicateKeyIsRejectedToo() throws IOException {
        Path path = bundleWithEditedText(SeedBundleReader.MEASUREMENTS_FILE,
                text -> duplicateFirst(text, "\"primary\":true", "\"primary\":true,\"primary\":true"));

        assertThatThrownBy(() -> SeedBundleReader.read(path))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("Duplicate");
    }

    @Test
    void aDuplicateKeyInTheTopLevelOfBundleJsonIsRejected() throws IOException {
        Path path = bundleWithEditedText(SeedBundleReader.BUNDLE_FILE,
                text -> duplicateFirst(text, "\"bundleVersion\":\"synthetic-1\"",
                        "\"bundleVersion\":\"synthetic-1\",\"bundleVersion\":\"synthetic-2\""));

        assertThatThrownBy(() -> SeedBundleReader.read(path))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining(SeedBundleReader.BUNDLE_FILE)
                .hasMessageContaining("Duplicate");
    }

    @Test
    void aDuplicateKeyNestedInATopicOrASourceOrAnOriginIsRejected() throws IOException {
        for (String[] change : new String[][] {
                {SeedBundleReader.BUNDLE_FILE, "\"publicationStatus\":\"PUBLISHED\"",
                        "\"publicationStatus\":\"DRAFT\",\"publicationStatus\":\"PUBLISHED\""},
                {SeedBundleReader.BUNDLE_FILE, "\"sourceType\":\"JOURNAL_ARTICLE\"",
                        "\"sourceType\":\"PREPRINT\",\"sourceType\":\"JOURNAL_ARTICLE\""},
                {SeedBundleReader.MEASUREMENTS_FILE, "\"type\":\"paper\"",
                        "\"type\":\"fixture\",\"type\":\"paper\""}}) {
            Path path = bundleWithEditedText(change[0], text -> duplicateFirst(text, change[1], change[2]));

            assertThatThrownBy(() -> SeedBundleReader.read(path))
                    .as(change[1])
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining("Duplicate");
        }
    }

    // ---- explicit values instead of silent defaults (L5) --------------------------------------

    @Test
    void theStructuralFieldsMustBeWrittenExplicitly() {
        String[][] required = {
                {"categories", "displayOrder"},
                {"properties", "displayOrder"},
                {"properties", "minInclusive"},
                {"properties", "maxInclusive"},
                {"properties", "noPrimary"},
                {"properties", "noMeasurements"}};
        for (String[] item : required) {
            Bundle bundle = SeedTestBundles.valid();
            bundle.list(item[0]).get(0).remove(item[1]);

            assertThatThrownBy(() -> bundle.read(directory))
                    .as(item[0] + "." + item[1] + " absent")
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining(item[1] + " is required");
        }
    }

    @Test
    void anExplicitNullIsNotAValueForAStructuralField() {
        for (String field : new String[] {"displayOrder", "minInclusive", "maxInclusive", "noPrimary",
                "noMeasurements"}) {
            Bundle bundle = SeedTestBundles.valid();
            bundle.list("properties").get(0).put(field, null);

            assertThatThrownBy(() -> bundle.read(directory))
                    .as(field + " null")
                    .isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining(field + " is required");
        }
    }

    @Test
    void aStructuralFieldOfTheWrongTypeIsRejected() {
        Bundle bundle = SeedTestBundles.valid();
        bundle.list("properties").get(0).put("noPrimary", "false");
        assertThatThrownBy(() -> bundle.read(directory)).hasMessageContaining("noPrimary must be true or false");

        Bundle other = SeedTestBundles.valid();
        other.list("properties").get(0).put("displayOrder", "1");
        assertThatThrownBy(() -> other.read(directory)).hasMessageContaining("displayOrder must be an integer");
    }

    @Test
    void explicitFalseAndZeroAreAccepted() {
        Bundle bundle = SeedTestBundles.valid();
        bundle.list("properties").get(0).put("minInclusive", false);
        bundle.list("properties").get(0).put("displayOrder", 0);
        bundle.list("categories").get(0).put("displayOrder", 0);

        SeedBundle read = bundle.read(directory);

        assertThat(read.properties().get(0).minInclusive()).isFalse();
        assertThat(read.properties().get(0).displayOrder()).isZero();
        assertThat(read.categories().get(0).displayOrder()).isZero();
    }
}
