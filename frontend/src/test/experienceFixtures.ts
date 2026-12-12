import type { ExperienceDetail, ExperienceSummary } from "../features/experience/types";

/** Clearly synthetic test data; none of it is scientific content or application seed data. */
export const experienceSummary: ExperienceSummary = {
  slug: "synthetic-experience",
  title: "Synthetic experience",
  experienceType: "PLANET_VIEWER",
};

export const experienceDetail: ExperienceDetail = {
  ...experienceSummary,
  evidenceLabel: "HYPOTHESIS",
  description: "Synthetic experience description.",
};

export const experienceUrl = "*/api/v1/experiences/:slug";
