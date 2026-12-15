import { useEffect, useRef } from "react";
import { Link, useLocation } from "react-router";
import { CategoryCards } from "../features/categories/components/CategoryCards";

/**
 * M4 functional homepage skeleton (VIS-C11): a static placeholder hero and the Explore section.
 * The cinematic hero, astronaut artwork and scroll choreography arrive in M7; nothing here animates.
 */
export function HomePage() {
  const { hash } = useLocation();
  const exploreHeading = useRef<HTMLHeadingElement>(null);

  // React Router does not move to a #fragment on client-side navigation. Focusing the heading
  // scrolls it into view and tells keyboard and screen-reader users where they are.
  useEffect(() => {
    if (hash === "#explore") exploreHeading.current?.focus();
  }, [hash]);

  return (
    <>
      <title>Exoverse — Worlds beyond our own</title>
      <section aria-labelledby="home-title" className="home-hero-placeholder flex min-h-[50vh] flex-col justify-end rounded border border-dim/30 p-6 sm:p-10">
        <h1 id="home-title" className="text-4xl font-semibold sm:text-5xl">Exoverse</h1>
        <p className="mt-2 text-lg text-mist">Worlds beyond our own</p>
        <Link to="#explore" className="mt-6 inline-flex min-h-11 items-center self-start text-ice underline">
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
