package com.exoverse.seed;

import com.exoverse.seed.SeedBundle.Approval;
import java.util.List;

/**
 * The parsed content of one reviewed relationship bundle ({@code relationships.json}), kept apart
 * from {@link SeedBundle}. Plain data: nothing here talks to the database and nothing is
 * defaulted. Topics are referred to by slug, the source by identity string (for example
 * {@code doi:10.1234/abc}) and the relationship type by code, never by database id.
 *
 * <p>One bundle-level {@link Approval} records the editorial review of the whole set. Like the
 * approvals of the main bundle it is required and validated but not stored in the database.
 */
public record RelationshipBundle(
        String bundleVersion,
        String checksum,
        Approval approval,
        List<RelationshipType> relationshipTypes,
        List<Relationship> relationships) {

    /**
     * A relationship vocabulary entry. {@code inverseLabel} is always explicit: a type that reads
     * the same in both directions states the same text twice, it never relies on a missing value.
     */
    public record RelationshipType(String code, String label, String inverseLabel) {
    }

    /** One directed edge from {@code sourceTopic} to {@code targetTopic}. */
    public record Relationship(
            String sourceTopic,
            String targetTopic,
            String type,
            String explanation,
            int displayPriority,
            String sourceIdentity) {
    }
}
