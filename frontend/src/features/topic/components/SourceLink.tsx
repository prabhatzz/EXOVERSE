import { citationUrl } from "../format";
import type { Citation } from "../types";

export function SourceLink({ source }: { source: Citation }) {
  const href = citationUrl(source);
  return href ? <a className="underline underline-offset-4 hover:text-ice" href={href} target="_blank" rel="noopener noreferrer">
    {source.referenceLabel}
  </a> : <span>{source.referenceLabel}</span>;
}
