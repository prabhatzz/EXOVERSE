import { useQuery } from "@tanstack/react-query";
import { ApiError } from "../../lib/apiClient";
import { EXPERIENCE_NOT_FOUND, getExperience } from "./api";

// Enabled only after the visitor launches the experience; retries follow the app-wide shouldRetry.
export function useExperience(slug: string, enabled: boolean) {
  const query = useQuery({
    queryKey: ["experience", slug],
    queryFn: ({ signal }) => getExperience(slug, signal),
    enabled,
    staleTime: 60_000,
  });
  const notFound = query.error instanceof ApiError && query.error.status === 404 &&
    query.error.problem?.type === EXPERIENCE_NOT_FOUND;
  return { query, notFound };
}
