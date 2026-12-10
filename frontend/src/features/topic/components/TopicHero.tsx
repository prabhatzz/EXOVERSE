import { useEffect, useRef } from "react";
import { EVIDENCE_LABEL_TEXT, RESEARCH_STATUS_TEXT, type EvidenceLabel } from "../../../lib/scientificLabels";
import type { TopicDetail } from "../types";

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

export function TopicHero({ topic }: { topic: TopicDetail }) {
  const heading = useRef<HTMLHeadingElement>(null);
  useEffect(() => { heading.current?.focus(); }, [topic.slug]);
  return <header className="space-y-4 border-b border-dim/40 pb-8">
    <p className="font-mono text-sm uppercase tracking-widest text-ice">{topic.category.name}</p>
    <h1 tabIndex={-1} ref={heading} className="text-[clamp(2.25rem,7vw,5.5rem)] leading-tight font-light">{topic.name}</h1>
    <div className="flex flex-wrap items-baseline gap-3 text-sm">
      <span className="rounded border border-dim/50 px-3 py-1"><span className="sr-only">Evidence: </span><EvidenceBadge evidence={topic.evidenceLabel} /></span>
      {topic.researchStatus === "UNDER_INVESTIGATION" && <>
        <span className="inline-flex items-center gap-2 rounded bg-surface-raised px-3 py-1 text-mist">
          <svg width="14" height="14" viewBox="0 0 16 16" aria-hidden="true" fill="none" stroke="currentColor">
            <circle cx="6.5" cy="6.5" r="4.5"/><path d="m10 10 4 4"/>
          </svg>{RESEARCH_STATUS_TEXT.UNDER_INVESTIGATION}
        </span>
        {topic.researchStatusNote && <span className="text-mist">{topic.researchStatusNote}</span>}
      </>}
    </div>
    {topic.hook && <p className="max-w-prose text-xl text-mist">{topic.hook}</p>}
  </header>;
}
