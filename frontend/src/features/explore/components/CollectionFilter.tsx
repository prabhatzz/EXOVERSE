import type { ReactNode } from "react";
import { Link } from "react-router";
import type { EvidenceLabel } from "../../../lib/scientificLabels";
import { publishedTopicsLabel } from "../../categories/format";
import { useCategories } from "../../categories/hooks";
import { exploreHref } from "../url";

/**
 * A filter choice: a plain link to the filtered URL, marked `aria-current` when it is the one shown.
 * Disabled (while a search is shown), it stays in place as a link without a target, announced as unavailable.
 */
export function FilterLink({ to, current, disabled = false, children }: { to: string; current: boolean; disabled?: boolean; children: ReactNode }) {
  if (disabled) {
    return <a role="link" aria-disabled="true"
      className="caption inline-flex min-h-11 cursor-not-allowed items-center rounded-xs border border-line px-4 text-dim">{children}</a>;
  }
  return <Link to={to} aria-current={current ? "true" : undefined}
    className={`caption inline-flex min-h-11 items-center rounded-xs border px-4 ${current ? "border-ice text-starlight" : "border-line-mid text-mist hover:border-ice/60 hover:text-starlight"}`}>
    {children}
  </Link>;
}

/**
 * "All", then each collection that has published topics, in the server's order. Shares the home page's
 * cached list. `active` is the selected collection, null for "All", or undefined for none (an unknown collection).
 * The chosen evidence label is kept, and the page goes back to the first.
 * Each collection shows the server's published-topic count, but only with no evidence label chosen:
 * the counts are collection totals and would mislead next to a filtered list. "All" has no count.
 * `disabled` while a search is shown: search has no collection filter.
 */
export function CollectionFilter({ active, evidence, disabled = false }: { active: string | null | undefined; evidence: EvidenceLabel | null; disabled?: boolean }) {
  const categories = useCategories();
  const withTopics = categories.data?.items.filter(category => category.publishedTopicCount > 0) ?? [];
  const showCounts = evidence === null;
  return <nav aria-label="Collections" className="mt-4">
    <ul className="flex flex-wrap gap-2">
      <li><FilterLink to={exploreHref({ category: null, evidence, page: 1 })} current={active === null} disabled={disabled}>All</FilterLink></li>
      {withTopics.map(category => <li key={category.slug}>
        <FilterLink to={exploreHref({ category: category.slug, evidence, page: 1 })} current={active === category.slug} disabled={disabled}>
          {category.name}
          {showCounts && <>
            <span className="sr-only">, {publishedTopicsLabel(category.publishedTopicCount)}</span>
            <span aria-hidden="true" className="ml-2 text-dim">{category.publishedTopicCount}</span>
          </>}
        </FilterLink>
      </li>)}
    </ul>
    {categories.isError && <div role="alert" className="mt-2 text-sm">
      <p>The collections couldn’t be loaded.</p>
      <button type="button" className="text-action" onClick={() => void categories.refetch()}>Try again</button>
    </div>}
  </nav>;
}
