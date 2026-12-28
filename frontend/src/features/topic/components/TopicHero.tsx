import { EvidenceBadge } from "../../../components/science/EvidenceBadge";
import { useFocusedHeading } from "../../../components/ui/useFocusedHeading";
import { RESEARCH_STATUS_TEXT } from "../../../lib/scientificLabels";
import type { TopicDetail } from "../types";

export function TopicHero({ topic }: { topic: TopicDetail }) {
  const heading = useFocusedHeading(topic.slug);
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
