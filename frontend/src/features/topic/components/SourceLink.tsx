import { citationUrl } from "../format";
import type { Citation } from "../types";

export function SourceLink({ source, interactive = true }: { source: Citation; interactive?: boolean }) {
  const href = interactive && citationUrl(source);
  return href ? <a className="text-ice underline underline-offset-4" href={href} target="_blank" rel="noopener noreferrer">
    {source.referenceLabel}
  </a> : <span>{source.referenceLabel}</span>;
}
