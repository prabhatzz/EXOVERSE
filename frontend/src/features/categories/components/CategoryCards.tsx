import { Link } from "react-router";
import { ArrowIcon } from "../../../components/ui/icons";
import { exploreHref } from "../../explore/url";
import { publishedTopicsLabel } from "../format";
import { useCategories } from "../hooks";

/**
 * The home page's index: one full-width row for each collection, in the server's order. A collection with
 * published topics links to its Explore page; one without has nothing to show, so no link.
 */
export function CategoryCards() {
  const query = useCategories();
  if (query.isPending) return <>
    <p role="status" className="mt-14 text-mist">Loading collections…</p>
    <ul aria-hidden="true" className="mt-3 border-t border-line motion-safe:animate-pulse">
      {Array.from({ length: 7 }, (_, index) => <li key={index} className="border-b border-line py-7">
        <div className="h-9 w-3/5 bg-surface" />
      </li>)}
    </ul>
  </>;
  if (query.isError) {
    return <div role="alert" className="mt-14">
      <p>The collections couldn’t be loaded.</p>
      <button type="button" className="text-action" onClick={() => void query.refetch()}>Try again</button>
    </div>;
  }
  if (!query.data.items.length) return <p className="mt-14 text-mist">No collections are published yet.</p>;
  return <ul aria-label="Collections" className="mt-14 border-t border-line">{query.data.items.map((category, index) => {
    const linked = category.publishedTopicCount > 0;
    // The link's own box covers the whole row, so the row is the target while its name stays the collection's.
    return <li key={category.slug} className={`relative flex flex-wrap items-center gap-x-6 gap-y-1 border-b border-line py-5 ${linked ? "hover:text-ice" : "text-mist"}`}>
      <span aria-hidden="true" className="caption w-8 text-mist">{String(index + 1).padStart(2, "0")}</span>
      <h3 className="display-section min-w-0 flex-[1_1_20rem] wrap-anywhere max-sm:basis-[70%]">{linked
        ? <Link to={exploreHref({ category: category.slug, page: 1 })} className="after:absolute after:inset-0">{category.name}</Link>
        : category.name}</h3>
      <p className="caption text-mist max-sm:order-1 max-sm:ml-14 max-sm:basis-full">{publishedTopicsLabel(category.publishedTopicCount)}</p>
      <span className={linked ? undefined : "invisible"}><ArrowIcon size={18} /></span>
    </li>;
  })}</ul>;
}
