import { Link, useSearchParams } from "react-router";
import { SkeletonCards } from "../components/ui/SkeletonCards";
import { useFocusedHeading } from "../components/ui/useFocusedHeading";
import { useCategories } from "../features/categories/hooks";
import { CollectionFilter } from "../features/explore/components/CollectionFilter";
import { EvidenceFilter } from "../features/explore/components/EvidenceFilter";
import { ExploreSearch } from "../features/explore/components/ExploreSearch";
import { TopicCard } from "../features/explore/components/TopicCard";
import { useTopicList, useTopicSearchPage } from "../features/explore/hooks";
import { exploreHref, readExploreParams, searchHref } from "../features/explore/url";
import { SuggestedSearches } from "../features/search/components/SuggestedSearches";
import { EVIDENCE_LABEL_TEXT } from "../lib/scientificLabels";

function NotFound({ heading, text, link, linkText }: { heading: string; text: string; link: string; linkText: string }) {
  return <div className="mt-8">
    <h2 className="text-2xl font-normal">{heading}</h2>
    <p className="my-3 text-mist">{text}</p>
    <Link to={link} className="inline-flex min-h-11 items-center text-ice underline">{linkText}</Link>
  </div>;
}

/**
 * M4 Explore page: the published topics, optionally in one collection and with one evidence label, or the
 * ones matching a search, a page at a time. Everything it shows is in the URL
 * (`?category=<slug>&evidence=<LABEL>&page=<n>`, or `?q=<terms>&page=<n>`), so a filtered page or a search
 * can be linked to, survives a reload, and Back works. While it searches, the filters are off: the search
 * API has no collection or evidence filter.
 */
export function ExplorePage() {
  const [searchParams] = useSearchParams();
  const { category, evidence, q, page, invalid } = readExploreParams(searchParams);
  const searching = q !== null;
  const list = useTopicList(category, evidence, page, invalid === null && !searching);
  const results = useTopicSearchPage(q, page, invalid === null && searching);
  const query = searching ? results : list.query;
  const categoryNotFound = !searching && list.categoryNotFound;
  const categories = useCategories();

  // A new filter or page replaces the content without a page load: move focus to the heading so
  // keyboard and screen-reader users start from the top of the new list.
  const heading = useFocusedHeading(searchParams.toString());

  const data = query.data;
  const collectionName = category === null ? null
    : categories.data?.items.find(item => item.slug === category)?.name ?? data?.items[0]?.category.name ?? null;
  const pageMissing = invalid === "page" || (data !== undefined && data.items.length === 0 && page > 1);
  const collectionMissing = invalid === "category" || categoryNotFound;
  const evidenceUnknown = invalid === "evidence";
  const evidenceText = evidence === null ? null : EVIDENCE_LABEL_TEXT[evidence];
  const filterNames = [collectionName, evidenceText].filter(name => name !== null).join(" · ");
  const pageHref = (target: number) => q !== null ? searchHref(q, target) : exploreHref({ category, evidence, page: target });

  let title = searching ? `Search: ${q} — Explore — Exoverse` : filterNames ? `${filterNames} — Explore — Exoverse` : "Explore — Exoverse";
  let body;
  if (invalid === "q") {
    title = "Invalid search — Exoverse";
    body = <NotFound heading="Invalid search" text="Search terms need 2 to 80 characters, not counting spaces at either end."
      link="/explore" linkText="Browse all topics" />;
  } else if (collectionMissing) {
    title = "Collection not found — Exoverse";
    body = <NotFound heading="Collection not found" text="There’s no collection at this address."
      link="/explore" linkText="Browse all topics" />;
  } else if (evidenceUnknown) {
    title = "Unknown evidence label — Exoverse";
    body = <NotFound heading="Unknown evidence label"
      text="This address asks for an evidence label that doesn’t exist. The labels are Observed, Established, Theoretical, Hypothesis and Speculative."
      link={exploreHref({ category, page: 1 })} linkText="Show topics with any evidence label" />;
  } else if (pageMissing) {
    title = "Page not found — Explore — Exoverse";
    body = <NotFound heading="Page not found" text="This page of results doesn’t exist."
      link={pageHref(1)} linkText="Go to the first page" />;
  } else if (data === undefined && query.isError) {
    body = <div role="alert" className="mt-8">
      <p>The topics couldn’t be loaded.</p>
      <button className="min-h-11 text-ice underline" onClick={() => void query.refetch()}>Try again</button>
    </div>;
  } else if (data === undefined) {
    body = <>
      <p role="status" className="mt-8 text-mist">Loading topics…</p>
      <SkeletonCards count={6} className="mt-3 sm:grid-cols-2" />
    </>;
  } else if (data.items.length === 0) {
    body = <><p className="mt-8 text-mist">
      {searching ? `No published topics match “${q}”.` : evidenceText !== null
        ? `No published topics ${category === null ? "" : "in this collection "}are labelled ${evidenceText} yet.`
        : category === null ? "No topics are published yet." : "No published topics in this collection yet."}
    </p>{q !== null && <div className="mt-4"><SuggestedSearches terms={q} /></div>}</>;
  } else {
    const shownPage = data.page + 1;
    body = <>
      {query.isPlaceholderData && <p role="status" className="sr-only">Loading page {page}…</p>}
      <p className="mt-8 font-mono text-sm text-mist">{data.totalItems} {data.totalItems === 1 ? "topic" : "topics"}</p>
      <ul aria-label="Topics" aria-busy={query.isPlaceholderData} className="mt-3 grid gap-3 sm:grid-cols-2">
        {data.items.map(topic => <TopicCard key={topic.slug} topic={topic} />)}
      </ul>
      {data.totalPages > 1 && <nav aria-label="Pagination" className="mt-8 flex flex-wrap items-center gap-6">
        {shownPage > 1 && <Link to={pageHref(shownPage - 1)} rel="prev"
          className="inline-flex min-h-11 items-center text-ice underline">Previous page</Link>}
        <p className="font-mono text-sm text-mist">Page {shownPage} of {data.totalPages}</p>
        {shownPage < data.totalPages && <Link to={pageHref(shownPage + 1)} rel="next"
          className="inline-flex min-h-11 items-center text-ice underline">Next page</Link>}
      </nav>}
    </>;
  }

  return <section aria-labelledby="explore-page-title">
    <title>{title}</title>
    <h1 id="explore-page-title" ref={heading} tabIndex={-1} className="text-4xl font-semibold">Explore</h1>
    <p className="mt-2 text-mist">
      {searching ? `Search: “${q}”` : category === null || collectionMissing ? "All published topics" : `Collection: ${collectionName ?? category}`}
      {evidenceText !== null && ` · Evidence: ${evidenceText}`}
    </p>
    <ExploreSearch q={q} />
    {searching && <p className="mt-4 text-sm text-mist">The collection and evidence filters are off while you search. Clear the search to use them.</p>}
    <CollectionFilter active={searching || collectionMissing ? undefined : category} evidence={evidence} disabled={searching} />
    <EvidenceFilter category={collectionMissing ? null : category} active={searching || evidenceUnknown ? undefined : evidence} disabled={searching} />
    {body}
  </section>;
}
