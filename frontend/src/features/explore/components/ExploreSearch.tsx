import { useId, type FormEvent } from "react";
import { Link, useLocation, useNavigate } from "react-router";
import { normalizeQuery } from "../../search/api/searchTopics";
import { searchHref } from "../url";

/**
 * Searches all published topics from the Explore page. Submitting puts the trimmed terms in the URL (`?q=`),
 * from the first page, so a search can be linked to, survives a reload, and Back returns to what was shown
 * before. Submitting an empty box clears the search; it does nothing while browsing. The box always shows
 * the URL's terms, also after Back and Forward.
 */
export function ExploreSearch({ q }: { q: string | null }) {
  const navigate = useNavigate();
  const location = useLocation();
  const inputId = useId();

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const terms = normalizeQuery(String(new FormData(event.currentTarget).get("q") ?? ""));
    if (terms === "" && q === null) return;
    const to = terms === "" ? "/explore" : searchHref(terms, 1);
    // Submitting the search that is already shown adds no history entry.
    void navigate(to, { replace: to === location.pathname + location.search });
  }

  return <form role="search" aria-label="Explore" onSubmit={submit} className="mt-6 flex flex-wrap items-end gap-2">
    <div className="flex min-w-0 flex-1 flex-col gap-1 sm:max-w-md">
      <label htmlFor={inputId} className="font-mono text-sm uppercase tracking-widest text-mist">Search all topics</label>
      {/* Keyed by the URL's terms, so the box is reset to them whenever the URL changes them. */}
      <input key={q ?? ""} id={inputId} name="q" type="search" defaultValue={q ?? ""} autoComplete="off"
        className="min-h-11 w-full rounded-full border border-white/15 bg-surface px-4 text-starlight" />
    </div>
    <button type="submit" className="min-h-11 rounded border border-ice px-4 text-ice">Search</button>
    {q !== null && <Link to="/explore" className="inline-flex min-h-11 items-center text-ice underline">Clear search</Link>}
  </form>;
}
