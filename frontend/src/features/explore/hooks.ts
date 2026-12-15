import { useQuery } from "@tanstack/react-query";
import { ApiError } from "../../lib/apiClient";
import { listTopics } from "./api";

/** One page of the topic list. `page` counts from 1, as in the URL. */
export function useTopicList(category: string | null, page: number, enabled: boolean) {
  const query = useQuery({
    queryKey: ["topic-list", category, page],
    queryFn: ({ signal }) => listTopics(category, page - 1, signal),
    enabled,
    staleTime: 60_000,
    // While the next page of the same collection loads, keep the current page on screen instead of a
    // spinner. Another collection's topics are never kept, so a filter change never shows the wrong list.
    placeholderData: (previous, previousQuery) => previousQuery?.queryKey[1] === category ? previous : undefined,
  });
  const categoryNotFound = query.error instanceof ApiError && query.error.status === 404 &&
    query.error.problem?.type === "urn:exoverse:error:category-not-found";
  return { query, categoryNotFound };
}
