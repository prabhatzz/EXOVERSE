/**
 * Mirrors the Spring DTOs for GET /api/v1/topics/search (TopicSearchPageDto, TopicSearchItemDto,
 * CategoryDto, EvidenceLabel, ResearchStatus). No other fields exist on the wire.
 */
export type EvidenceLabel = "OBSERVED" | "ESTABLISHED" | "THEORETICAL" | "HYPOTHESIS" | "SPECULATIVE";
export type ResearchStatus = "NONE" | "UNDER_INVESTIGATION";

export interface TopicSearchItem {
  slug: string;
  name: string;
  category: { slug: string; name: string };
  hook: string | null;
  evidenceLabel: EvidenceLabel;
  researchStatus: ResearchStatus;
}

export interface TopicSearchPage {
  items: TopicSearchItem[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}
