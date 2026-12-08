package com.exoverse.seed;

import com.exoverse.seed.RelationshipBundle.Relationship;
import com.exoverse.seed.RelationshipBundle.RelationshipType;
import com.exoverse.topics.domain.SourceIdentity;
import com.exoverse.topics.domain.UnidentifiableSourceException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Checks a {@link RelationshipBundle} without touching the database, and reports every problem
 * at once. Rules that need the database (both topics PUBLISHED, source present and VERIFIED) are
 * checked by {@link RelationshipSeedLoader} before it writes anything.
 *
 * <p>Relationship-specific by design: it shares nothing with {@link SeedBundleValidator}, so the
 * rules for the main bundle cannot change by accident.
 *
 * <p>Policy (owner-approved): a reciprocal edge with the <b>same</b> relationship type (A to B and
 * B to A) is rejected, because each relationship is stored once and the inverse label expresses the
 * other direction. Different types between the same two topics are allowed.
 */
public final class RelationshipBundleValidator {

    /** Uppercase snake case, starting with a letter, at most 40 characters ({@code relationship_type.code}). */
    private static final Pattern TYPE_CODE = Pattern.compile("^[A-Z][A-Z0-9_]{0,39}$");
    private static final Pattern TOPIC_SLUG = Pattern.compile("^[a-z0-9-]{1,120}$");

    /** Column sizes from {@code V1__core_schema.sql}; a database test compares them with the schema. */
    static final Map<String, Integer> COLUMN_LIMITS = Map.of(
            "relationship_type.code", 40,
            "relationship_type.label", 120,
            "relationship_type.inverse_label", 120,
            "topic_relationship.explanation", 500);

    private RelationshipBundleValidator() {
    }

    /** @throws SeedBundleException listing every problem found */
    public static void validate(RelationshipBundle bundle) {
        List<String> errors = check(bundle);
        if (!errors.isEmpty()) {
            throw new SeedBundleException("The relationship bundle is invalid:\n - " + String.join("\n - ", errors));
        }
    }

    public static List<String> check(RelationshipBundle bundle) {
        List<String> errors = new ArrayList<>();
        if (bundle.relationshipTypes().isEmpty() && bundle.relationships().isEmpty()) {
            errors.add("the bundle contains no relationship types and no relationships");
        }

        Map<String, RelationshipType> types = new LinkedHashMap<>();
        for (RelationshipType type : bundle.relationshipTypes()) {
            checkType(errors, type);
            if (types.put(type.code(), type) != null) {
                errors.add("duplicate relationship type code '" + type.code() + "'");
            }
        }

        Set<String> edges = new HashSet<>();
        Set<String> reported = new HashSet<>();
        for (Relationship edge : bundle.relationships()) {
            String label = label(edge);
            if (!TOPIC_SLUG.matcher(edge.sourceTopic()).matches()) {
                errors.add(label + ": sourceTopic must match ^[a-z0-9-]{1,120}$");
            }
            if (!TOPIC_SLUG.matcher(edge.targetTopic()).matches()) {
                errors.add(label + ": targetTopic must match ^[a-z0-9-]{1,120}$");
            }
            if (edge.sourceTopic().equals(edge.targetTopic())) {
                errors.add(label + ": a topic cannot be related to itself");
            }
            if (!TYPE_CODE.matcher(edge.type()).matches()) {
                errors.add(label + ": type '" + edge.type() + "' must be uppercase snake case");
            }
            checkText(errors, label + ": explanation", "topic_relationship.explanation", edge.explanation());
            checkIdentity(errors, label, edge.sourceIdentity());

            String key = key(edge.sourceTopic(), edge.targetTopic(), edge.type());
            if (!edges.add(key)) {
                errors.add(label + ": listed twice");
            }
            String reverse = key(edge.targetTopic(), edge.sourceTopic(), edge.type());
            if (edges.contains(reverse) && reported.add(key.compareTo(reverse) < 0 ? key : reverse)) {
                errors.add(label + ": the reverse edge with the same type is also listed; store a relationship "
                        + "once and let the inverse label express the other direction");
            }
        }
        return errors;
    }

    private static void checkType(List<String> errors, RelationshipType type) {
        String what = "relationship type '" + type.code() + "'";
        if (!TYPE_CODE.matcher(type.code()).matches()) {
            errors.add(what + ": code must be uppercase snake case (^[A-Z][A-Z0-9_]{0,39}$)");
        }
        checkText(errors, what + ": label", "relationship_type.label", type.label());
        checkText(errors, what + ": inverseLabel", "relationship_type.inverse_label", type.inverseLabel());
    }

    /** Non-blank, no surrounding whitespace, and short enough for its column. */
    private static void checkText(List<String> errors, String what, String column, String value) {
        if (value.isBlank()) {
            errors.add(what + " must not be blank");
        } else if (!value.equals(value.strip())) {
            errors.add(what + " must not start or end with whitespace");
        }
        int limit = COLUMN_LIMITS.get(column);
        if (value.codePointCount(0, value.length()) > limit) {
            errors.add(what + " is longer than " + limit + " characters (" + column + ")");
        }
    }

    private static void checkIdentity(List<String> errors, String label, String identity) {
        try {
            String canonical = canonicalIdentity(identity).value();
            if (!canonical.equals(identity)) {
                errors.add(label + ": sourceIdentity '" + identity + "' must be written in canonical form '"
                        + canonical + "'");
            }
        } catch (UnidentifiableSourceException e) {
            errors.add(label + ": sourceIdentity '" + identity + "' is not valid: " + e.getMessage());
        }
    }

    /**
     * Parses {@code doi:...}, {@code arxiv:...} or {@code url:...} into a {@link SourceIdentity}.
     *
     * @throws UnidentifiableSourceException if the prefix is unknown or the identifier is malformed
     */
    static SourceIdentity canonicalIdentity(String identity) {
        if (identity.startsWith("doi:")) {
            return SourceIdentity.of(identity.substring(4), null, null);
        }
        if (identity.startsWith("arxiv:")) {
            return SourceIdentity.of(null, identity.substring(6), null);
        }
        if (identity.startsWith("url:")) {
            return SourceIdentity.of(null, null, identity.substring(4));
        }
        throw new UnidentifiableSourceException("it must start with doi:, arxiv: or url:");
    }

    private static String key(String source, String target, String type) {
        return source + "|" + target + "|" + type;
    }

    private static String label(Relationship edge) {
        return "relationship " + edge.sourceTopic() + " -> " + edge.targetTopic() + " (" + edge.type() + ")";
    }
}
