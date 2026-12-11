package com.exoverse.seed;

import com.exoverse.seed.ExperienceBundle.Experience;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Checks an {@link ExperienceBundle} without touching the database, and reports every problem at
 * once. Rules that need the database (every topic exists and is PUBLISHED, no topic ends up with
 * two PUBLISHED experiences) are checked by {@link ExperienceSeedLoader} before it writes anything.
 *
 * <p>Experience-specific by design: it shares nothing with {@link SeedBundleValidator} or
 * {@link RelationshipBundleValidator}, so their rules cannot change by accident.
 */
public final class ExperienceBundleValidator {

    /** The only bundle layout this loader understands. */
    static final int SUPPORTED_BUNDLE_VERSION = 1;

    /**
     * The approved {@code experience_type} vocabulary. The column is free text, so this list is the
     * only guard. Add a type here only together with an approved experience that uses it.
     */
    static final Set<String> APPROVED_TYPES = Set.of("PLANET_VIEWER");

    private static final Pattern SLUG = Pattern.compile("^[a-z0-9-]{1,120}$");

    /** Column sizes from {@code V1__core_schema.sql}; a database test compares them with the schema. */
    static final Map<String, Integer> COLUMN_LIMITS = Map.of(
            "experience.slug", 120,
            "experience.title", 255,
            "experience.experience_type", 40,
            "experience.description", 65535);

    private ExperienceBundleValidator() {
    }

    /** @throws SeedBundleException listing every problem found */
    public static void validate(ExperienceBundle bundle) {
        List<String> errors = check(bundle);
        if (!errors.isEmpty()) {
            throw new SeedBundleException("The experience bundle is invalid:\n - " + String.join("\n - ", errors));
        }
    }

    public static List<String> check(ExperienceBundle bundle) {
        List<String> errors = new ArrayList<>();
        if (bundle.bundleVersion() != SUPPORTED_BUNDLE_VERSION) {
            errors.add("bundleVersion must be " + SUPPORTED_BUNDLE_VERSION + " (found " + bundle.bundleVersion() + ")");
        }
        if (bundle.experiences().isEmpty()) {
            errors.add("the bundle contains no experiences");
        }

        Set<String> slugs = new HashSet<>();
        Map<String, List<String>> experiencesByTopic = new LinkedHashMap<>();
        for (Experience experience : bundle.experiences()) {
            String label = "experience '" + experience.slug() + "'";
            if (!SLUG.matcher(experience.slug()).matches()) {
                errors.add(label + ": slug must match ^[a-z0-9-]{1,120}$");
            }
            if (!slugs.add(experience.slug())) {
                errors.add(label + ": listed twice");
            }
            checkText(errors, label + ": title", "experience.title", experience.title());
            checkText(errors, label + ": description", "experience.description", experience.description());
            if (!APPROVED_TYPES.contains(experience.experienceType())) {
                errors.add(label + ": experienceType '" + experience.experienceType()
                        + "' is not in the approved vocabulary " + APPROVED_TYPES.stream().sorted().toList());
            }
            if (experience.topics().isEmpty()) {
                errors.add(label + ": topics must list at least one topic");
            }
            Set<String> own = new HashSet<>();
            for (String topic : experience.topics()) {
                if (!SLUG.matcher(topic).matches()) {
                    errors.add(label + ": topic '" + topic + "' must match ^[a-z0-9-]{1,120}$");
                }
                if (!own.add(topic)) {
                    errors.add(label + ": topic '" + topic + "' is listed twice");
                } else {
                    experiencesByTopic.computeIfAbsent(topic, t -> new ArrayList<>()).add(experience.slug());
                }
            }
        }
        // Every experience in a bundle is PUBLISHED, so two of them on one topic break the rule.
        experiencesByTopic.forEach((topic, owners) -> {
            if (owners.size() > 1) {
                errors.add("topic '" + topic + "' would be linked to more than one published experience: "
                        + owners + " (at most one is allowed)");
            }
        });
        return errors;
    }

    /** Non-blank, no surrounding whitespace, and small enough for its column. */
    private static void checkText(List<String> errors, String what, String column, String value) {
        if (value.isBlank()) {
            errors.add(what + " must not be blank");
        } else if (!value.equals(value.strip())) {
            errors.add(what + " must not start or end with whitespace");
        }
        int limit = COLUMN_LIMITS.get(column);
        // TEXT is limited in bytes, VARCHAR in characters.
        boolean tooLong = column.equals("experience.description")
                ? value.getBytes(StandardCharsets.UTF_8).length > limit
                : value.codePointCount(0, value.length()) > limit;
        if (tooLong) {
            errors.add(what + " is longer than " + limit + (column.equals("experience.description")
                    ? " bytes" : " characters") + " (" + column + ")");
        }
    }
}
