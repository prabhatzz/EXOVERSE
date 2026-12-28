import { label } from "../format";
import type { Source } from "../types";
import { SourceLink } from "./SourceLink";

export function TopicSources({ sources }: { sources: Source[] }) {
  if (!sources.length) return null;
  return <section aria-labelledby="sources-title" className="page-section unfolds">
    <h2 id="sources-title" className="eyebrow">Scientific sources</h2>
    <ol className="unfolds mt-5 border-t border-line">
      {sources.map((s, index) => <li key={index} className="grid gap-x-6 gap-y-1 border-b border-line py-5 text-mist sm:grid-cols-[2rem_1fr]">
        <span aria-hidden="true" className="caption pt-0.5">{String(index + 1).padStart(2, "0")}</span>
        <div className="min-w-0">
          <h3 className="text-base text-starlight">{s.title}</h3>
          <p className="mt-1 text-sm"><SourceLink source={s} /> · {label(s.sourceType)}{s.publisher && ` · ${s.publisher}`}</p>
          <ul className="caption mt-2 flex flex-wrap gap-x-5">
            {s.publishedOn && <li>Published: <time dateTime={s.publishedOn}>{s.publishedOn}</time></li>}
            {s.retrievedOn && <li>Retrieved: <time dateTime={s.retrievedOn}>{s.retrievedOn}</time></li>}
            {/* Identifiers keep their own letter case. */}
            {s.doi && <li>DOI: <span className="normal-case">{s.doi}</span></li>}
            {s.arxivId && <li>arXiv: <span className="normal-case">{s.arxivId}</span></li>}
            <li>Verification: {label(s.verificationStatus)}</li>
          </ul>
        </div>
      </li>)}
    </ol>
  </section>;
}
