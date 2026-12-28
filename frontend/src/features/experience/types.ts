import type { EvidenceLabel } from "../../lib/scientificLabels";

/**
 * ExperienceSummaryDto: the topic's one published experience, as embedded in the topic detail.
 * `experienceType` is the stored free text of the backend column (no vocabulary is enforced there),
 * so it stays a plain string here.
 */
export interface ExperienceSummary {
  slug: string;
  title: string;
  experienceType: string;
}

/** ExperienceDetailDto: GET /api/v1/experiences/{slug}. */
export interface ExperienceDetail extends ExperienceSummary {
  evidenceLabel: EvidenceLabel;
  description: string | null;
}

/**
 * How the planet stands on the page: as it first appears, turned or moved by the visitor, or so close that it
 * has grown over the words around it.
 */
export type Stance = "home" | "turned" | "near";

/** What the launcher passes to the lazily loaded scene. Type-only, so it adds nothing to the main bundle. */
export interface ExperienceSceneProps {
  /** The page's own picture of the planet. The scene stands its planet exactly where this one is. */
  poster: HTMLElement;
  /** The area around the planet that takes drags, the wheel, touches and keys. */
  surface: HTMLElement;
  /** The place in the page's bottom bar for Pause motion and Reset view. */
  controlsSlot: HTMLElement | null;
  /** Called once the planet is drawn and can take over from the poster. */
  onReady: () => void;
  /** Called when the visitor's view of the planet changes from one of these to another. */
  onStance: (stance: Stance) => void;
  /** Called when the browser takes the scene's WebGL context away. */
  onContextLost: () => void;
}
