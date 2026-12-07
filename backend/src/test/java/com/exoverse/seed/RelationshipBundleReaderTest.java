package com.exoverse.seed;

import static com.exoverse.seed.RelationshipTestBundles.edges;
import static com.exoverse.seed.RelationshipTestBundles.types;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.seed.RelationshipBundle.Relationship;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The relationship reader is strict like the main bundle reader: nothing unknown, nothing defaulted. */
class RelationshipBundleReaderTest {

    @TempDir
    Path directory;

    private RelationshipBundle read(Map<String, Object> bundle) {
        return RelationshipTestBundles.read(bundle, directory);
    }

    private void assertRejected(Map<String, Object> bundle, String message) {
        assertThatThrownBy(() -> read(bundle)).isInstanceOf(SeedBundleException.class).hasMessageContaining(message);
    }

    @Test
    void readsAValidBundleWithBundleLevelApproval() {
        RelationshipBundle bundle = read(RelationshipTestBundles.valid());

        assertThat(bundle.bundleVersion()).isEqualTo("synthetic-1");
        assertThat(bundle.approval().reference()).isEqualTo("synthetic-review-1");
        assertThat(bundle.approval().date()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(bundle.relationshipTypes()).hasSize(1);
        assertThat(bundle.relationshipTypes().get(0).inverseLabel()).isEqualTo("synthetic is orbited by");
        assertThat(bundle.relationships()).containsExactly(new Relationship(RelationshipTestBundles.TOPIC_A,
                RelationshipTestBundles.TOPIC_B, "SYN_ORBITS", "Synthetic explanation.", 1,
                RelationshipTestBundles.IDENTITY));
        assertThat(bundle.checksum()).matches("[0-9a-f]{64}");
    }

    @Test
    void theChecksumChangesWhenTheContentChanges() {
        String first = read(RelationshipTestBundles.valid()).checksum();
        Map<String, Object> changed = RelationshipTestBundles.valid();
        edges(changed).get(0).put("explanation", "A different synthetic explanation.");

        assertThat(read(changed).checksum()).isNotEqualTo(first);
    }

    @Test
    void aMissingFileIsRejected() {
        assertThatThrownBy(() -> RelationshipBundleReader.read(directory.resolve("nowhere")))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("Cannot read");
    }

    @Test
    void anUnknownFieldIsRejectedAtEveryLevel() {
        Map<String, Object> root = RelationshipTestBundles.valid();
        root.put("media", "x");
        assertRejected(root, "unknown field 'media'");

        Map<String, Object> inType = RelationshipTestBundles.valid();
        types(inType).get(0).put("symmetric", true);
        assertRejected(inType, "unknown field 'symmetric'");

        Map<String, Object> inEdge = RelationshipTestBundles.valid();
        edges(inEdge).get(0).put("approval", Map.of());
        assertRejected(inEdge, "unknown field 'approval'");
    }

    @Test
    void aDuplicateJsonKeyIsRejected() {
        String json = """
                {"bundleVersion":"v1","bundleVersion":"v2",
                 "approval":{"reference":"r","date":"2026-01-01"},
                 "relationshipTypes":[],"relationships":[]}
                """;

        assertThatThrownBy(() -> RelationshipBundleReader.read(RelationshipTestBundles.writeRaw(json, directory)))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining("not valid JSON");
    }

    @Test
    @SuppressWarnings("unchecked")
    void theBundleLevelApprovalIsRequired() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        bundle.remove("approval");
        assertRejected(bundle, "approval is required");

        Map<String, Object> noDate = RelationshipTestBundles.valid();
        ((Map<String, Object>) noDate.get("approval")).remove("date");
        assertRejected(noDate, "approval.date is required");
    }

    @Test
    void anExplicitDisplayPriorityIsRequiredAndMustBeAnInteger() {
        Map<String, Object> missing = RelationshipTestBundles.valid();
        edges(missing).get(0).remove("displayPriority");
        assertRejected(missing, "displayPriority is required");

        Map<String, Object> text = RelationshipTestBundles.valid();
        edges(text).get(0).put("displayPriority", "1");
        assertRejected(text, "displayPriority must be an integer");
    }

    @Test
    void anExplicitInverseLabelIsRequiredNothingIsInferred() {
        Map<String, Object> missing = RelationshipTestBundles.valid();
        types(missing).get(0).remove("inverseLabel");
        assertRejected(missing, "inverseLabel is required");

        Map<String, Object> nullValue = RelationshipTestBundles.valid();
        types(nullValue).get(0).put("inverseLabel", null);
        assertRejected(nullValue, "inverseLabel is required");
    }

    @Test
    void blankStringsAreRejectedNotDefaulted() {
        Map<String, Object> explanation = RelationshipTestBundles.valid();
        edges(explanation).get(0).put("explanation", "   ");
        assertRejected(explanation, "explanation must not be blank");

        Map<String, Object> label = RelationshipTestBundles.valid();
        types(label).get(0).put("label", "");
        assertRejected(label, "label must not be blank");
    }

    @Test
    void everyRequiredEdgeFieldIsRequired() {
        for (String field : new String[] {"sourceTopic", "targetTopic", "type", "explanation", "sourceIdentity"}) {
            Map<String, Object> bundle = RelationshipTestBundles.valid();
            edges(bundle).get(0).remove(field);
            assertRejected(bundle, field + " is required");
        }
    }
}
