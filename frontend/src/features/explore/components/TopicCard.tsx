import { Link } from "react-router";
import { RESEARCH_STATUS_TEXT } from "../../../lib/scientificLabels";
import type { TopicSearchItem } from "../../search/types";
import { EvidenceBadge } from "../../../components/science/EvidenceBadge";

/** The evidence label and the research status are separate facts from the API and are shown separately. */
export function TopicCard({ topic }: { topic: TopicSearchItem }) {
  // The link's own box covers the card, so the whole card is the target while its name stays the topic's.
  return <li className="group relative min-w-0 border border-line p-6 hover:border-ice/60">
    <p className="flex flex-wrap gap-2 text-mist">
      <span className="chip"><span className="sr-only">Evidence: </span><EvidenceBadge evidence={topic.evidenceLabel} /></span>
      {topic.researchStatus === "UNDER_INVESTIGATION" && <span className="chip">{RESEARCH_STATUS_TEXT.UNDER_INVESTIGATION}</span>}
    </p>
    <h2 className="mt-4 text-[1.375rem] leading-snug font-light wrap-anywhere">
      <Link to={`/topic/${encodeURIComponent(topic.slug)}`} className="group-hover:text-ice after:absolute after:inset-0">{topic.name}</Link>
    </h2>
    {topic.hook && <p className="mt-2 text-[15px] leading-relaxed text-mist">{topic.hook}</p>}
    <p className="caption mt-4 text-dim">{topic.category.name}</p>
  </li>;
}
