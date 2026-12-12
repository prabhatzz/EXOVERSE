import { Link, useParams } from "react-router";
import { ExperienceLauncher } from "../features/experience/components/ExperienceLauncher";
import { DiscoveryTimeline } from "../features/topic/components/DiscoveryTimeline";
import { ExploreTheScience } from "../features/topic/components/ExploreTheScience";
import { RelatedTopics } from "../features/topic/components/RelatedTopics";
import { TopicHero } from "../features/topic/components/TopicHero";
import { TopicSources } from "../features/topic/components/TopicSources";
import { useTopic } from "../features/topic/hooks";

export function TopicPage() {
  const { slug = "" } = useParams();
  const { query, notFound } = useTopic(slug);
  if (notFound) return <section>
    <title>Topic not found — Exoverse</title>
    <h1 className="text-3xl">Topic not found</h1>
    <p className="my-3 text-mist">There’s no published topic at this address.</p>
    <Link to="/" className="inline-flex min-h-11 items-center text-ice underline">Back to home</Link>
  </section>;
  if (query.isPending) return <div role="status" aria-busy="true">
    <title>Loading topic — Exoverse</title>
    <p className="font-mono text-sm text-mist">Loading topic…</p>
    <div aria-hidden="true" className="mt-5 space-y-5 motion-safe:animate-pulse">
      <div className="h-16 w-2/3 rounded bg-surface-raised" /><div className="h-8 w-40 rounded bg-surface" />
      <div className="h-28 max-w-prose rounded bg-surface" />
    </div>
  </div>;
  // A failed background refetch keeps the cached topic; only show the error when there is nothing to show.
  const topic = query.data;
  if (!topic) return <section role="alert">
    <title>Topic unavailable — Exoverse</title>
    <h1 className="text-3xl">Topic unavailable</h1>
    <p className="my-3 text-mist">We couldn’t load this topic.</p>
    <button className="min-h-11 text-ice underline" onClick={() => void query.refetch()}>Try again</button>
  </section>;
  return <article key={slug} className="topic-page space-y-10 wrap-anywhere">
    <title>{`${topic.name} — Exoverse`}</title>
    <TopicHero topic={topic} />
    {topic.overview?.trim() && <section aria-labelledby="overview-title">
      <h2 id="overview-title">Overview</h2>
      {topic.overview.trim().split(/\r?\n\s*\r?\n/).map((text, i) =>
        <p key={i} className="mt-3 max-w-prose whitespace-pre-line leading-relaxed">{text}</p>)}
    </section>}
    {topic.experience && <ExperienceLauncher experience={topic.experience} />}
    <ExploreTheScience properties={topic.keyProperties} />
    <DiscoveryTimeline events={topic.discoveryTimeline} />
    <RelatedTopics slug={slug} />
    <TopicSources sources={topic.sources} />
  </article>;
}
