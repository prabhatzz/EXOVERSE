import { Link } from "react-router";
import { CollectionArt } from "../../../components/art/CollectionArt";
import { exploreHref } from "../../explore/url";
import { publishedTopicsLabel } from "../format";
import { useCategories } from "../hooks";

// The mockup's staggered rows on a 12-column grid: a wide plate and a narrow one, three equal, then wide and narrow.
const WIDE = "plate:col-span-7", NARROW = "plate:col-span-5", THIRD = "plate:col-span-4";
const ROWS = [WIDE, NARROW, THIRD, THIRD, THIRD, WIDE, NARROW];

/** The Explore page's opening: a plate for every collection, in the server's order. An empty one is no link. */
export function CollectionPlates() {
  const query = useCategories();
  if (query.isError) return <nav aria-label="Collections">
    <div role="alert">
      <p>The collections couldn’t be loaded.</p>
      <button type="button" className="text-action" onClick={() => void query.refetch()}>Try again</button>
    </div>
  </nav>;
  const collections = query.data?.items;
  if (collections?.length === 0) return null;
  return <nav aria-label="Collections">
    <ul aria-hidden={collections ? undefined : "true"} className={`grid grid-cols-12 gap-y-10 sm:gap-x-6 ${collections ? "" : "motion-safe:animate-pulse"}`}>
      {(collections ?? ROWS).map((collection, index) => {
        const span = ROWS[index % ROWS.length]!;
        const cell = `col-span-12 sm:col-span-6 ${span}`;
        const frame = `relative overflow-clip border border-line bg-abyss aspect-video sm:aspect-[4/3] ${span === WIDE ? "plate:aspect-video" : ""}`;
        if (typeof collection === "string") return <li key={index} className={cell}><div className={frame} /><div className="mt-4 h-20 bg-surface" /></li>;
        const count = collection.publishedTopicCount;
        // The link's own box covers the plate and its text, so all of it is the target.
        return <li key={collection.slug} className={`group relative min-w-0 ${cell}`}>
          <div className={`${frame} ${count > 0 ? "group-hover:border-ice/60" : ""}`}><CollectionArt slug={collection.slug} /></div>
          <p className="caption mt-4 text-mist">
            <span aria-hidden="true">{String(index + 1).padStart(2, "0")} · </span>
            <span aria-hidden={count > 0 ? "true" : undefined}>{publishedTopicsLabel(count)}</span>
          </p>
          <h2 className={`mt-2 text-2xl leading-tight font-light ${span === WIDE ? "plate:text-[2rem]" : "plate:text-[1.625rem]"}`}>{count > 0
            ? <Link to={exploreHref({ category: collection.slug, page: 1 })} className="group-hover:text-ice after:absolute after:inset-0">
              {collection.name}<span className="sr-only">, {publishedTopicsLabel(count)}</span>
            </Link>
            : <span className="text-mist">{collection.name}</span>}</h2>
        </li>;
      })}
    </ul>
    {collections && <p className="caption mt-10 text-dim">The drawings are illustrations made for Exoverse. They are not observations.</p>}
  </nav>;
}
