package com.exoverse.seed;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.seed.SeedBundle.Approval;
import java.util.List;

/**
 * The parsed content of one reviewed experience bundle ({@code experiences.json}), kept apart from
 * {@link SeedBundle} and {@link RelationshipBundle}. Plain data: nothing here talks to the database
 * and nothing is defaulted. Topics are referred to by slug, never by database id.
 *
 * <p>One bundle-level {@link Approval} records the editorial review of the whole set. Like the
 * approvals of the other bundles it is required and validated but not stored in the database.
 * Every experience in an approved bundle is stored as PUBLISHED: the bundle has no status field,
 * so a draft cannot be loaded by accident.
 */
public record ExperienceBundle(
        int bundleVersion,
        String checksum,
        Approval approval,
        List<Experience> experiences) {

    /**
     * One experience. {@code experienceType} is the stored text of {@code experience.experience_type}
     * (checked against the approved vocabulary by {@link ExperienceBundleValidator}).
     */
    public record Experience(
            String slug,
            String title,
            String experienceType,
            EvidenceLabel evidenceLabel,
            String description,
            List<String> topics) {
    }
}
