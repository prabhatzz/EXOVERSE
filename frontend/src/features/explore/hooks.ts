import { useQuery } from "@tanstack/react-query";
import { ApiError } from "../../lib/apiClient";
import type { EvidenceLabel } from "../../lib/scientificLabels";
import { listTopics, searchTopicPage } from "./api";

/** One page of the topic list. `page` counts from 1, as in the URL. */
export function useTopicList(category: string | null, evidence: EvidenceLabel | null, page: number, enabled: boolean) {
  const query = useQuery({
    queryKey: ["topic-list", category, evidence, page],
    queryFn: ({ signal }) => listTopics(category, evidence, page - 1, signal),
    enabled,
    staleTime: 60_000,
    // While the next page of the same filters loads, keep the current page on screen instead of a spinner.
    // Topics from other filters are never kept, so a filter change never shows the wrong list.
    placeholderData: (previous, previousQuery) =>
      previousQuery?.queryKey[1] === category && previousQuery.queryKey[2] === evidence ? previous : undefined,
  });
  // The API answers a collection slug that no collection has with a 400 validation problem on `category`
  // (Blueprint v0.3 section 7). The slug's format is checked before any request, so this means "unknown".
  const categoryNotFound = query.error instanceof ApiError && query.error.status === 400 &&
    query.error.problem?.type === "urn:exoverse:error:validation-failed" &&
    (query.error.problem.errors ?? []).some(error => error.field === "category");
  return { query, categoryNotFound };
}

/** One page of search results for `q`, from the API's search. `page` counts from 1, as in the URL. */
export function useTopicSearchPage(q: string | null, page: number, enabled: boolean) {
  return useQuery({
    queryKey: ["explore-search", q, page],
    queryFn: ({ signal }) => searchTopicPage(q ?? "", page - 1, signal),
    enabled: enabled && q !== null,
    staleTime: 60_000,
    // As for the list: the current page stays while the next page of the same search loads, never another search's.
    placeholderData: (previous, previousQuery) => previousQuery?.queryKey[1] === q ? previous : undefined,
  });
}
