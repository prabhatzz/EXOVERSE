import { SYNTHETIC_PLANET, type SyntheticPlanetSummary } from "../features/experience/synthetic";
import type { ExperienceDetail } from "../features/experience/types";

/** Clearly synthetic test data; none of it is scientific content or application seed data. */
export const experienceSummary: SyntheticPlanetSummary = {
  slug: "synthetic-experience",
  title: "Synthetic experience",
  experienceType: SYNTHETIC_PLANET,
};

export const experienceDetail: ExperienceDetail = {
  ...experienceSummary,
  evidenceLabel: "HYPOTHESIS",
  description: "Synthetic experience description.",
};

export const experienceUrl = "*/api/v1/experiences/:slug";
