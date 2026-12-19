import { EVIDENCE_LABEL_TEXT, type EvidenceLabel } from "../../lib/scientificLabels";
import { isValidSlug } from "../topic/api";

/**
 * The Explore page's state, kept in the URL (`/explore?category=<slug>&evidence=<LABEL>&page=<n>`).
 * `page` counts from 1.
 */
export interface ExploreParams {
  category: string | null;
  evidence: EvidenceLabel | null;
  page: number;
}

export type ReadExploreParams = ExploreParams & { invalid: null | "category" | "evidence" | "page" };

const PAGE_PATTERN = /^[1-9]\d{0,5}$/;

/** The five evidence labels, strongest first, exactly as the API spells them. */
export const EVIDENCE_LABELS = Object.keys(EVIDENCE_LABEL_TEXT) as EvidenceLabel[];

function isEvidenceLabel(value: string): value is EvidenceLabel {
  return (EVIDENCE_LABELS as string[]).includes(value);
}

/** Reads the URL. A malformed value is reported rather than guessed at, so no request is made for it. */
export function readExploreParams(search: URLSearchParams): ReadExploreParams {
  const category = search.get("category");
  const rawEvidence = search.get("evidence");
  const rawPage = search.get("page");
  if (category !== null && !isValidSlug(category)) return { category: null, evidence: null, page: 1, invalid: "category" };
  if (rawEvidence !== null && !isEvidenceLabel(rawEvidence)) return { category, evidence: null, page: 1, invalid: "evidence" };
  const evidence = rawEvidence;
  if (rawPage !== null && !PAGE_PATTERN.test(rawPage)) return { category, evidence, page: 1, invalid: "page" };
  return { category, evidence, page: rawPage === null ? 1 : Number(rawPage), invalid: null };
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
