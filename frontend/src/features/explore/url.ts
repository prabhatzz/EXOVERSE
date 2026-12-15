import { isValidSlug } from "../topic/api";

/** The Explore page's state, kept in the URL (`/explore?category=<slug>&page=<n>`). `page` counts from 1. */
export interface ExploreParams {
  category: string | null;
  page: number;
}

export type ReadExploreParams = ExploreParams & { invalid: null | "category" | "page" };

const PAGE_PATTERN = /^[1-9]\d{0,5}$/;

/** Reads the URL. A malformed value is reported rather than guessed at, so no request is made for it. */
export function readExploreParams(search: URLSearchParams): ReadExploreParams {
  const category = search.get("category");
  const rawPage = search.get("page");
  if (category !== null && !isValidSlug(category)) return { category: null, page: 1, invalid: "category" };
  if (rawPage !== null && !PAGE_PATTERN.test(rawPage)) return { category, page: 1, invalid: "page" };
  return { category, page: rawPage === null ? 1 : Number(rawPage), invalid: null };
}

/** The canonical URL: no `category` for all topics and no `page` for the first page. */
export function exploreHref({ category, page }: ExploreParams): string {
  const search = new URLSearchParams();
  if (category !== null) search.set("category", category);
  if (page > 1) search.set("page", String(page));
  const query = search.toString();
  return query ? `/explore?${query}` : "/explore";
}
