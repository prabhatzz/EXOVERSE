import { Link } from "react-router";
import { SkeletonCards } from "../../../components/ui/SkeletonCards";
import { exploreHref } from "../../explore/url";
import { publishedTopicsLabel } from "../format";
import { useCategories } from "../hooks";

// A collection with published topics links to its Explore page; one without has nothing to show, so no link.
export function CategoryCards() {
  const query = useCategories();
  if (query.isPending) return <>
    <p role="status" className="mt-6 text-mist">Loading collections…</p>
    <SkeletonCards count={6} className="mt-3 sm:grid-cols-2 lg:grid-cols-3" />
  </>;
  if (query.isError) {
    return <div role="alert" className="mt-6">
      <p>The collections couldn’t be loaded.</p>
      <button className="min-h-11 text-ice underline" onClick={() => void query.refetch()}>Try again</button>
    </div>;
  }
  if (!query.data.items.length) return <p className="mt-6 text-mist">No collections are published yet.</p>;
  return <ul className="mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">{query.data.items.map(category =>
    <li key={category.slug} className="rounded border border-dim/40 bg-surface p-5">
      <h3 className="text-lg">{category.publishedTopicCount > 0
        ? <Link to={exploreHref({ category: category.slug, page: 1 })} className="inline-flex min-h-11 items-center text-ice underline">{category.name}</Link>
        : category.name}</h3>
      <p className="mt-2 font-mono text-sm text-mist">{publishedTopicsLabel(category.publishedTopicCount)}</p>
    </li>)}</ul>;
}
