import { useState } from "react";
import { formatMeasurement, label } from "../format";
import type { KeyProperty } from "../types";
import { EvidenceBadge } from "../../../components/science/EvidenceBadge";
import { SourceLink } from "./SourceLink";

function KeyPropertyItem({ property: p, expanded }: { property: KeyProperty; expanded: boolean }) {
  return <li className="space-y-2 rounded border border-dim/40 bg-surface p-5">
    <h3 className="text-lg font-medium">{p.label}</h3>
    <p className="font-mono text-xl tabular-nums">{formatMeasurement(p)}</p>
    <dl className="grid grid-cols-[auto_1fr] items-baseline gap-x-4 gap-y-1 text-sm">
      <dt>Value kind</dt><dd>{label(p.valueKind)}</dd>
      <dt>Evidence</dt><dd><EvidenceBadge evidence={p.evidenceLabel} /></dd>
      <dt>Reference</dt><dd><SourceLink source={p.reference} interactive={expanded} />
        {p.reference.publishedOn && <> · <time dateTime={p.reference.publishedOn}>{p.reference.publishedOn}</time></>}
      </dd>
    </dl>
    <p className="text-sm text-mist">{p.measurementCount} {p.measurementCount === 1 ? "measurement" : "measurements"}</p>
  </li>;
}

export function ExploreTheScience({ properties }: { properties: KeyProperty[] }) {
  const [expanded, setExpanded] = useState(false);
  if (!properties.length) return null;
  return <section aria-labelledby="science-title">
    <h2 id="science-title">
      <button type="button" className="flex min-h-11 w-full flex-wrap items-center gap-x-3 border-y border-dim/40 py-3 text-left"
        aria-expanded={expanded} aria-controls="science-panel" onClick={() => setExpanded(!expanded)}>
        Explore the Science <span className="font-mono text-sm text-mist">· {properties.length} {properties.length === 1 ? "property" : "properties"}</span>
        <span aria-hidden="true" className="ml-auto text-ice">{expanded ? "−" : "+"}</span>
      </button>
    </h2>
    <div id="science-panel" className="science-panel" data-open={expanded} inert={!expanded} aria-hidden={!expanded}>
      <div className="overflow-hidden"><ul className="grid gap-3 pt-4 md:grid-cols-2">
        {properties.map(p => <KeyPropertyItem key={p.key} property={p} expanded={expanded} />)}
      </ul></div>
    </div>
  </section>;
}
