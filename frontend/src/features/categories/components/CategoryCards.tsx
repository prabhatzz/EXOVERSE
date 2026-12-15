import { useCategories } from "../hooks";

export function publishedTopicsLabel(count: number): string {
  if (count === 0) return "No published topics yet";
  return count === 1 ? "1 published topic" : `${count} published topics`;
}

// The cards become links when the Explore page exists (M4 slice 2); until then nothing links to an empty page.
export function CategoryCards() {
  const query = useCategories();
  if (query.isPending) return <p role="status" className="mt-6 text-mist">Loading collections…</p>;
  if (query.isError) {
    return <div role="alert" className="mt-6">
      <p>The collections couldn’t be loaded.</p>
      <button className="min-h-11 text-ice underline" onClick={() => void query.refetch()}>Try again</button>
    </div>;
  }
  if (!query.data.items.length) return <p className="mt-6 text-mist">No collections are published yet.</p>;
  return <ul className="mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">{query.data.items.map(category =>
    <li key={category.slug} className="rounded border border-dim/40 bg-surface p-5">
      <h3 className="text-lg">{category.name}</h3>
      <p className="mt-2 font-mono text-sm text-mist">{publishedTopicsLabel(category.publishedTopicCount)}</p>
    </li>)}</ul>;
}
