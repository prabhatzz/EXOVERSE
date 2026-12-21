import { Outlet, ScrollRestoration } from "react-router";
import { TopNav } from "./TopNav";

export function AppShell() {
  return (
    <div className="min-h-screen bg-void text-starlight">
      <a
        href="#main"
        className="sr-only focus:not-sr-only focus:absolute focus:left-2 focus:top-2 focus:z-30 focus:rounded focus:bg-surface focus:px-3 focus:py-2"
      >
        Skip to main content
      </a>
      <TopNav />
      <main id="main" className="mx-auto max-w-6xl px-4 py-10">
        <Outlet />
      </main>
      {/* A new page starts at the top (or at its #fragment); back and forward return to the saved position. */}
      <ScrollRestoration />
    </div>
  );
}
