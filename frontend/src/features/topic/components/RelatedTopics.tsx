import { useId, useState } from "react";
import { Link } from "react-router";
import { CompanionTag } from "../../../components/art/Astronaut";
import { Companion } from "../../../components/universe/Companion";
import { useRelatedTopics } from "../hooks";
import type { RelatedTopicsDto } from "../types";
import { SourceLink } from "./SourceLink";

type RelatedItem = RelatedTopicsDto["items"][number];

/** One relationship as the API states it: label, linked topic, explanation and its source. */
function RelationshipDetails({ item }: { item: RelatedItem }) {
  return <>
    <p className="caption text-mist">{item.relationshipLabel}</p>
    <Link className="mt-1 inline-flex min-h-11 items-center text-xl font-light hover:text-ice" to={`/topic/${encodeURIComponent(item.slug)}`}>{item.name}</Link>
    <p className="text-[15px] leading-relaxed text-mist">{item.explanation}</p>
    <p className="mt-3 text-sm text-dim">Source: <SourceLink source={item.source} /> · {item.source.title}</p>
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
    <button type="button" className="caption inline-flex min-h-11 cursor-pointer items-center gap-2 text-mist underline underline-offset-4 hover:text-ice"
      aria-label={`Explore more connections of ${item.name}`}
      aria-expanded={expanded} aria-controls={expanded ? panelId : undefined} onClick={() => setExpanded(!expanded)}>
      Explore more connections<span aria-hidden="true">{expanded ? "−" : "+"}</span>
    </button>
    {expanded && <div id={panelId} role="region" aria-label={`Connections of ${item.name}`} className="mt-2 border-l border-line-strong pl-4">
      {query.isPending ? <p role="status">Loading connections…</p> :
        query.isError ? <div role="alert">
          <p>Connections of {item.name} couldn’t be loaded.</p>
          <button type="button" className="text-action" onClick={() => void query.refetch()}>Try again</button>
        </div> :
        connections.length === 0 ? <p className="text-mist">No further connections from {item.name}.</p> :
        <ul className="grid gap-6">{connections.map((connection, index) =>
          <li key={`${connection.slug}-${index}`}><RelationshipDetails item={connection} /></li>)}</ul>}
    </div>}
  </div>;
}

export function RelatedTopics({ slug }: { slug: string }) {
  const query = useRelatedTopics(slug);
  if (query.isSuccess && !query.data.items.length) return null;
  return <section aria-labelledby="related-title" className="page-section unfolds">
    <h2 id="related-title" className="eyebrow">Related topics</h2>
    {query.isPending ? <p role="status" className="mt-5 text-mist">Loading related topics…</p> :
      query.isError ? <div role="alert" className="mt-5">
        <p>Related topics couldn’t be loaded.</p>
        <button type="button" className="text-action" onClick={() => void query.refetch()}>Try again</button>
      </div> :
      <div className="unfolds relative mt-5">
        <CompanionTag className="absolute right-[calc(6%+7rem)] bottom-[calc(100%+0.75rem)]" />
        <Companion place="onward" pose="leading" />
        <ul className="unfolds grid items-start gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">{query.data.items.map((item, index) =>
        <li key={`${item.slug}-${index}`} data-lean className="glass min-w-0 p-5">
          <RelationshipDetails item={item} />
          <MoreConnections item={item} currentSlug={slug} />
        </li>)}</ul>
      </div>}
  </section>;
}
