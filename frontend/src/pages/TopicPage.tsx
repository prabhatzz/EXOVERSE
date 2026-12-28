import { useParams } from "react-router";
import { MessageLink, MessagePage } from "../components/ui/MessagePage";
import { DiscoveryTimeline } from "../features/topic/components/DiscoveryTimeline";
import { Measurements } from "../features/topic/components/Measurements";
import { RelatedTopics } from "../features/topic/components/RelatedTopics";
import { TopicHero } from "../features/topic/components/TopicHero";
import { TopicSources } from "../features/topic/components/TopicSources";
import { useTopic } from "../features/topic/hooks";

export function TopicPage() {
  const { slug = "" } = useParams();
  const { query, notFound } = useTopic(slug);
  if (notFound) return <MessagePage heading="Topic not found" text="There’s no published topic at this address.">
    <MessageLink to="/explore">Explore all topics</MessageLink>
    <MessageLink to="/">Back to home</MessageLink>
  </MessagePage>;
  if (query.isPending) return <div role="status" aria-busy="true" className="page-gutter min-h-svh py-12">
    <title>Loading topic — Exoverse</title>
    <p className="caption text-mist">Loading topic…</p>
    <div aria-hidden="true" className="mt-10 max-w-[35rem] space-y-6 motion-safe:animate-pulse">
      <div className="h-20 w-full bg-surface-raised" /><div className="h-8 w-40 max-w-full bg-surface" />
      <div className="h-28 bg-surface" />
    </div>
  </div>;
  // A failed background refetch keeps the cached topic; only show the error when there is nothing to show.
  const topic = query.data;
  if (!topic) return <div role="alert">
    <MessagePage heading="Topic unavailable" text="We couldn’t load this topic.">
      <button type="button" className="text-action" onClick={() => void query.refetch()}>Try again</button>
    </MessagePage>
  </div>;
  return <article key={slug} className="topic-page wrap-anywhere">
    <title>{`${topic.name} — Exoverse`}</title>
    <TopicHero topic={topic} />
    {topic.overview?.trim() && <section aria-labelledby="overview-title" className="page-section unfolds">
      <h2 id="overview-title" className="eyebrow">Overview</h2>
      {topic.overview.trim().split(/\r?\n\s*\r?\n/).map((text, i) =>
        <p key={i} className="mt-4 max-w-[45rem] text-lg leading-relaxed whitespace-pre-line text-mist">{text}</p>)}
    </section>}
    <Measurements properties={topic.keyProperties} />
    <DiscoveryTimeline events={topic.discoveryTimeline} />
    <RelatedTopics slug={slug} />
    <TopicSources sources={topic.sources} />
  </article>;
}
