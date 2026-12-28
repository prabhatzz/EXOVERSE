import { useId, useRef, useState, type FocusEvent, type KeyboardEvent } from "react";
import { Link, NavLink, useLocation } from "react-router";
import { OrbitIcon, SearchIcon } from "../../components/ui/icons";
import { SoundControl } from "../../components/universe/SoundControl";
import { TopicSearch } from "../../features/search/components/TopicSearch";

/** The site header. It lies over the home page's opening drawing, and stands above every other page, on the same sky. */
export function TopNav() {
  const { key, pathname } = useLocation();
  const [searchOpen, setSearchOpen] = useState(false);
  const [shownKey, setShownKey] = useState(key);
  const toggle = useRef<HTMLButtonElement>(null);
  const panelId = useId();

  // Opening another page closes the search. Adjusted while rendering, so the panel never shows over the new page.
  if (key !== shownKey) {
    setShownKey(key);
    setSearchOpen(false);
  }

  // The search box handles the first Escape itself while its list of suggestions is open.
  function closeOnEscape(event: KeyboardEvent) {
    if (event.key !== "Escape" || event.defaultPrevented || !searchOpen) return;
    setSearchOpen(false);
    toggle.current?.focus();
  }

  // The open panel lies over the top of the page, so it closes before it can cover what has the focus there.
  function closeWhenFocusLeaves(event: FocusEvent<HTMLElement>) {
    if (event.relatedTarget && !event.currentTarget.contains(event.relatedTarget)) setSearchOpen(false);
  }

  return (
    <header onKeyDown={closeOnEscape} onBlur={closeWhenFocusLeaves}
      className={`z-20 ${pathname === "/" ? "absolute inset-x-0 top-0" : "relative"}`}>
      <nav aria-label="Primary" className="page-gutter flex flex-wrap items-center justify-between gap-x-2 py-4">
        <Link to="/" data-lean className="inline-flex min-h-11 items-center gap-2.5 font-mono text-[13px] font-medium tracking-[0.24em] uppercase hover:text-ice">
          <OrbitIcon />Exoverse
        </Link>
        <div className="flex flex-wrap items-center gap-x-2 text-sm min-[24rem]:gap-x-5 sm:gap-x-7">
          <NavLink to="/explore" end data-lean className="inline-flex min-h-11 items-center text-mist hover:text-ice aria-[current=page]:text-starlight">
            Explore
          </NavLink>
          <button ref={toggle} type="button" data-lean aria-expanded={searchOpen} aria-controls={searchOpen ? panelId : undefined}
            onClick={() => setSearchOpen(!searchOpen)}
            className="inline-flex min-h-11 cursor-pointer items-center gap-1.5 text-mist hover:text-ice aria-expanded:text-starlight">
            <SearchIcon />Search
          </button>
          <SoundControl />
        </div>
      </nav>
      {searchOpen && <div id={panelId} className="page-gutter comes-forward absolute inset-x-0 top-full border-y border-line bg-abyss py-6">
        <TopicSearch autoFocus />
      </div>}
    </header>
  );
}
