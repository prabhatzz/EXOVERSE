import { EVIDENCE_LABEL_TEXT, type EvidenceLabel } from "../../lib/scientificLabels";
import { isSearchableQuery, normalizeQuery } from "../search/api/searchTopics";
import { isValidSlug } from "../topic/api";

/**
 * The Explore page's state, kept in the URL: `/explore?category=<slug>&evidence=<LABEL>&page=<n>` to browse,
 * or `/explore?q=<search terms>&page=<n>` to search. `page` counts from 1.
 */
export interface ExploreParams {
  category: string | null;
  evidence: EvidenceLabel | null;
  page: number;
}

export type ReadExploreParams = ExploreParams & {
  /** The search terms, trimmed as the API trims them; null when not searching. */
  q: string | null;
  invalid: null | "category" | "evidence" | "page" | "q";
};

const PAGE_PATTERN = /^[1-9]\d{0,5}$/;

/** The five evidence labels, strongest first, exactly as the API spells them. */
export const EVIDENCE_LABELS = Object.keys(EVIDENCE_LABEL_TEXT) as EvidenceLabel[];

function isEvidenceLabel(value: string): value is EvidenceLabel {
  return (EVIDENCE_LABELS as string[]).includes(value);
}

/**
 * Reads the URL. A malformed value is reported rather than guessed at, so no request is made for it.
 * Search terms (`q`, unless blank) switch the filters off: a collection or label beside them is ignored,
 * as the page ignores them while it searches.
 */
export function readExploreParams(search: URLSearchParams): ReadExploreParams {
  const rawPage = search.get("page");
  const pageValid = rawPage === null || PAGE_PATTERN.test(rawPage);
  const page = pageValid && rawPage !== null ? Number(rawPage) : 1;
  const q = normalizeQuery(search.get("q") ?? "");
  if (q !== "") {
    if (!isSearchableQuery(q)) return { category: null, evidence: null, q, page: 1, invalid: "q" };
    return { category: null, evidence: null, q, page, invalid: pageValid ? null : "page" };
  }
  const category = search.get("category");
  const rawEvidence = search.get("evidence");
  if (category !== null && !isValidSlug(category)) return { category: null, evidence: null, q: null, page: 1, invalid: "category" };
  if (rawEvidence !== null && !isEvidenceLabel(rawEvidence)) return { category, evidence: null, q: null, page: 1, invalid: "evidence" };
  const evidence = rawEvidence;
  if (!pageValid) return { category, evidence, q: null, page: 1, invalid: "page" };
  return { category, evidence, q: null, page, invalid: null };
}

/**
 * The canonical URL: no `category` for all collections, no `evidence` for every label and no `page` for
 * the first page. Links that change a filter pass page 1, so a new filter always starts at the beginning.
 */
export function exploreHref({ category, evidence = null, page }: Omit<ExploreParams, "evidence"> & { evidence?: EvidenceLabel | null }): string {
  const search = new URLSearchParams();
  if (category !== null) search.set("category", category);
  if (evidence !== null) search.set("evidence", evidence);
  if (page > 1) search.set("page", String(page));
  const query = search.toString();
  return query ? `/explore?${query}` : "/explore";
}

/** The canonical search URL: the trimmed terms and, after the first page, the page. Never a filter. */
export function searchHref(q: string, page: number): string {
  const search = new URLSearchParams({ q });
  if (page > 1) search.set("page", String(page));
  return `/explore?${search.toString()}`;
}
