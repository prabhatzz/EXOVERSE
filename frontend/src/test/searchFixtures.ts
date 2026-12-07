import { delay, http, HttpResponse } from "msw";
import type { TopicSearchItem, TopicSearchPage } from "../features/search/types";

export const SEARCH_URL = "*/api/v1/topics/search";

/** Clearly synthetic test data; none of it is scientific content or application seed data. */
export function makeItem(overrides: Partial<TopicSearchItem> = {}): TopicSearchItem {
  return {
    slug: "synthetic-world",
    name: "Synthetic World",
    category: { slug: "synthetic-category", name: "Synthetic Category" },
    hook: "A synthetic one-line hook for tests.",
    evidenceLabel: "ESTABLISHED",
    researchStatus: "NONE",
    ...overrides,
  };
}

export function makePage(items: TopicSearchItem[]): TopicSearchPage {
  return { items, page: 0, size: 8, totalItems: items.length, totalPages: items.length === 0 ? 0 : 1 };
}

/** A handler that records each request's URL and replies with the given page. */
export function searchHandler(items: TopicSearchItem[], seen: URL[] = [], delayMs = 0) {
  return http.get(SEARCH_URL, async ({ request }) => {
    seen.push(new URL(request.url));
    if (delayMs > 0) await delay(delayMs);
    return HttpResponse.json(makePage(items));
  });
}

export function problemResponse(status: number, type: string, title: string) {
  return HttpResponse.json({ type, title, status }, { status, headers: { "Content-Type": "application/problem+json" } });
}
