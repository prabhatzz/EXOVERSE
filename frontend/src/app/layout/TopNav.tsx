import { Link } from "react-router";
import { TopicSearch } from "../../features/search/components/TopicSearch";

export function TopNav() {
  return (
    <header className="border-b border-white/10 bg-abyss">
      <nav aria-label="Primary" className="mx-auto flex max-w-6xl items-center gap-4 px-4 py-3">
        <Link to="/" className="text-lg font-semibold tracking-wide text-starlight">
          Exoverse
        </Link>
        <div className="ml-auto flex w-full justify-end">
          <TopicSearch />
        </div>
      </nav>
    </header>
  );
}
