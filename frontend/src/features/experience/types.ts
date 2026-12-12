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

/** What the launcher passes to the lazily loaded scene. Type-only, so it adds nothing to the main bundle. */
export interface ExperienceSceneProps {
  experience: ExperienceDetail;
  /** The row the launcher reserves below the frame; the scene renders its view controls into it. */
  controlsSlot: HTMLElement | null;
  /** Called when the browser takes the scene's WebGL context away. */
  onContextLost: () => void;
}
