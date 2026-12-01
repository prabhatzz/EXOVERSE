package com.exoverse.seed;

import static com.exoverse.seed.SeedTestBundles.map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.seed.SeedTestBundles.Bundle;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The bundle is refused before any statement runs. Each test breaks one rule of a valid synthetic
 * bundle and checks that the reviewer is told why. Nothing here touches a database.
 */
class SeedBundleValidatorTest {

    @TempDir
    Path directory;

    private List<String> problemsAfter(Consumer<Bundle> change) {
        Bundle bundle = SeedTestBundles.valid();
        change.accept(bundle);
        return SeedBundleValidator.check(bundle.read(directory));
    }

    private void assertRejected(Consumer<Bundle> change, String expectedFragment) {
        assertThat(problemsAfter(change)).anySatisfy(problem -> assertThat(problem).contains(expectedFragment));
    }

    private void assertReadFails(Consumer<Bundle> change, String expectedFragment) {
        Bundle bundle = SeedTestBundles.valid();
        change.accept(bundle);
        assertThatThrownBy(() -> bundle.read(directory))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining(expectedFragment);
    }

    // ---- a good bundle ------------------------------------------------------------------------

    @Test
    void aValidSyntheticBundleHasNoProblemsAndKeepsAZeroThatItsPropertyAllows() {
        Bundle bundle = SeedTestBundles.valid();
        SeedBundle read = bundle.read(directory);

        assertThat(SeedBundleValidator.check(read)).isEmpty();
        // synthetic_count allows zero, so a genuine zero survives; it is not treated as missing
        assertThat(read.measurements().get(2).valueNumber()).isEqualByComparingTo("0");
    }

    // ---- strict reading -----------------------------------------------------------------------

    @Test
    void aMeasurementWithoutAnApprovalIsRefused() {
        assertReadFails(b -> b.measurement(0).remove("approval"), "approval is required");
    }

    @Test
    void anUnknownFieldIsRefusedSoNothingCanBeSmuggledIn() {
        assertReadFails(b -> b.measurement(0).put("externalRecordId", "2021PSJ.....2....1A"), "unknown field");
        assertReadFails(b -> b.bundle.put("media", List.of()), "unknown field");
        assertReadFails(b -> b.topic().put("heroMediaId", "1"), "unknown field");
    }

    @Test
    void aDecimalWrittenAsAJsonNumberIsRefusedToProtectItsExactDigits() {
        assertReadFails(b -> b.measurement(0).put("valueNumber", 0.92), "JSON string");
    }

    @Test
    void aBlankStringIsRefusedInsteadOfBecomingAZeroOrAnEmptyValue() {
        assertReadFails(b -> b.measurement(0).put("unit", ""), "must not be blank");
        assertReadFails(b -> b.measurement(0).put("valueNumber", ""), "JSON string");
    }

    @Test
    void aMissingReviewerSetFieldIsRefusedNeverDefaulted() {
        assertReadFails(b -> b.measurement(0).remove("valueKind"), "valueKind is required");
        assertReadFails(b -> b.measurement(0).remove("evidenceLabel"), "evidenceLabel is required");
        assertReadFails(b -> b.measurement(0).remove("verificationStatus"), "verificationStatus is required");
        assertReadFails(b -> b.topic().remove("evidenceLabel"), "evidenceLabel is required");
    }

    @Test
    void aVersionMismatchBetweenTheTwoFilesIsRefused() {
        assertReadFails(b -> b.measurements.put("bundleVersion", "other"), "bundleVersion differs");
    }

    // ---- statuses and verification ------------------------------------------------------------

    @Test
    void aPublishedButUnverifiedMeasurementIsRefused() {
        assertRejected(b -> b.measurement(0).put("verificationStatus", "UNVERIFIED"), "must be VERIFIED");
    }

    @Test
    void aSourceThatIsNotVerifiedIsRefusedEvenWhenItHasADoi() {
        assertRejected(b -> b.source(0).put("verificationStatus", "UNVERIFIED"), "its source is UNVERIFIED");
        assertRejected(b -> b.source(0).put("verificationStatus", "DISPUTED"), "its source is DISPUTED");
        assertRejected(b -> b.source(0).put("verificationStatus", "UNVERIFIED"), "needs VERIFIED sources");
    }

    @Test
    void draftAndRetiredRecordsAreNotSeeded() {
        assertRejected(b -> b.topic().put("publicationStatus", "DRAFT"), "only approved, PUBLISHED topics");
        assertRejected(b -> b.measurement(1).put("publicationStatus", "DRAFT"), "only approved, PUBLISHED measurements");
        assertRejected(b -> b.measurement(1).put("publicationStatus", "RETIRED"), "only approved, PUBLISHED measurements");
    }

    // ---- primary selection --------------------------------------------------------------------

    @Test
    void twoPrimariesForOnePropertyAreRefused() {
        assertRejected(b -> b.measurement(1).put("primary", true), "a second primary");
    }

    @Test
    void aPropertyWithNoPrimaryByOwnerDecisionRefusesAPrimary() {
        assertRejected(b -> b.property("synthetic_radius").put("noPrimary", true), "has no primary by owner decision");
    }

    // ---- per-property validity (replaces a blanket zero rule) ---------------------------------

    @Test
    void zeroIsRefusedOnlyWhereThePropertyDefinitionSaysItIsAPlaceholder() {
        assertRejected(b -> {
            b.measurement(0).put("valueNumber", "0");
            b.rehash(b.measurement(0));
        }, "zero is not a valid value for 'synthetic_radius'");
        assertThat(problemsAfter(b -> { })).isEmpty(); // synthetic_count keeps its zero
    }

    @Test
    void aZeroUncertaintyFollowsItsOwnPolicy() {
        assertRejected(b -> {
            b.measurement(0).put("uncertaintyPlus", "0");
            b.rehash(b.measurement(0));
        }, "a zero uncertainty is not valid for 'synthetic_radius'");
    }

    @Test
    void aValueOutsideThePropertyRangeIsRefused() {
        assertRejected(b -> {
            b.measurement(0).put("valueNumber", "-0.5");
            b.rehash(b.measurement(0));
        }, "below the valid range");
        assertRejected(b -> {
            b.property("synthetic_radius").put("max", "0.9");
            b.property("synthetic_radius").put("maxInclusive", true);
        }, "above the valid range");
    }

    @Test
    void absentStaysAbsentAndAnUncertaintyIsNeverInventedAsZero() {
        SeedBundle read = SeedTestBundles.valid().read(directory);
        assertThat(read.measurements().get(2).uncertaintyPlus()).isNull();
        assertThat(read.measurements().get(2).uncertaintyMinus()).isNull();
    }

    // ---- units, uncertainties and limits ------------------------------------------------------

    @Test
    void aNegativeUncertaintyMagnitudeIsRefused() {
        assertRejected(b -> {
            b.measurement(0).put("uncertaintyMinus", "-0.012");
            b.rehash(b.measurement(0));
        }, "non-negative magnitudes");
    }

    @Test
    void aLimitCannotCarryAnUncertainty() {
        assertRejected(b -> {
            b.measurement(3).put("uncertaintyPlus", "0.1");
            b.rehash(b.measurement(3));
        }, "a limit (UPPER) carries no uncertainty");
    }

    @Test
    void aUnitThatDiffersFromTheCanonicalUnitNeedsAnApprovedConversionAndTheOriginals() {
        assertRejected(b -> {
            b.measurement(0).put("unit", "km");
            b.rehash(b.measurement(0));
        }, "no approved conversion is recorded");

        assertRejected(b -> {
            b.measurement(0).put("unit", "km");
            b.measurement(0).put("conversion", map("constant", "1 R = 6371 km", "basis", "synthetic"));
            b.measurement(0).put("originalValue", null);
            b.rehash(b.measurement(0));
        }, "must keep originalValue and originalUnit");

        assertThat(problemsAfter(b -> {
            b.measurement(0).put("unit", "km");
            b.measurement(0).put("conversion", map("constant", "1 R = 6371 km", "basis", "synthetic"));
            b.rehash(b.measurement(0));
        })).isEmpty();
    }

    @Test
    void aNumericMeasurementNeedsAUnitAndExactlyOneKindOfValue() {
        assertRejected(b -> b.measurement(0).remove("unit"), "a numeric value needs a unit");
        assertRejected(b -> {
            b.measurement(0).put("valueText", "text as well");
            b.rehash(b.measurement(0));
        }, "exactly one of valueNumber and valueText");
    }

    // ---- hashes -------------------------------------------------------------------------------

    @Test
    void aWrongExpectedHashIsRefused() {
        assertRejected(b -> b.measurement(0).put("expectedHash", "f".repeat(64)), "does not match the recomputed");
    }

    @Test
    void aDuplicateMeasurementInsideTheBundleIsRefused() {
        assertRejected(b -> {
            Map<String, Object> copy = new java.util.LinkedHashMap<>(b.measurement(0));
            copy.put("primary", false);
            b.addMeasurement(copy);
        }, "duplicate measurement");
    }

    // ---- provenance and origin ----------------------------------------------------------------

    @Test
    void aFixtureRowNeedsItsChecksumAndRetrievalTimeAndAPaperRowMustHaveNone() {
        assertRejected(b -> b.measurement(1).put("rawSha256", null), "needs rawSha256");
        assertRejected(b -> b.measurement(1).put("retrievedAt", null), "needs retrievedAt");
        assertRejected(b -> b.measurement(0).put("rawSha256", "b".repeat(64)), "has no archive checksum");
    }

    @Test
    void aPaperRowMustSayWhereInThePaperAndWhyItDiffers() {
        assertRejected(b -> ((Map<String, Object>) b.measurement(0).get("origin")).put("reason", null),
                "needs the location in the paper and the reason");
    }

    // ---- sources, topics and references -------------------------------------------------------

    @Test
    void aMalformedSourceIdentityIsRefusedRatherThanSkipped() {
        assertRejected(b -> b.source(0).put("doi", "not-a-doi"), "Malformed DOI");
    }

    @Test
    void aReferenceToAnUnknownParentIsRefused() {
        assertRejected(b -> b.measurement(0).put("propertyKey", "no_such_property"), "unknown property");
        assertRejected(b -> b.measurement(0).put("topicSlug", "no-such-topic"), "unknown topic");
        assertRejected(b -> b.measurement(0).put("sourceIdentity", "doi:10.9999/missing"), "unknown source");
        assertRejected(b -> b.topic().put("categorySlug", "no-such-category"), "unknown category");
    }

    @Test
    void duplicatesInsideTheBundleAreRefused() {
        assertRejected(b -> b.list("sources").add(b.source(0)), "duplicate source identity");
        assertRejected(b -> b.list("categories").add(b.list("categories").get(0)), "duplicate category");
    }

    @Test
    void sourceDatePrecisionMustAgreeWithTheStoredDate() {
        assertRejected(b -> b.source(0).put("publishedOn", "2020-05-17"), "January 1");
        assertRejected(b -> b.source(1).put("publishedOn", "2021-03-09"), "first of the month");
        assertRejected(b -> b.source(0).put("publishedOnPrecision", null), "both be present or both absent");
    }

    @Test
    void aStatusNoteNeedsAStatusAndAnEventNeedsAWhen() {
        assertRejected(b -> b.topic().put("researchStatusNote", "under study"), "research status note");
        assertRejected(b -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> event = ((List<Map<String, Object>>) b.topic().get("events")).get(0);
            event.put("year", null);
        }, "needs a year or a date");
    }

    @Test
    void everyProblemIsReportedAtOnce() {
        Bundle bundle = SeedTestBundles.valid();
        bundle.measurement(0).put("verificationStatus", "UNVERIFIED");
        bundle.measurement(1).put("publicationStatus", "DRAFT");
        assertThatThrownBy(() -> SeedBundleValidator.validate(bundle.read(directory)))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("must be VERIFIED")
                .hasMessageContaining("only approved, PUBLISHED measurements");
    }
}
