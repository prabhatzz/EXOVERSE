import { useQuery } from "@tanstack/react-query";
import { ApiError } from "../../lib/apiClient";
import { getRelatedTopics, getTopic, isValidSlug } from "./api";

export function useTopic(slug: string) {
  const valid = isValidSlug(slug);
  const query = useQuery({
    queryKey: ["topic", slug],
    queryFn: ({ signal }) => getTopic(slug, signal),
    enabled: valid,
    staleTime: 60_000,
  });
  const notFound = !valid || (query.error instanceof ApiError && query.error.status === 404 &&
    query.error.problem?.type === "urn:exoverse:error:topic-not-found");
  return { query, notFound };
}

// Mounted only in the successfully loaded topic; a related failure stays local.
export function useRelatedTopics(slug: string) {
  return useQuery({
    queryKey: ["topic-related", slug],
    queryFn: ({ signal }) => getRelatedTopics(slug, signal),
    staleTime: 60_000,
  });
}
