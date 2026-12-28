import { QueryClient } from "@tanstack/react-query";
import { ApiError } from "./apiClient";

const MAX_RETRIES = 2;

/** Blueprint section 8: retry network and 5xx failures twice with backoff; never retry a 4xx. */
export function shouldRetry(failureCount: number, error: unknown): boolean {
  if (failureCount >= MAX_RETRIES) return false;
  return error instanceof ApiError && (error.status === null || error.status >= 500);
}

export function makeQueryClient(): QueryClient {
  return new QueryClient({
    defaultOptions: {
      queries: {
        // The API is served from this site's own origin, on the same machine in a local run, so the browser's
        // "offline" event says nothing about it. Without this, queries pause silently until it reports online.
        networkMode: "always",
        refetchOnReconnect: true, // "always" would turn this off
        retry: shouldRetry,
        retryDelay: (attempt) => Math.min(500 * 2 ** attempt, 4000),
        refetchOnWindowFocus: false,
      },
    },
  });
}
