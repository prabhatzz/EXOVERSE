import { Link } from "react-router";
import { TopicSearch } from "../../features/search/components/TopicSearch";

export function TopNav() {
  return (
    <header className="border-b border-white/10 bg-abyss">
      <nav aria-label="Primary" className="mx-auto flex max-w-6xl flex-wrap items-center gap-x-4 gap-y-2 px-4 py-3">
        <Link to="/" className="inline-flex min-h-11 items-center text-lg font-semibold tracking-wide text-starlight">
          Exoverse
        </Link>
        <Link to="/explore" className="inline-flex min-h-11 items-center text-mist hover:text-starlight">
          Explore
        </Link>
        {/* On a phone the search has a row of its own; beside the links it would be too narrow to read. */}
        <div className="flex w-full justify-end sm:ml-auto sm:w-auto sm:flex-1">
          <TopicSearch />
        </div>
      </nav>
    </header>
  );
}
