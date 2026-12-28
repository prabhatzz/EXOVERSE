import { useId, type FormEvent } from "react";
import { Link, useLocation, useNavigate } from "react-router";
import { SearchIcon } from "../../../components/ui/icons";
import { normalizeQuery } from "../../search/api/searchTopics";
import { searchHref } from "../url";

/**
 * Searches all published topics. Submitting puts the trimmed terms in the Explore page's URL (`?q=`), from the
 * first page, so a search can be linked to, survives a reload, and Back returns to what was shown before.
 * Submitting an empty box clears the search; it does nothing while browsing. The box always shows the URL's
 * terms, also after Back and Forward. `display` is the box on the Explore page, or the home page's large line.
 */
export function ExploreSearch({ q, display = "box" }: { q: string | null; display?: "box" | "index" }) {
  const navigate = useNavigate();
  const location = useLocation();
  const inputId = useId();
  const index = display === "index";

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const terms = normalizeQuery(String(new FormData(event.currentTarget).get("q") ?? ""));
    if (terms === "" && q === null) return;
    const to = terms === "" ? "/explore" : searchHref(terms, 1);
    // Submitting the search that is already shown adds no history entry.
    void navigate(to, { replace: to === location.pathname + location.search });
  }

  return <form role="search" aria-label={index ? "Atlas" : "Explore"} onSubmit={submit} className={index ? "mt-6" : "mt-8 max-w-[44rem]"}>
    <label htmlFor={inputId} className="block text-[15px] text-mist">{index ? "Search the atlas" : "Search all topics"}</label>
    <div className={`mt-2 flex items-stretch ${index ? "border-b border-line-strong focus-within:border-ice" : "flex-wrap gap-2"}`}>
      {/* Keyed by the URL's terms, so the box is reset to them whenever the URL changes them. */}
      <input key={q ?? ""} id={inputId} name="q" type="search" defaultValue={q ?? ""} autoComplete="off"
        placeholder={index ? "Search a world, a star, a mission" : "habitable exoplanets, black holes"}
        className={index
          ? "min-h-16 w-full min-w-0 grow bg-transparent px-1 text-[clamp(1.25rem,3.3vw,3rem)] font-light placeholder:text-dim plate:min-h-22"
          : "min-h-13 min-w-0 flex-[1_1_16rem] rounded-xs border border-line-mid bg-surface px-4 placeholder:text-dim"} />
      <button type="submit" className={index ? "inline-flex min-w-11 cursor-pointer items-center justify-center text-mist hover:text-ice" : "button-secondary min-h-13 cursor-pointer"}>
        {index ? <><span className="sr-only">Search</span><SearchIcon size={24} /></> : "Search"}
      </button>
      {q !== null && <Link to="/explore" className="text-action px-2">Clear search</Link>}
    </div>
  </form>;
}
