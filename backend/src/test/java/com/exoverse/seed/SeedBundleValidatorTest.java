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

    // ---- M4 curation checklist: every topic cites at least one VERIFIED source ------------------

    @Test
    void aTopicThatListsNoSourcesIsRefusedAndNothingElseIsBlamed() {
        assertThat(problemsAfter(b -> b.topic().put("sourceIdentities", List.of())))
                .containsExactly("topic 'synthetic-world': lists no sources (a published topic needs at least one "
                        + "VERIFIED source)");
    }

    @Test
    void aTopicThatListsOneVerifiedSourcePassesTheSourceCheck() {
        assertThat(problemsAfter(b -> b.topic().put("sourceIdentities", List.of(SeedTestBundles.ID_A)))).isEmpty();
    }

    @Test
    void aMissingOrBlankSourceListIsStillRefusedWhenTheBundleIsRead() {
        assertReadFails(b -> b.topic().remove("sourceIdentities"), "sourceIdentities must be a JSON array");
        assertReadFails(b -> b.topic().put("sourceIdentities", List.of(" ")), "must contain only non-blank strings");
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

    /** Stricter than noPrimary, which still allows alternates: the owner decided to publish no value at all. */
    @Test
    void aPropertyWithNoMeasurementsByOwnerDecisionRefusesEveryRow() {
        assertRejected(b -> {
            b.property("synthetic_radius").put("noMeasurements", true);
            b.list("measurements").remove(0);
        }, "property 'synthetic_radius' has no measurements by owner decision");
        assertThat(problemsAfter(b -> {
            b.property("synthetic_radius").put("noMeasurements", true);
            b.list("measurements").removeIf(m -> "synthetic_radius".equals(m.get("propertyKey")));
        })).isEmpty();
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
            b.measurement(0).put("uncertaintyMinus", "-0.0625");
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

    // ---- column lengths and decimal precision (L4) --------------------------------------------

    @SuppressWarnings("unchecked")
    private static Map<String, Object> firstEvent(Bundle b) {
        return ((List<Map<String, Object>>) b.topic().get("events")).get(0);
    }

    @SuppressWarnings("unchecked")
    private static List<String> aliases(Bundle b) {
        return (List<String>) b.topic().get("aliases");
    }

    @Test
    void aValueThatDoesNotFitItsColumnIsRefusedBeforeAnyStatementRuns() {
        assertRejected(b -> b.topic().put("name", "n".repeat(256)),
                "topic.name is 256 characters but the column holds at most 255");
        assertRejected(b -> b.topic().put("shortDescription", "s".repeat(501)),
                "topic.short_description is 501 characters");
        assertRejected(b -> b.topic().put("researchStatusNote", "r".repeat(256)),
                "topic.research_status_note is 256 characters");
        assertRejected(b -> aliases(b).add("a".repeat(256)), "topic_alias.alias is 256 characters");
        assertRejected(b -> firstEvent(b).put("description", "e".repeat(1001)),
                "discovery_event.description is 1001 characters");
        assertRejected(b -> b.source(0).put("title", "t".repeat(501)), "source.title is 501 characters");
        assertRejected(b -> b.source(0).put("referenceLabel", "l".repeat(121)), "source.reference_label is 121");
        assertRejected(b -> b.property("synthetic_radius").put("label", "p".repeat(121)),
                "property_definition.label is 121 characters");
        assertRejected(b -> b.list("categories").get(0).put("name", "c".repeat(121)), "category.name is 121");
        assertRejected(b -> {
            b.measurement(0).put("selectionNote", "x".repeat(501));
        }, "topic_measurement.selection_note is 501 characters");
        assertRejected(b -> b.measurement(0).put("originalValue", "9".repeat(101)),
                "topic_measurement.original_value is 101 characters");
        assertRejected(b -> b.measurement(0).put("originalUnit", "u".repeat(61)),
                "topic_measurement.original_unit is 61 characters");
    }

    @Test
    void aLongDescriptionIsMeasuredInBytesBecauseItIsATextColumn() {
        // 32768 two-byte characters is 65536 bytes: one byte over TEXT's 65535
        assertRejected(b -> b.topic().put("longDescription", "é".repeat(32768)),
                "topic.long_description is 65536 bytes");
        assertThat(problemsAfter(b -> b.topic().put("longDescription", "é".repeat(32767)))).isEmpty();
    }

    @Test
    void valuesExactlyAtTheLimitAreAcceptedAndVarcharCountsCharactersNotBytes() {
        assertThat(problemsAfter(b -> {
            b.topic().put("name", "é".repeat(255)); // 510 bytes, 255 characters
            b.topic().put("shortDescription", "😀".repeat(500)); // 500 code points, 2000 bytes
            b.measurement(0).put("selectionNote", "x".repeat(500));
        })).isEmpty();
    }

    @Test
    void aDecimalThatMysqlWouldRoundOrRejectIsRefusedSoStoredValueAndHashAgree() {
        assertRejected(b -> {
            b.measurement(2).put("valueNumber", "0.12345678901"); // 11 decimal places
            b.rehash(b.measurement(2));
        }, "more than 10 decimal places");
        assertRejected(b -> {
            b.measurement(2).put("valueNumber", "123456789012345"); // 15 integer digits
            b.rehash(b.measurement(2));
        }, "more than 14 integer digits");
        assertRejected(b -> {
            b.measurement(0).put("uncertaintyPlus", "0.00000000001");
            b.rehash(b.measurement(0));
        }, "uncertaintyPlus has more than 10 decimal places");
    }

    @Test
    void decimalsAtTheEdgeOfTheColumnAndTrailingZerosAreAccepted() {
        assertThat(problemsAfter(b -> {
            b.measurement(2).put("valueNumber", "12345678901234.1234567890"); // 14 + 10, last zero is not significant
            b.rehash(b.measurement(2));
            b.measurement(1).put("uncertaintyPlus", "0.5000000000000"); // zeros beyond the 10th place
            b.measurement(1).put("uncertaintyMinus", "0.5000000000000");
            b.rehash(b.measurement(1));
        })).isEmpty();
    }

    // ---- collisions MySQL's collation would treat as duplicates (L4) --------------------------

    @Test
    void aliasesThatDifferOnlyInCaseOrAccentsAreRefusedAsTheDatabaseWouldTreatThemAsOne() {
        assertRejected(b -> aliases(b).add("synthetic world"), "differ only in case or accents");
        assertRejected(b -> aliases(b).add("SYNTHETIC WORLD"), "differ only in case or accents");
        assertRejected(b -> {
            aliases(b).add("Café");
            aliases(b).add("Cafe");
        }, "'Café' and 'Cafe' differ only in case or accents");
        assertRejected(b -> aliases(b).add("Synthetic World"), "duplicate alias 'Synthetic World'");
    }

    @Test
    void genuinelyDifferentAliasesAreAccepted() {
        assertThat(problemsAfter(b -> {
            aliases(b).add("Synthetic World b");
            aliases(b).add("synthetic-1");
        })).isEmpty();
    }

    @Test
    void eventsThatDifferOnlyInCaseOrAccentsOrRepeatAreRefused() {
        assertRejected(b -> {
            Map<String, Object> copy = new java.util.LinkedHashMap<>(firstEvent(b));
            copy.put("description", "A SYNTHETIC EVENT");
            ((List<Map<String, Object>>) b.topic().get("events")).add(copy);
        }, "the same year, type and description");
        assertRejected(b -> ((List<Map<String, Object>>) b.topic().get("events")).add(
                new java.util.LinkedHashMap<>(firstEvent(b))), "the same year, type and description");
        assertThat(problemsAfter(b -> {
            Map<String, Object> other = new java.util.LinkedHashMap<>(firstEvent(b));
            other.put("description", "A different synthetic event");
            ((List<Map<String, Object>>) b.topic().get("events")).add(other);
        })).isEmpty();
    }

    // ---- origin blocks ------------------------------------------------------------------------

    @Test
    void aFixtureOriginMustNameTheFileTheRecordAndTheField() {
        assertRejected(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("record", null),
                "names the fixtureFile, the record (its refstr) and the field");
        assertRejected(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("fixtureFile", null),
                "names the fixtureFile, the record (its refstr) and the field");
        assertRejected(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("field", null),
                "names the fixtureFile, the record (its refstr) and the field");
        assertRejected(b -> ((Map<String, Object>) b.measurement(1).get("origin")).put("reason", "why"),
                "a fixture origin has no paper location or reason");
    }

    @Test
    void aPaperOriginNamesNoFixtureFileRecordOrField() {
        assertRejected(b -> ((Map<String, Object>) b.measurement(0).get("origin")).put("field", "pl_rade"),
                "a paper origin names no fixture file, record or field");
        assertRejected(b -> ((Map<String, Object>) b.measurement(0).get("origin")).put("record", "REF"),
                "a paper origin names no fixture file, record or field");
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

    // ---- source identity spelling, optional collections, text values ----------------------------

    @Test
    void arxivAndUrlIdentifiedSourcesInCanonicalFormAreValid() {
        assertThat(SeedBundleValidator.check(SeedTestBundles.withArxivAndUrlSources().read(directory))).isEmpty();
    }

    @Test
    void anIdentityFormingIdentifierMustBeWrittenInItsCanonicalForm() {
        // The DOI keeps its identity, so nothing else in the bundle needs to change.
        assertRejected(b -> b.source(0).put("doi", "https://doi.org/" + SeedTestBundles.DOI_A),
                "doi 'https://doi.org/10.9999/synthetic.a' is not in canonical form; write it as '10.9999/synthetic.a'");
        assertRejected(b -> b.source(0).put("doi", "10.9999/SYNTHETIC.A"), "is not in canonical form");

        for (String[] variant : new String[][] {
                {"arxivId", "arXiv:9912.00001", "9912.00001"},
                {"arxivId", "9912.00001v3", "9912.00001"},
                {"url", "HTTPS://Example.org/synthetic-source-d", "https://example.org/synthetic-source-d"},
                {"url", "https://example.org/synthetic-source-d/", "https://example.org/synthetic-source-d"},
                {"url", "https://example.org:443/synthetic-source-d", "https://example.org/synthetic-source-d"}}) {
            Bundle bundle = SeedTestBundles.withArxivAndUrlSources();
            bundle.source(variant[0].equals("arxivId") ? 0 : 1).put(variant[0], variant[1]);
            assertThat(SeedBundleValidator.check(bundle.read(directory))).as(variant[1])
                    .anySatisfy(problem -> assertThat(problem)
                            .contains(variant[0] + " '" + variant[1] + "' is not in canonical form")
                            .contains("write it as '" + variant[2] + "'"));
        }
    }

    @Test
    void anIdentifierThatDoesNotFormTheIdentityIsNotHeldToTheCanonicalRule() {
        // Source A keeps its DOI identity; an arXiv id beside it is stored as given.
        assertThat(problemsAfter(b -> b.source(0).put("arxivId", "arXiv:9912.00001v2"))).isEmpty();
    }

    @SuppressWarnings("unchecked")
    @Test
    void emptyAliasesAndEventsAreValidButTheKeysMustBePresent() {
        assertThat(problemsAfter(b -> {
            ((List<String>) b.topic().get("aliases")).clear();
            ((List<Object>) b.topic().get("events")).clear();
        })).isEmpty();
        // The bundle format has no defaults: an absent list is an error, not an empty one.
        assertReadFails(b -> b.topic().remove("aliases"), "aliases must be a JSON array");
        assertReadFails(b -> b.topic().remove("events"), "events must be a JSON array");
    }

    @Test
    void aTextPropertyTakesOnlyATextValue() {
        Consumer<Bundle> addTextProperty = b -> b.list("properties").add(SeedTestBundles.map(
                "key", "synthetic_class", "label", "Synthetic class", "canonicalUnit", null, "valueType", "TEXT",
                "displayOrder", 3, "description", null, "valueZeroPolicy", "ALLOWED",
                "uncertaintyZeroPolicy", "ALLOWED", "min", null, "minInclusive", false, "max", null,
                "maxInclusive", false, "noPrimary", false, "noMeasurements", false));
        assertRejected(b -> {
            addTextProperty.accept(b);
            b.addMeasurement(SeedTestBundles.paperMeasurement("synthetic_class", SeedTestBundles.ID_A, "3",
                    "count", true));
        }, "property 'synthetic_class' is text and needs valueText");
        assertThat(problemsAfter(b -> {
            addTextProperty.accept(b);
            Map<String, Object> text = SeedTestBundles.paperMeasurement("synthetic_class", SeedTestBundles.ID_A,
                    null, null, true);
            text.put("valueText", "synthetic class Z");
            b.rehash(text);
            b.addMeasurement(text);
        })).isEmpty();
    }
}
