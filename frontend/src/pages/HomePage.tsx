import { useEffect, useRef } from "react";
import { Link, useLocation } from "react-router";
import { CategoryCards } from "../features/categories/components/CategoryCards";
import { HeroSilhouette } from "./HeroSilhouette";

/**
 * M4 functional homepage skeleton (VIS-C11): a static placeholder hero and the Explore section.
 * The cinematic hero, astronaut artwork and scroll choreography arrive in M7; nothing here animates.
 */
export function HomePage() {
  const { hash } = useLocation();
  const exploreHeading = useRef<HTMLHeadingElement>(null);

  // The app shell's <ScrollRestoration /> scrolls to the #fragment, or on Back to where the page was left;
  // focusing the heading, without scrolling, also tells keyboard and screen-reader users where they are.
  useEffect(() => {
    if (hash === "#explore") exploreHeading.current?.focus({ preventScroll: true });
  }, [hash]);

  return (
    <>
      <title>Exoverse — Worlds beyond our own</title>
      <section aria-labelledby="home-title" className="home-hero-placeholder relative flex min-h-[50vh] flex-col justify-end rounded border border-dim/30 p-6 sm:p-10">
        <HeroSilhouette className="pointer-events-none absolute right-4 top-6 h-2/5 text-dim opacity-35 sm:right-12 sm:top-[12%] sm:h-3/4" />
        <h1 id="home-title" className="relative text-4xl font-semibold sm:text-5xl">Exoverse</h1>
        <p className="relative mt-2 text-lg text-mist">Worlds beyond our own</p>
        <Link to="#explore" className="relative mt-6 inline-flex min-h-11 items-center self-start text-ice underline">
          Explore the collections
        </Link>
      </section>

      <section id="explore" aria-labelledby="explore-title" className="mt-12">
        <h2 id="explore-title" ref={exploreHeading} tabIndex={-1} className="text-2xl font-normal">Explore</h2>
        <p className="mt-2 text-mist">The collections of the atlas.</p>
        <CategoryCards />
      </section>
    </>
  );
}
