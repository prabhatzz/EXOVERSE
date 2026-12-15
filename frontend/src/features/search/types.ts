/**
 * Mirrors the Spring DTOs for GET /api/v1/topics/search and GET /api/v1/topics (TopicSearchPageDto,
 * TopicSearchItemDto, CategoryDto, EvidenceLabel, ResearchStatus). No other fields exist on the wire.
 */
import type { EvidenceLabel, ResearchStatus } from "../../lib/scientificLabels";
export type { EvidenceLabel, ResearchStatus } from "../../lib/scientificLabels";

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
