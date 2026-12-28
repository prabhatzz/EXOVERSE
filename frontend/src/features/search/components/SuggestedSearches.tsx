import { Link } from "react-router";
import { searchHref } from "../../explore/url";

// The two examples Blueprint v0.3 section 8 names for an empty search. They are plain search terms, not topics.
const SUGGESTED_SEARCHES = ["habitable exoplanets", "black holes"];

/**
 * Searches to try, or others to try when `terms` matched nothing (then introduced as such). `onChoose` runs
 * when one is followed.
 */
export function SuggestedSearches({ terms: failed, onChoose }: { terms: string; onChoose?: () => void }) {
  return <div className="text-sm text-mist">
    {failed !== "" && <p>You could try:</p>}
    <ul aria-label="Suggested searches" className="flex flex-wrap gap-x-5">
      {SUGGESTED_SEARCHES.filter(terms => terms !== failed.toLowerCase()).map(terms => <li key={terms}>
        <Link to={searchHref(terms, 1)} onClick={onChoose} className="caption inline-flex min-h-11 items-center text-mist underline underline-offset-4 hover:text-ice">{terms}</Link>
      </li>)}
    </ul>
  </div>;
}
