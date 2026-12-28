import { EVIDENCE_LABEL_TEXT, type EvidenceLabel } from "../../lib/scientificLabels";

const shapes = {
  OBSERVED: <rect x="2" y="2" width="8" height="8" fill="currentColor" />,
  ESTABLISHED: <path d="M6 1 11 6 6 11 1 6Z" fill="currentColor" />,
  THEORETICAL: <path d="M6 1 11 6 6 11 1 6Z" />,
  HYPOTHESIS: <path d="m6 1 5 9H1Z" />,
  SPECULATIVE: <circle cx="6" cy="6" r="4.5" strokeDasharray="2 1.5" />,
};

// Monochrome by decision: evidence is conveyed by text and shape only (Visual Guide §14.1).
export function EvidenceBadge({ evidence }: { evidence: EvidenceLabel }) {
  return <span className="inline-flex items-center gap-2">
    <svg aria-hidden="true" width="12" height="12" viewBox="0 0 12 12" fill="none" stroke="currentColor">{shapes[evidence]}</svg>
    {EVIDENCE_LABEL_TEXT[evidence]}
  </span>;
}
