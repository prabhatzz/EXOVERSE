import { Link, useSearchParams } from "react-router";
import { Astronaut, CompanionTag } from "../components/art/Astronaut";
import { CollectionArt } from "../components/art/CollectionArt";
import { SkeletonCards } from "../components/ui/SkeletonCards";
import { useFocusedHeading } from "../components/ui/useFocusedHeading";
import { CollectionPlates } from "../features/categories/components/CollectionPlates";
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
  return <div>
    <h2 className="display-part">{heading}</h2>
    <p className="my-3 text-mist">{text}</p>
    <Link to={link} className="text-action">{linkText}</Link>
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
  // The unfiltered first page opens with the collections; choosing anything replaces them with the filter row.
  const landing = !searching && invalid === null && category === null && evidence === null && page === 1;
  const collectionIndex = categories.data?.items.findIndex(item => item.slug === category) ?? -1;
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
    body = <div role="alert">
      <p>The topics couldn’t be loaded.</p>
      <button type="button" className="text-action" onClick={() => void query.refetch()}>Try again</button>
    </div>;
  } else if (data === undefined) {
    body = <>
      <p role="status" className="text-mist">Loading topics…</p>
      <SkeletonCards count={6} className="mt-5 sm:grid-cols-2 lg:grid-cols-3" />
    </>;
  } else if (data.items.length === 0) {
    body = <><p className="text-mist">
      {searching ? `No published topics match “${q}”.` : evidenceText !== null
        ? `No published topics ${category === null ? "" : "in this collection "}are labelled ${evidenceText} yet.`
        : category === null ? "No topics are published yet." : "No published topics in this collection yet."}
    </p>{q !== null && <div className="mt-4"><SuggestedSearches terms={q} /></div>}</>;
  } else {
    const shownPage = data.page + 1;
    body = <>
      {query.isPlaceholderData && <p role="status" className="sr-only">Loading page {page}…</p>}
      <p className="caption text-mist">{data.totalItems} {data.totalItems === 1 ? "topic" : "topics"}</p>
      <ul aria-label="Topics" aria-busy={query.isPlaceholderData} className="mt-5 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        {data.items.map(topic => <TopicCard key={topic.slug} topic={topic} />)}
      </ul>
      {data.totalPages > 1 && <nav aria-label="Pagination" className="mt-8 flex flex-wrap items-center gap-6">
        {shownPage > 1 && <Link to={pageHref(shownPage - 1)} rel="prev"
          className="button-secondary">Previous page</Link>}
        <p className="caption text-mist">Page {shownPage} of {data.totalPages}</p>
        {shownPage < data.totalPages && <Link to={pageHref(shownPage + 1)} rel="next"
          className="button-secondary">Next page</Link>}
      </nav>}
    </>;
  }

  const search = <ExploreSearch q={q} />;
  const evidenceFilter = <EvidenceFilter category={collectionMissing ? null : category} active={searching || evidenceUnknown ? undefined : evidence} disabled={searching} />;
  const inCollection = category !== null && !collectionMissing;
  const pageTitle = <h1 id="explore-page-title" ref={heading} tabIndex={-1}
    className={`display-page mt-4 wrap-anywhere ${inCollection ? "text-[clamp(2.25rem,5vw,4.5rem)]" : ""}`}>
    {inCollection ? collectionName ?? (categories.isError ? category : "Collection") : <>Explore the <span className="accent-word">universe</span>.</>}
  </h1>;

  let opening;
  if (landing) {
    const count = categories.data?.items.length;
    opening = <div className="relative overflow-clip">
      <div className="page-layer max-plate:hidden">
        <Astronaut pose="drifting" mirrored className="absolute right-[5%] bottom-12 w-30" />
        <CompanionTag className="absolute right-0 bottom-0" />
      </div>
      <div className="page-gutter py-12 plate:py-18">
        <div className="max-w-[54rem] plate:max-w-[72%]">
          <p className="eyebrow">Explore{count ? ` · ${count} ${count === 1 ? "collection" : "collections"}` : ""}</p>
          {pageTitle}
          <p className="mt-5 max-w-[39rem] text-lg leading-relaxed text-mist">
            From worlds around other stars to ideas at the edge of physics. Every topic says how strong its evidence is.
          </p>
          {search}
          {evidenceFilter}
        </div>
      </div>
    </div>;
  } else {
    const shown = [
      searching ? `Search: “${q}”` : category === null || collectionMissing ? "All published topics" : null,
      evidenceText !== null ? `Evidence: ${evidenceText}` : null,
    ].filter(part => part !== null).join(" · ");
    opening = <>
      <div className="relative overflow-clip border-b border-line">
        {inCollection && <>
          <div className="page-layer max-plate:hidden">
            <div className="absolute top-1/2 right-0 aspect-[4/3] w-[56%] -translate-y-1/2"><CollectionArt slug={category} /></div>
            <Astronaut pose="drifting" className="absolute bottom-16 left-[45%] w-[9%]" />
            <CompanionTag className="absolute bottom-6 left-[44%]" />
          </div>
        </>}
        <div className={`page-gutter relative py-12 plate:py-18 ${inCollection ? "max-plate:pb-6 plate:min-h-[38.75rem]" : ""}`}>
          <div className={inCollection ? "plate:max-w-[40%]" : ""}>
            <p className="eyebrow">{collectionIndex >= 0 ? `Collection ${String(collectionIndex + 1).padStart(2, "0")}` : "Explore"}</p>
            {pageTitle}
            {shown !== "" && <p className="mt-5 text-lg text-mist wrap-anywhere">{shown}</p>}
          </div>
        </div>
        {inCollection && <>
          <div className="relative mx-auto h-56 max-w-96 plate:hidden"><CollectionArt slug={category} /></div>
          <div className="page-gutter relative pb-6 plate:absolute plate:bottom-0 plate:left-0">
            <p className="plate-tag">Illustration · Not an observation</p>
          </div>
        </>}
      </div>
      <div className="page-gutter border-b border-line pb-8">
        {search}
        {searching && <p className="mt-4 text-sm text-mist">The collection and evidence filters are off while you search. Clear the search to use them.</p>}
        <CollectionFilter active={searching || collectionMissing ? undefined : category} evidence={evidence} disabled={searching} />
        {evidenceFilter}
      </div>
    </>;
  }

  return <section aria-labelledby="explore-page-title">
    <title>{title}</title>
    {opening}
    {landing && <div className="page-gutter pt-6 pb-20"><CollectionPlates /></div>}
    <div className={`page-gutter pt-12 pb-24 ${landing ? "border-t border-line plate:pt-16" : ""}`}>
      {landing && <h2 className="eyebrow mb-3">All published topics</h2>}
      {body}
    </div>
  </section>;
}
