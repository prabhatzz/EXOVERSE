import { Link } from "react-router";
import { RESEARCH_STATUS_TEXT } from "../../../lib/scientificLabels";
import type { TopicSearchItem } from "../../search/types";
import { EvidenceBadge } from "../../../components/science/EvidenceBadge";

/** The evidence label and the research status are separate facts from the API and are shown separately. */
export function TopicCard({ topic }: { topic: TopicSearchItem }) {
  return <li className="rounded border border-dim/40 bg-surface p-5">
    <p className="font-mono text-sm uppercase tracking-widest text-ice">{topic.category.name}</p>
    <h2 className="text-lg font-normal">
      <Link to={`/topic/${encodeURIComponent(topic.slug)}`} className="inline-flex min-h-11 items-center text-starlight underline">
        {topic.name}
      </Link>
    </h2>
    {topic.hook && <p className="text-mist">{topic.hook}</p>}
    <p className="mt-3 flex flex-wrap gap-2 text-sm">
      <span className="rounded border border-dim/50 px-2 py-0.5"><span className="sr-only">Evidence: </span><EvidenceBadge evidence={topic.evidenceLabel} /></span>
      {topic.researchStatus === "UNDER_INVESTIGATION" &&
        <span className="rounded bg-surface-raised px-2 py-0.5 text-mist">{RESEARCH_STATUS_TEXT.UNDER_INVESTIGATION}</span>}
    </p>
  </li>;
}
