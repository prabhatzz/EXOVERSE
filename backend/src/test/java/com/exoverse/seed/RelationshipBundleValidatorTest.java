package com.exoverse.seed;

import static com.exoverse.seed.RelationshipTestBundles.edge;
import static com.exoverse.seed.RelationshipTestBundles.edges;
import static com.exoverse.seed.RelationshipTestBundles.type;
import static com.exoverse.seed.RelationshipTestBundles.types;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Database-free rules of the relationship bundle. */
class RelationshipBundleValidatorTest {

    @TempDir
    Path directory;

    private List<String> check(Map<String, Object> bundle) {
        return RelationshipBundleValidator.check(RelationshipTestBundles.read(bundle, directory));
    }

    private void assertInvalid(Map<String, Object> bundle, String message) {
        assertThat(check(bundle)).anyMatch(error -> error.contains(message));
        assertThatThrownBy(() -> RelationshipBundleValidator.validate(RelationshipTestBundles.read(bundle, directory)))
                .isInstanceOf(SeedBundleException.class).hasMessageContaining(message);
    }

    @Test
    void aValidBundlePasses() {
        assertThat(check(RelationshipTestBundles.valid())).isEmpty();
    }

    @Test
    void differentTypesBetweenTheSameTopicsAreAllowed() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        types(bundle).add(type("SYN_OTHER", "synthetic other", "synthetic other inverse"));
        edges(bundle).add(edge("syn-rel-a", "syn-rel-b", "SYN_OTHER", "Another synthetic explanation.", 2));
        edges(bundle).add(edge("syn-rel-b", "syn-rel-a", "SYN_OTHER_2", "Reverse, different type.", 3));
        types(bundle).add(type("SYN_OTHER_2", "synthetic other 2", "synthetic other 2 inverse"));

        assertThat(check(bundle)).isEmpty();
    }

    @Test
    void aReciprocalEdgeWithTheSameTypeIsRejectedInEitherOrder() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).add(edge("syn-rel-b", "syn-rel-a", "SYN_ORBITS", "Synthetic reverse.", 2));
        assertInvalid(bundle, "reverse edge with the same type");

        Map<String, Object> reversedOrder = RelationshipTestBundles.valid();
        edges(reversedOrder).add(0, edge("syn-rel-b", "syn-rel-a", "SYN_ORBITS", "Synthetic reverse.", 2));
        assertInvalid(reversedOrder, "reverse edge with the same type");
    }

    @Test
    void aReciprocalPairIsReportedOnce() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).add(edge("syn-rel-b", "syn-rel-a", "SYN_ORBITS", "Synthetic reverse.", 2));

        assertThat(check(bundle)).filteredOn(error -> error.contains("reverse edge")).hasSize(1);
    }

    @Test
    void aDuplicateEdgeIsRejected() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).add(edge("syn-rel-a", "syn-rel-b", "SYN_ORBITS", "Same edge again.", 9));

        assertInvalid(bundle, "listed twice");
    }

    @Test
    void aSelfEdgeIsRejected() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).add(edge("syn-rel-a", "syn-rel-a", "SYN_ORBITS", "Synthetic.", 2));

        assertInvalid(bundle, "cannot be related to itself");
    }

    @Test
    void relationshipTypeCodesMustBeUppercaseSnakeCase() {
        for (String bad : new String[] {"syn_orbits", "Syn_Orbits", "SYN-ORBITS", "1SYN", "_SYN", "SYN ORBITS",
                "A".repeat(41)}) {
            Map<String, Object> bundle = RelationshipTestBundles.valid();
            types(bundle).get(0).put("code", bad);
            edges(bundle).get(0).put("type", bad);
            assertInvalid(bundle, "uppercase snake case");
        }
        Map<String, Object> longestAllowed = RelationshipTestBundles.valid();
        types(longestAllowed).get(0).put("code", "A".repeat(40));
        edges(longestAllowed).get(0).put("type", "A".repeat(40));
        assertThat(check(longestAllowed)).isEmpty();
    }

    @Test
    void aDuplicateTypeCodeIsRejected() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        types(bundle).add(type("SYN_ORBITS", "another label", "another inverse"));

        assertInvalid(bundle, "duplicate relationship type code");
    }

    @Test
    void textMustNotHaveSurroundingWhitespaceOrExceedTheColumn() {
        Map<String, Object> padded = RelationshipTestBundles.valid();
        types(padded).get(0).put("inverseLabel", " padded ");
        assertInvalid(padded, "must not start or end with whitespace");

        Map<String, Object> longLabel = RelationshipTestBundles.valid();
        types(longLabel).get(0).put("label", "x".repeat(121));
        assertInvalid(longLabel, "longer than 120");

        Map<String, Object> longExplanation = RelationshipTestBundles.valid();
        edges(longExplanation).get(0).put("explanation", "x".repeat(501));
        assertInvalid(longExplanation, "longer than 500");

        Map<String, Object> maxExplanation = RelationshipTestBundles.valid();
        edges(maxExplanation).get(0).put("explanation", "x".repeat(500));
        assertThat(check(maxExplanation)).isEmpty();
    }

    @Test
    void topicSlugsMustBeValid() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        edges(bundle).get(0).put("targetTopic", "Not A Slug");

        assertInvalid(bundle, "targetTopic must match");
    }

    @Test
    void theSourceIdentityMustBeCanonicalAndWellFormed() {
        Map<String, Object> noPrefix = RelationshipTestBundles.valid();
        edges(noPrefix).get(0).put("sourceIdentity", "10.9999/synthetic");
        assertInvalid(noPrefix, "must start with doi:, arxiv: or url:");

        Map<String, Object> malformed = RelationshipTestBundles.valid();
        edges(malformed).get(0).put("sourceIdentity", "doi:not-a-doi");
        assertInvalid(malformed, "Malformed DOI");

        Map<String, Object> notCanonical = RelationshipTestBundles.valid();
        edges(notCanonical).get(0).put("sourceIdentity", "doi:10.9999/SYNTHETIC.RELATIONSHIPS");
        assertInvalid(notCanonical, "canonical form 'doi:10.9999/synthetic.relationships'");
    }

    @Test
    void anEmptyBundleIsRejected() {
        Map<String, Object> bundle = RelationshipTestBundles.valid();
        types(bundle).clear();
        edges(bundle).clear();

        assertInvalid(bundle, "no relationship types and no relationships");
    }

    @Test
    void theColumnLimitsMatchTheMigratedSchema() {
        org.springframework.jdbc.core.JdbcTemplate jdbc = new org.springframework.jdbc.core.JdbcTemplate(
                com.exoverse.support.MySqlTestDatabase.freshMigratedDataSource());

        RelationshipBundleValidator.COLUMN_LIMITS.forEach((column, limit) -> {
            String[] parts = column.split("\\.");
            Integer actual = jdbc.queryForObject("SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?", Integer.class,
                    parts[0], parts[1]);
            assertThat(actual).as(column).isEqualTo(limit);
        });
    }
}
