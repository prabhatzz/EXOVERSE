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
 * Builds clearly <b>synthetic</b> relationship bundles for tests. Nothing here is scientific
 * data: topic slugs, labels, explanations and the DOI (prefix 10.9999) are invented, so they can
 * never be mistaken for approved relationships.
 */
final class RelationshipTestBundles {

    static final String TOPIC_A = "syn-rel-a";
    static final String TOPIC_B = "syn-rel-b";
    static final String TOPIC_C = "syn-rel-c";
    static final String DOI = "10.9999/synthetic.relationships";
    static final String IDENTITY = "doi:" + DOI;

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private RelationshipTestBundles() {
    }

    /** A mutable, valid bundle with one type and one edge (A to B). */
    static Map<String, Object> valid() {
        Map<String, Object> approval = new LinkedHashMap<>();
        approval.put("reference", "synthetic-review-1");
        approval.put("date", "2026-01-01");

        Map<String, Object> bundle = new LinkedHashMap<>();
        bundle.put("bundleVersion", "synthetic-1");
        bundle.put("approval", approval);
        bundle.put("relationshipTypes", new ArrayList<>(List.of(type("SYN_ORBITS", "synthetic orbits",
                "synthetic is orbited by"))));
        bundle.put("relationships", new ArrayList<>(List.of(edge(TOPIC_A, TOPIC_B, "SYN_ORBITS",
                "Synthetic explanation.", 1))));
        return bundle;
    }

    static Map<String, Object> type(String code, String label, String inverseLabel) {
        Map<String, Object> type = new LinkedHashMap<>();
        type.put("code", code);
        type.put("label", label);
        type.put("inverseLabel", inverseLabel);
        return type;
    }

    static Map<String, Object> edge(String source, String target, String type, String explanation, int priority) {
        Map<String, Object> edge = new LinkedHashMap<>();
        edge.put("sourceTopic", source);
        edge.put("targetTopic", target);
        edge.put("type", type);
        edge.put("explanation", explanation);
        edge.put("displayPriority", priority);
        edge.put("sourceIdentity", IDENTITY);
        return edge;
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> types(Map<String, Object> bundle) {
        return (List<Map<String, Object>>) bundle.get("relationshipTypes");
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> edges(Map<String, Object> bundle) {
        return (List<Map<String, Object>>) bundle.get("relationships");
    }

    /** Writes {@code relationships.json} into the directory and returns the directory. */
    static Path write(Map<String, Object> bundle, Path directory) {
        return writeRaw(MAPPER.writeValueAsString(bundle), directory);
    }

    static Path writeRaw(String json, Path directory) {
        try {
            Files.createDirectories(directory);
            Files.writeString(directory.resolve(RelationshipBundleReader.RELATIONSHIPS_FILE), json);
            return directory;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    static RelationshipBundle read(Map<String, Object> bundle, Path directory) {
        return RelationshipBundleReader.read(write(bundle, directory));
    }
}
