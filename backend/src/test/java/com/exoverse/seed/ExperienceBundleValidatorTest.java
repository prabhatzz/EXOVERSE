package com.exoverse.seed;

import static com.exoverse.seed.ExperienceTestBundles.EXPERIENCE_B;
import static com.exoverse.seed.ExperienceTestBundles.TOPIC_A;
import static com.exoverse.seed.ExperienceTestBundles.TOPIC_B;
import static com.exoverse.seed.ExperienceTestBundles.experience;
import static com.exoverse.seed.ExperienceTestBundles.experiences;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.exoverse.support.MySqlTestDatabase;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;

/** The rules that need no database. Everything here is synthetic. */
class ExperienceBundleValidatorTest {

    @TempDir
    Path directory;

    private List<String> errors(Map<String, Object> bundle) {
        return ExperienceBundleValidator.check(ExperienceTestBundles.read(bundle, directory));
    }

    @Test
    void aValidBundleHasNoErrors() {
        assertThat(errors(ExperienceTestBundles.valid())).isEmpty();
    }

    @Test
    void anEmptyBundleIsRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).clear();

        assertThat(errors(bundle)).containsExactly("the bundle contains no experiences");
    }

    @Test
    void onlyBundleVersionOneIsSupported() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        bundle.put("bundleVersion", 2);

        assertThat(errors(bundle)).singleElement().asString().contains("bundleVersion must be 1");
    }

    @Test
    void anExperienceTypeOutsideTheApprovedVocabularyIsRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("experienceType", "GALAXY_VIEWER");

        assertThat(errors(bundle)).singleElement().asString()
                .contains("GALAXY_VIEWER").contains("not in the approved vocabulary").contains("PLANET_VIEWER");
    }

    @Test
    void experienceTypeIsCaseSensitive() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("experienceType", "planet_viewer");

        assertThat(errors(bundle)).singleElement().asString().contains("not in the approved vocabulary");
    }

    @Test
    void theApprovedVocabularyIsExactlyPlanetViewer() {
        assertThat(ExperienceBundleValidator.APPROVED_TYPES).containsExactly("PLANET_VIEWER");
    }

    @Test
    void invalidSlugsAreRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("slug", "Bad_Slug");
        experiences(bundle).get(0).put("topics", List.of("Bad Topic"));

        assertThat(errors(bundle)).anyMatch(e -> e.contains("slug must match"))
                .anyMatch(e -> e.contains("topic 'Bad Topic' must match"));
    }

    @Test
    void surroundingWhitespaceAndTooLongValuesAreRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("title", " padded ");
        experiences(bundle).get(0).put("description", "x".repeat(65536));

        assertThat(errors(bundle)).anyMatch(e -> e.contains("title must not start or end with whitespace"))
                .anyMatch(e -> e.contains("description is longer than 65535 bytes"));
        Map<String, Object> longTitle = ExperienceTestBundles.valid();
        experiences(longTitle).get(0).put("title", "t".repeat(256));
        assertThat(errors(longTitle)).singleElement().asString().contains("longer than 255 characters");
    }

    @Test
    void anExperienceNeedsAtLeastOneTopicAndNoDuplicates() {
        Map<String, Object> none = ExperienceTestBundles.valid();
        experiences(none).get(0).put("topics", List.of());
        assertThat(errors(none)).singleElement().asString().contains("at least one topic");

        Map<String, Object> twice = ExperienceTestBundles.valid();
        experiences(twice).get(0).put("topics", List.of(TOPIC_A, TOPIC_A));
        assertThat(errors(twice)).singleElement().asString().contains("listed twice");
    }

    @Test
    void aDuplicateExperienceSlugIsRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).add(experience("syn-exp-a", TOPIC_B));

        assertThat(errors(bundle)).anyMatch(e -> e.contains("'syn-exp-a': listed twice"));
    }

    @Test
    void twoExperiencesOnTheSameTopicAreRejected() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).add(experience(EXPERIENCE_B, TOPIC_A));

        assertThat(errors(bundle)).singleElement().asString()
                .contains("topic '" + TOPIC_A + "'").contains("more than one published experience")
                .contains("syn-exp-a").contains(EXPERIENCE_B);
    }

    @Test
    void anExperienceMayCoverSeveralTopicsAndTwoExperiencesMayCoverDifferentTopics() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("topics", List.of(TOPIC_A, TOPIC_B));
        experiences(bundle).add(experience(EXPERIENCE_B, "syn-exp-topic-c"));

        assertThat(errors(bundle)).isEmpty();
    }

    @Test
    void everyProblemIsReportedAtOnce() {
        Map<String, Object> bundle = ExperienceTestBundles.valid();
        experiences(bundle).get(0).put("experienceType", "NOPE");
        experiences(bundle).add(experience(EXPERIENCE_B, TOPIC_A));

        assertThatThrownBy(() -> ExperienceBundleValidator.validate(ExperienceTestBundles.read(bundle, directory)))
                .isInstanceOf(SeedBundleException.class)
                .hasMessageContaining("NOPE").hasMessageContaining("more than one published experience");
    }

    @Test
    void theColumnLimitsMatchTheSchema() {
        JdbcTemplate jdbc = new JdbcTemplate(MySqlTestDatabase.freshMigratedDataSource());

        ExperienceBundleValidator.COLUMN_LIMITS.forEach((column, limit) -> {
            String[] parts = column.split("\\.");
            Integer actual = jdbc.queryForObject("SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?", Integer.class,
                    parts[0], parts[1]);
            assertThat(actual).as(column).isEqualTo(limit);
        });
    }
}
