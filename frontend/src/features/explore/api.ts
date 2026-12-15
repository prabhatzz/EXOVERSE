import { apiGet } from "../../lib/apiClient";
import type { TopicSearchPage } from "../search/types";

/** Topics per Explore page. The API allows 1 to 50. */
export const EXPLORE_PAGE_SIZE = 20;

/** GET /api/v1/topics: published topics in name order, optionally in one collection. `page` is 0-based, as in the API. */
export function listTopics(category: string | null, page: number, signal?: AbortSignal): Promise<TopicSearchPage> {
  const params: Record<string, string | number> = { page, size: EXPLORE_PAGE_SIZE };
  if (category !== null) params.category = category;
  return apiGet<TopicSearchPage>("/topics", params, signal);
}
