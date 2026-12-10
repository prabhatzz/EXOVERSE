import { label } from "../format";
import type { Source } from "../types";
import { SourceLink } from "./SourceLink";

export function TopicSources({ sources }: { sources: Source[] }) {
  if (!sources.length) return null;
  return <section aria-labelledby="sources-title">
    <h2 id="sources-title">Scientific sources</h2>
    <ul className="mt-4 divide-y divide-dim/40">
      {sources.map((s, index) => <li key={index} className="space-y-1 py-4">
        <h3 className="font-medium">{s.title}</h3>
        <SourceLink source={s} />
        <p className="text-sm text-mist">{label(s.sourceType)}{s.publisher && ` · ${s.publisher}`}</p>
        {s.publishedOn && <p>Published: <time dateTime={s.publishedOn}>{s.publishedOn}</time></p>}
        {s.retrievedOn && <p>Retrieved: <time dateTime={s.retrievedOn}>{s.retrievedOn}</time></p>}
        {s.doi && <p>DOI: {s.doi}</p>}
        {s.arxivId && <p>arXiv: {s.arxivId}</p>}
        <p>Verification: {label(s.verificationStatus)}</p>
      </li>)}
    </ul>
  </section>;
}
