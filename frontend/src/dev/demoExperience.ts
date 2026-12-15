import type { ExperienceDetail, ExperienceSummary } from "../features/experience/types";

/**
 * Local demo only. Synthetic: not a scientific record, not a model of any real world, and not seed data.
 * It is never sent to or read from the API or the database.
 */
export const DEMO_SLUG = "demo-synthetic-sphere";

export const demoSummary: ExperienceSummary = {
  slug: DEMO_SLUG,
  title: "Synthetic demo sphere",
  experienceType: "PLANET_VIEWER",
};

/**
 * The demo makes no scientific claim, so it has no evidence label. The launcher is told not to show one
 * (showEvidence={false}) and the scene never reads it, which is why the production type's required
 * evidenceLabel is left out here and the cast in PlanetViewerDemoPage is safe.
 */
export const demoDetail: Omit<ExperienceDetail, "evidenceLabel"> = {
  ...demoSummary,
  description: "Synthetic demonstration data, not a scientific record. A procedural sphere with a latitude and longitude grid; it does not model any real world.",
};
