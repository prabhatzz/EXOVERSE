package com.exoverse.seed;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.json.JsonMapper;

/**
 * Builds clearly <b>synthetic</b> experience bundles for tests. Nothing here is approved content:
 * slugs, titles and descriptions are invented, so they can never be mistaken for a real experience.
 */
final class ExperienceTestBundles {

    static final String TOPIC_A = "syn-exp-topic-a";
    static final String TOPIC_B = "syn-exp-topic-b";
    static final String TOPIC_C = "syn-exp-topic-c";
    static final String EXPERIENCE_A = "syn-exp-a";
    static final String EXPERIENCE_B = "syn-exp-b";

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private ExperienceTestBundles() {
    }

    /** A mutable, valid bundle with one experience linked to topic A. */
    static Map<String, Object> valid() {
        Map<String, Object> approval = new LinkedHashMap<>();
        approval.put("reference", "synthetic-review-1");
        approval.put("date", "2026-01-01");

        Map<String, Object> bundle = new LinkedHashMap<>();
        bundle.put("bundleVersion", 1);
        bundle.put("approval", approval);
        bundle.put("experiences", new ArrayList<>(List.of(experience(EXPERIENCE_A, TOPIC_A))));
        return bundle;
    }

    static Map<String, Object> experience(String slug, String... topics) {
        Map<String, Object> experience = new LinkedHashMap<>();
        experience.put("slug", slug);
        experience.put("title", "Synthetic title " + slug);
        experience.put("experienceType", "PLANET_VIEWER");
        experience.put("evidenceLabel", "HYPOTHESIS");
        experience.put("description", "Synthetic description of " + slug + ".");
        experience.put("topics", new ArrayList<>(List.of(topics)));
        return experience;
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> experiences(Map<String, Object> bundle) {
        return (List<Map<String, Object>>) bundle.get("experiences");
    }

    /** Writes {@code experiences.json} into the directory and returns the directory. */
    static Path write(Map<String, Object> bundle, Path directory) {
        return writeRaw(MAPPER.writeValueAsString(bundle), directory);
    }

    static Path writeRaw(String json, Path directory) {
        try {
            Files.createDirectories(directory);
            Files.writeString(directory.resolve(ExperienceBundleReader.EXPERIENCES_FILE), json);
            return directory;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    static ExperienceBundle read(Map<String, Object> bundle, Path directory) {
        return ExperienceBundleReader.read(write(bundle, directory));
    }
}
