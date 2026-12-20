import { apiGet } from "../../lib/apiClient";
import type { EvidenceLabel } from "../../lib/scientificLabels";
import type { TopicSearchPage } from "../search/types";

/** Topics per Explore page. The API allows 1 to 50. */
export const EXPLORE_PAGE_SIZE = 20;

/**
 * GET /api/v1/topics: published topics in name order, optionally in one collection and with one evidence
 * label. `page` is 0-based, as in the API.
 */
export function listTopics(category: string | null, evidence: EvidenceLabel | null, page: number,
  signal?: AbortSignal): Promise<TopicSearchPage> {
  const params: Record<string, string | number> = { page, size: EXPLORE_PAGE_SIZE };
  if (category !== null) params.category = category;
  if (evidence !== null) params.evidence = evidence;
  return apiGet<TopicSearchPage>("/topics", params, signal);
}

/**
 * GET /api/v1/topics/search: published topics matching `q` (trimmed, 2 to 80 characters), best match first,
 * a page of the same size as the list. `page` is 0-based. The API has no collection or label filter here.
 */
export function searchTopicPage(q: string, page: number, signal?: AbortSignal): Promise<TopicSearchPage> {
  return apiGet<TopicSearchPage>("/topics/search", { q, page, size: EXPLORE_PAGE_SIZE }, signal);
}
