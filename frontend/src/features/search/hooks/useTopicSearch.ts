import { useQuery } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { isSearchableQuery, MAX_QUERY_LENGTH, normalizeQuery, searchTopics } from "../api/searchTopics";
import type { TopicSearchItem } from "../types";

export const SEARCH_DEBOUNCE_MS = 250;

export type TopicSearchState =
  | { kind: "idle" }
  | { kind: "tooLong" }
  | { kind: "loading" }
  | { kind: "error" }
  | { kind: "empty" }
  | { kind: "results"; items: TopicSearchItem[]; totalItems: number };

function useDebouncedValue<T>(value: T, delayMs: number): T {
  const [debounced, setDebounced] = useState(value);
  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delayMs);
    return () => clearTimeout(timer);
  }, [value, delayMs]);
  return debounced;
}

/**
 * Debounced topic search. Stale results can never be shown: they are only read when the debounced
 * query equals what the user has typed now, and each query key owns its own cache entry. Changing
 * the key cancels the in-flight request through the AbortSignal passed to the query function.
 */
export function useTopicSearch(rawText: string): { state: TopicSearchState; retry: () => void } {
  const normalized = normalizeQuery(rawText);
  const debounced = useDebouncedValue(normalized, SEARCH_DEBOUNCE_MS);
  const searchable = isSearchableQuery(normalized);
  const settled = debounced === normalized;

  const query = useQuery({
    queryKey: ["topic-search", debounced],
    queryFn: ({ signal }) => searchTopics(debounced, signal),
    enabled: settled && searchable,
    staleTime: 60_000,
  });

  const retry = () => void query.refetch();

  if (normalized.length > MAX_QUERY_LENGTH) return { state: { kind: "tooLong" }, retry };
  if (!searchable) return { state: { kind: "idle" }, retry };
  if (!settled) return { state: { kind: "loading" }, retry };
  if (query.isError) return { state: { kind: "error" }, retry };
  if (!query.data) return { state: { kind: "loading" }, retry };
  if (query.data.items.length === 0) return { state: { kind: "empty" }, retry };
  return { state: { kind: "results", items: query.data.items, totalItems: query.data.totalItems }, retry };
}
