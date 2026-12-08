import { apiGet } from "../../../lib/apiClient";
import type { TopicSearchPage } from "../types";

/** Backend bounds for `q`, measured after trimming (SearchQueryNormalizer). */
export const MIN_QUERY_LENGTH = 2;
export const MAX_QUERY_LENGTH = 80;
/** Suggestions requested per search; the dropdown shows the first page only. */
export const SUGGESTION_COUNT = 8;

/** Same normalisation as the backend: String.trim() strips whitespace and no-break spaces. */
export function normalizeQuery(raw: string): string {
  return raw.trim();
}

export function isSearchableQuery(normalized: string): boolean {
  return normalized.length >= MIN_QUERY_LENGTH && normalized.length <= MAX_QUERY_LENGTH;
}

export function searchTopics(normalizedQuery: string, signal?: AbortSignal): Promise<TopicSearchPage> {
  return apiGet<TopicSearchPage>("/topics/search", { q: normalizedQuery, page: 0, size: SUGGESTION_COUNT }, signal);
}
