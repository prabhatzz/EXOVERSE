import { label } from "../format";
import type { DiscoveryEvent } from "../types";
import { SourceLink } from "./SourceLink";

export function DiscoveryTimeline({ events }: { events: DiscoveryEvent[] }) {
  if (!events.length) return null;
  return <section aria-labelledby="timeline-title">
    <h2 id="timeline-title">Discovery timeline</h2>
    <ol className="mt-4 space-y-4 border-l border-dim/50 pl-5">
      {events.map((event, index) => <li key={index}>
        <p className="font-mono text-sm text-mist"><time dateTime={event.date ?? String(event.year)}>{event.date ?? event.year}</time> · {label(event.type)}</p>
        <p className="max-w-prose">{event.description}</p>
        {event.source && <SourceLink source={event.source} />}
      </li>)}
    </ol>
  </section>;
}
