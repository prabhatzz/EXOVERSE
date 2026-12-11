package com.exoverse.seed;

import static com.exoverse.seed.ExperienceTestBundles.experiences;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.common.domain.EvidenceLabel;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The experience reader is strict like the other readers: nothing unknown, nothing defaulted. */
class ExperienceBundleReaderTest {

    @TempDir
    Path directory;

    private ExperienceBundle read(Map<String, Object> bundle) {
        return ExperienceTestBundles.read(bundle, directory);
    }

    private void assertRejected(Map<String, Object> bundle, String message) {
        assertThatThrownBy(() -> read(bundle)).isInstanceOf(SeedBundleException.class).hasMessageContaining(message);
    }

    @Test
    void readsAValidBundle() {
        ExperienceBundle bundle = read(ExperienceTestBundles.valid());

        assertThat(bundle.bundleVersion()).isEqualTo(1);
        assertThat(bundle.approval().reference()).isEqualTo("synthetic-review-1");
        assertThat(bundle.approval().date()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(bundle.experiences()).containsExactly(new ExperienceBundle.Experience("syn-exp-a",
                "Synthetic title syn-exp-a", "PLANET_VIEWER", EvidenceLabel.HYPOTHESIS,
                "Synthetic description of syn-exp-a.", List.of("syn-exp-topic-a")));
        assertThat(bundle.checksum()).matches("[0-9a-f]{64}");
    }

    @Test
    void theChecksumChangesWhenTheContentChanges() {
        String first = read(ExperienceTestBundles.valid()).checksum();
        Map<String, Object> changed = ExperienceTestBundles.valid();
        experiences(changed).get(0).put("title", "A different synthetic title");

        assertThat(read(changed).checksum()).isNotEqualTo(first);
    }

    @Test
    void aMissingFileIsRejected() {
        assertThatThrownBy(() -> ExperienceBundleReader.read(directory.resolve("nowhere")))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("Cannot read");
    }

    @Test
    void malformedJsonAndANonObjectRootAreRejected() {
        assertThatThrownBy(() -> ExperienceBundleReader.read(ExperienceTestBundles.writeRaw("{ not json", directory)))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("not valid JSON");
        assertThatThrownBy(() -> ExperienceBundleReader.read(ExperienceTestBundles.writeRaw("[]", directory)))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("JSON object");
    }

    @Test
    void anUnknownFieldIsRejectedAtEveryLevel() {
        Map<String, Object> root = ExperienceTestBundles.valid();
        root.put("extra", "x");
        assertRejected(root, "unknown field 'extra'");

        Map<String, Object> approval = ExperienceTestBundles.valid();
        ((Map<String, Object>) approval.get("approval")).put("extra", "x");
        assertRejected(approval, "unknown field 'extra'");

        Map<String, Object> item = ExperienceTestBundles.valid();
        experiences(item).get(0).put("config", "{}");
        assertRejected(item, "unknown field 'config'");

        Map<String, Object> status = ExperienceTestBundles.valid();
        experiences(status).get(0).put("publicationStatus", "DRAFT");
        assertRejected(status, "unknown field 'publicationStatus'");
    }

    @Test
    void aDuplicateJsonKeyIsRejected() {
        String json = """
                {"bundleVersion": 1, "approval": {"reference": "r", "date": "2026-01-01"},
                 "experiences": [{"slug": "a", "slug": "b", "title": "t", "experienceType": "PLANET_VIEWER",
                   "evidenceLabel": "HYPOTHESIS", "description": "d", "topics": ["t"]}]}
                """;

        assertThatThrownBy(() -> ExperienceBundleReader.read(ExperienceTestBundles.writeRaw(json, directory)))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("not valid JSON");
    }

    @Test
    void everyRequiredValueMustBePresent() {
        for (String field : List.of("slug", "title", "experienceType", "evidenceLabel", "description", "topics")) {
            Map<String, Object> bundle = ExperienceTestBundles.valid();
            experiences(bundle).get(0).remove(field);
            assertThatThrownBy(() -> read(bundle)).as(field).isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining(field);
        }
        for (String field : List.of("bundleVersion", "approval", "experiences")) {
            Map<String, Object> bundle = ExperienceTestBundles.valid();
            bundle.remove(field);
            assertThatThrownBy(() -> read(bundle)).as(field).isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining(field);
        }
        Map<String, Object> approvalReference = ExperienceTestBundles.valid();
        ((Map<String, Object>) approvalReference.get("approval")).remove("reference");
        assertRejected(approvalReference, "approval.reference");
        Map<String, Object> approvalDate = ExperienceTestBundles.valid();
        ((Map<String, Object>) approvalDate.get("approval")).remove("date");
        assertRejected(approvalDate, "approval.date");
    }

    @Test
    void nullValuesAreTreatedAsMissingNotAsDefaults() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("description", null);

        assertRejected(bundle, "description is required");
    }

    @Test
    void blankStringsAreRejected() {
        for (String field : List.of("slug", "title", "experienceType", "description")) {
            Map<String, Object> bundle = ExperienceTestBundles.valid();
            experiences(bundle).get(0).put(field, "   ");
            assertThatThrownBy(() -> read(bundle)).as(field).isInstanceOf(SeedBundleException.class)
                    .hasMessageContaining(field).hasMessageContaining("must not be blank");
        }
        Map<String, Object> blankTopic = ExperienceTestBundles.valid();
        experiences(blankTopic).get(0).put("topics", List.of(" "));
        assertRejected(blankTopic, "non-blank strings");
    }

    @Test
    void anInvalidOrLowercaseEvidenceLabelIsRejectedAndNeverDefaulted() {
        Map<String, Object> unknown = ExperienceTestBundles.valid();
        experiences(unknown).get(0).put("evidenceLabel", "PROVEN");
        assertRejected(unknown, "unknown value 'PROVEN'");

        Map<String, Object> lower = ExperienceTestBundles.valid();
        experiences(lower).get(0).put("evidenceLabel", "observed");
        assertRejected(lower, "unknown value 'observed'");
    }

    @Test
    void wrongJsonTypesAreRejected() {
        Map<String, Object> version = ExperienceTestBundles.valid();
        version.put("bundleVersion", "1");
        assertRejected(version, "bundleVersion must be an integer");

        Map<String, Object> topics = ExperienceTestBundles.valid();
        experiences(topics).get(0).put("topics", "syn-exp-topic-a");
        assertRejected(topics, "topics must be a JSON array");

        Map<String, Object> list = ExperienceTestBundles.valid();
        list.put("experiences", Map.of());
        assertRejected(list, "experiences must be a JSON array");

        Map<String, Object> title = ExperienceTestBundles.valid();
        experiences(title).get(0).put("title", 5);
        assertRejected(title, "title must be a string");
    }

    @Test
    void aBadApprovalDateIsRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        ((Map<String, Object>) bundle.get("approval")).put("date", "01/01/2026");

        assertRejected(bundle, "not an ISO date");
    }
}
