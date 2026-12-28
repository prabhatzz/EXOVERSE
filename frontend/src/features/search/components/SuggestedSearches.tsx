import { Link } from "react-router";
import { searchHref } from "../../explore/url";

// The two examples Blueprint v0.3 section 8 names for an empty search. They are plain search terms, not topics.
const SUGGESTED_SEARCHES = ["habitable exoplanets", "black holes"];

/** Other searches to try when `terms` matched nothing. `onChoose` runs when one is followed. */
export function SuggestedSearches({ terms: failed, onChoose }: { terms: string; onChoose?: () => void }) {
  return <div className="text-sm text-mist">
    <p>You could try:</p>
    <ul aria-label="Suggested searches" className="flex flex-wrap gap-x-6">
      {SUGGESTED_SEARCHES.filter(terms => terms !== failed.toLowerCase()).map(terms => <li key={terms}>
        <Link to={searchHref(terms, 1)} onClick={onChoose} className="inline-flex min-h-11 items-center text-ice underline">{terms}</Link>
      </li>)}
    </ul>
  </div>;
}
