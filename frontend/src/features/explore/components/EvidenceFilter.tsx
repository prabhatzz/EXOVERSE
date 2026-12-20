import { useId } from "react";
import { EVIDENCE_LABEL_TEXT, type EvidenceLabel } from "../../../lib/scientificLabels";
import { EVIDENCE_LABELS, exploreHref } from "../url";
import { FilterLink } from "./CollectionFilter";

/**
 * "Any evidence", then the five evidence labels, strongest first. Each is a link, so the choice lives in
 * the URL. The chosen collection is kept, and the page goes back to the first. `active` is the selected
 * label, null for "Any evidence", or undefined for none (an unknown label in the URL). `disabled` while a
 * search is shown: search has no evidence filter.
 */
export function EvidenceFilter({ category, active, disabled = false }: { category: string | null; active: EvidenceLabel | null | undefined; disabled?: boolean }) {
  const labelId = useId();
  return <nav aria-labelledby={labelId} className="mt-4">
    <p id={labelId} className="font-mono text-sm uppercase tracking-widest text-mist">Evidence</p>
    <ul className="mt-2 flex flex-wrap gap-2">
      <li><FilterLink to={exploreHref({ category, page: 1 })} current={active === null} disabled={disabled}>Any evidence</FilterLink></li>
      {EVIDENCE_LABELS.map(label => <li key={label}>
        <FilterLink to={exploreHref({ category, evidence: label, page: 1 })} current={active === label} disabled={disabled}>
          {EVIDENCE_LABEL_TEXT[label]}
        </FilterLink>
      </li>)}
    </ul>
  </nav>;
}
