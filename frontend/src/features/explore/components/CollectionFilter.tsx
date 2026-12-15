import type { ReactNode } from "react";
import { Link } from "react-router";
import { useCategories } from "../../categories/hooks";
import { exploreHref } from "../url";

function FilterLink({ to, current, children }: { to: string; current: boolean; children: ReactNode }) {
  return <Link to={to} aria-current={current ? "true" : undefined}
    className={`inline-flex min-h-11 items-center rounded border px-3 ${current ? "border-ice text-starlight" : "border-dim/40 text-mist hover:text-starlight"}`}>
    {children}
  </Link>;
}

/**
 * "All", then each collection that has published topics, in the server's order. Shares the home page's
 * cached list. `active` is the selected collection, null for "All", or undefined for none (an unknown collection).
 */
export function CollectionFilter({ active }: { active: string | null | undefined }) {
  const categories = useCategories();
  const withTopics = categories.data?.items.filter(category => category.publishedTopicCount > 0) ?? [];
  return <nav aria-label="Collections" className="mt-6">
    <ul className="flex flex-wrap gap-2">
      <li><FilterLink to="/explore" current={active === null}>All</FilterLink></li>
      {withTopics.map(category => <li key={category.slug}>
        <FilterLink to={exploreHref({ category: category.slug, page: 1 })} current={active === category.slug}>{category.name}</FilterLink>
      </li>)}
    </ul>
    {categories.isError && <div role="alert" className="mt-2 text-sm">
      <p>The collections couldn’t be loaded.</p>
      <button className="min-h-11 text-ice underline" onClick={() => void categories.refetch()}>Try again</button>
    </div>}
  </nav>;
}
