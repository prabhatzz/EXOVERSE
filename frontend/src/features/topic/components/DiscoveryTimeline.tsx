import { label } from "../format";
import type { DiscoveryEvent } from "../types";
import { SourceLink } from "./SourceLink";

export function DiscoveryTimeline({ events }: { events: DiscoveryEvent[] }) {
  if (!events.length) return null;
  return <section aria-labelledby="timeline-title" className="page-section unfolds">
    <h2 id="timeline-title" className="eyebrow">Discovery timeline</h2>
    <ol className="unfolds mt-5 border-t border-line">
      {events.map((event, index) => <li key={index} className="grid gap-x-8 gap-y-1 border-b border-line py-5 plate:grid-cols-[14rem_1fr_16rem]">
        <p className="caption text-mist"><time dateTime={event.date ?? String(event.year)} className="text-ice">{event.date ?? event.year}</time> · {label(event.type)}</p>
        <p className="max-w-prose leading-relaxed">{event.description}</p>
        {event.source && <p className="text-sm text-mist"><SourceLink source={event.source} /></p>}
      </li>)}
    </ol>
  </section>;
}
