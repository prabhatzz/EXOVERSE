import { useEffect, useRef } from "react";
import { Outlet, ScrollRestoration } from "react-router";
import { trackPointer } from "../../components/universe/pointerField";
import { Sky } from "../../components/universe/Sky";
import { TopNav } from "./TopNav";

/**
 * Header, page, footer, and the one sky behind them all. Pages are full width: each section sets its own gutters
 * (`page-gutter`).
 */
export function AppShell() {
  const universe = useRef<HTMLDivElement>(null);
  useEffect(() => trackPointer(universe.current!), []);
  return (
    <div ref={universe} className="universe relative isolate flex min-h-screen flex-col text-starlight">
      <Sky />
      <a
        href="#main"
        className="sr-only focus:not-sr-only focus:absolute focus:left-2 focus:top-2 focus:z-30 focus:bg-surface focus:px-3 focus:py-2"
      >
        Skip to main content
      </a>
      <TopNav />
      <main id="main" className="grow">
        <Outlet />
      </main>
      <footer className="page-gutter caption border-t border-line py-7 text-mist">
        Exoverse · Worlds beyond our own · Independent, not endorsed by NASA or any agency · The sky behind the pages is
        imagined, not a map of a real one · Sound design · Prabhat Gupta · MIT licence · Made in your browser, not
        recorded in space
      </footer>
      {/* A new page starts at the top (or at its #fragment); back and forward return to the saved position. */}
      <ScrollRestoration />
    </div>
  );
}
