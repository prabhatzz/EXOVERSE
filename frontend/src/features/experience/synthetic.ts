import type { ExperienceSummary } from "./types";

/**
 * The `experienceType` that marks an experience as synthetic. Only it may have the invented planet: its surface,
 * light, turning and still picture (owner decision VIS-C12). The backend sends it; nothing here works it out from a
 * name or an address.
 *
 * It is for test fixtures and the local demo. The seed loader accepts PLANET_VIEWER alone, the type of real worlds,
 * so no approved bundle can carry this one.
 */
export const SYNTHETIC_PLANET = "SYNTHETIC_PLANET_VIEWER";

/** An experience that has been checked with `isSyntheticPlanet`. The launcher takes no other. */
export interface SyntheticPlanetSummary extends ExperienceSummary {
  experienceType: typeof SYNTHETIC_PLANET;
}

/** Everything that is not marked, including a type this version does not know, counts as real. */
export function isSyntheticPlanet(experience: ExperienceSummary): experience is SyntheticPlanetSummary {
  return experience.experienceType === SYNTHETIC_PLANET;
}
