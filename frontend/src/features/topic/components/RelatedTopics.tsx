import { useId, useState } from "react";
import { Link } from "react-router";
import { useRelatedTopics } from "../hooks";
import type { RelatedTopicsDto } from "../types";
import { SourceLink } from "./SourceLink";

type RelatedItem = RelatedTopicsDto["items"][number];

/** One relationship as the API states it: label, linked topic, explanation and its source. */
function RelationshipDetails({ item }: { item: RelatedItem }) {
  return <>
    <p className="font-mono text-sm text-mist">{item.relationshipLabel}</p>
    <Link className="inline-flex min-h-11 items-center text-lg text-ice underline" to={`/topic/${encodeURIComponent(item.slug)}`}>{item.name}</Link>
    <p>{item.explanation}</p>
    <p className="mt-2 text-sm text-mist">Source: <SourceLink source={item.source} /> · {item.source.title}</p>
  </>;
}

/**
 * A related topic's own connections, one level only (FR-06; Blueprint v0.3 section 3: "expand one level").
 * Fetched only when opened, through the same related-topics query a visit to that topic's page uses, so
 * nothing is requested twice. The topic being viewed is left out. The connections have no expand action of
 * their own: going further means opening that topic's page.
 */
function MoreConnections({ item, currentSlug }: { item: RelatedItem; currentSlug: string }) {
  const [expanded, setExpanded] = useState(false);
  const panelId = useId();
  const query = useRelatedTopics(item.slug, expanded);
  const connections = query.data?.items.filter(connection => connection.slug !== currentSlug) ?? [];

  return <div className="mt-3">
    <button type="button" className="inline-flex min-h-11 items-center gap-2 text-ice underline"
      aria-label={`Explore more connections of ${item.name}`}
      aria-expanded={expanded} aria-controls={expanded ? panelId : undefined} onClick={() => setExpanded(!expanded)}>
      Explore more connections<span aria-hidden="true">{expanded ? "−" : "+"}</span>
    </button>
    {expanded && <div id={panelId} role="region" aria-label={`Connections of ${item.name}`} className="mt-2 border-l border-dim/40 pl-4">
      {query.isPending ? <p role="status">Loading connections…</p> :
        query.isError ? <div role="alert">
          <p>Connections of {item.name} couldn’t be loaded.</p>
          <button type="button" className="min-h-11 text-ice underline" onClick={() => void query.refetch()}>Try again</button>
        </div> :
        connections.length === 0 ? <p className="text-mist">No further connections from {item.name}.</p> :
        <ul className="grid gap-3">{connections.map((connection, index) =>
          <li key={`${connection.slug}-${index}`}><RelationshipDetails item={connection} /></li>)}</ul>}
    </div>}
  </div>;
}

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
          <RelationshipDetails item={item} />
          <MoreConnections item={item} currentSlug={slug} />
        </li>)}</ul>}
  </section>;
}
