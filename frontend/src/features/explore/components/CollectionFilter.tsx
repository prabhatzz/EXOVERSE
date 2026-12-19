import type { ReactNode } from "react";
import { Link } from "react-router";
import type { EvidenceLabel } from "../../../lib/scientificLabels";
import { useCategories } from "../../categories/hooks";
import { exploreHref } from "../url";

/** A filter choice: a plain link to the filtered URL, marked `aria-current` when it is the one shown. */
export function FilterLink({ to, current, children }: { to: string; current: boolean; children: ReactNode }) {
  return <Link to={to} aria-current={current ? "true" : undefined}
    className={`inline-flex min-h-11 items-center rounded border px-3 ${current ? "border-ice text-starlight" : "border-dim/40 text-mist hover:text-starlight"}`}>
    {children}
  </Link>;
}

/**
 * "All", then each collection that has published topics, in the server's order. Shares the home page's
 * cached list. `active` is the selected collection, null for "All", or undefined for none (an unknown collection).
 * The chosen evidence label is kept, and the page goes back to the first.
 */
export function CollectionFilter({ active, evidence }: { active: string | null | undefined; evidence: EvidenceLabel | null }) {
  const categories = useCategories();
  const withTopics = categories.data?.items.filter(category => category.publishedTopicCount > 0) ?? [];
  return <nav aria-label="Collections" className="mt-6">
    <ul className="flex flex-wrap gap-2">
      <li><FilterLink to={exploreHref({ category: null, evidence, page: 1 })} current={active === null}>All</FilterLink></li>
      {withTopics.map(category => <li key={category.slug}>
        <FilterLink to={exploreHref({ category: category.slug, evidence, page: 1 })} current={active === category.slug}>{category.name}</FilterLink>
      </li>)}
    </ul>
    {categories.isError && <div role="alert" className="mt-2 text-sm">
      <p>The collections couldn’t be loaded.</p>
      <button className="min-h-11 text-ice underline" onClick={() => void categories.refetch()}>Try again</button>
    </div>}
  </nav>;
}
