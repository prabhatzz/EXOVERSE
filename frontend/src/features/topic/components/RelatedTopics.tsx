import { Link } from "react-router";
import { useRelatedTopics } from "../hooks";
import { SourceLink } from "./SourceLink";

export function RelatedTopics({ slug }: { slug: string }) {
  const query = useRelatedTopics(slug);
  if (query.isSuccess && !query.data.items.length) return null;
  return <section aria-labelledby="related-title">
    <h2 id="related-title">Related topics</h2>
    {query.isPending ? <p role="status">Loading related topics…</p> :
      query.isError ? <div role="alert">
        <p>Related topics couldn’t be loaded.</p>
        <button className="min-h-11 text-ice underline" onClick={() => void query.refetch()}>Try again</button>
      </div> :
      <ul className="mt-4 grid gap-3 md:grid-cols-2">{query.data.items.map((item, index) =>
        <li key={`${item.slug}-${index}`} className="rounded border border-dim/40 bg-surface p-4">
          <p className="font-mono text-sm text-mist">{item.relationshipLabel}</p>
          <Link className="inline-flex min-h-11 items-center text-lg text-ice underline" to={`/topic/${encodeURIComponent(item.slug)}`}>{item.name}</Link>
          <p>{item.explanation}</p>
          <p className="mt-2 text-sm text-mist">Source: <SourceLink source={item.source} /> · {item.source.title}</p>
        </li>)}</ul>}
  </section>;
}
