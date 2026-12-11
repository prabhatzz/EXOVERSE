package com.exoverse.experiences.api.dto;

/**
 * The few fields a topic page needs to offer its published experience: where to go
 * ({@code slug}), what to call it ({@code title}) and what kind it is ({@code experienceType}, the
 * stored free text of {@code experience.experience_type}). Nothing else about the experience, and
 * no internal id, is exposed here; the full record is {@link ExperienceDetailDto}.
 */
public record ExperienceSummaryDto(String slug, String title, String experienceType) {
}
