import { useEffect, useRef } from "react";
import { Link, useLocation } from "react-router";
import { Astronaut } from "../components/art/Astronaut";
import { VisualClassLegend } from "../components/science/VisualClassLegend";
import { VisualClassMark } from "../components/science/VisualClassMark";
import { ArrowIcon } from "../components/ui/icons";
import { CategoryCards } from "../features/categories/components/CategoryCards";
import { useCategories } from "../features/categories/hooks";
import { ExploreSearch } from "../features/explore/components/ExploreSearch";
import { SuggestedSearches } from "../features/search/components/SuggestedSearches";

/** "01 / 03 · Threshold". The number is for the eye only. */
const SectionNumber = ({ n }: { n: string }) => <span aria-hidden="true">{n} / 03 · </span>;

/** Only what the API counts. Nothing is shown until it has answered. */
function Counts() {
  const items = useCategories().data?.items;
  const topics = items?.reduce((sum, category) => sum + category.publishedTopicCount, 0);
  return <div className="caption min-h-20 max-w-full shrink-0 leading-5 text-mist">
    {items !== undefined && items.length > 0 && <>
      <p><span className="text-ice">{topics}</span> {topics === 1 ? "topic" : "topics"}</p>
      <p><span className="text-ice">{items.length}</span> {items.length === 1 ? "collection" : "collections"}</p>
      <p className="mt-2 text-dim">Counted from Exoverse’s own database</p>
    </>}
  </div>;
}

/**
 * The mockup's Atlas home page, with the sections whose data exists: Threshold, Premise and The index. It moves
 * only as every page does (components/universe); its own scroll choreography, featured worlds and experiences
 * arrive with M6 and M7.
 */
export function HomePage() {
  const { hash } = useLocation();
  const premise = useRef<HTMLHeadingElement>(null);

  // The app shell's <ScrollRestoration /> scrolls to the #fragment, or on Back to where the page was left;
  // focusing the heading, without scrolling, also tells keyboard and screen-reader users where they are.
  useEffect(() => {
    if (hash === "#premise") premise.current?.focus({ preventScroll: true });
  }, [hash]);

  return (
    <>
      <title>Exoverse — Worlds beyond our own</title>
      <section aria-labelledby="home-title" className="relative isolate overflow-clip">
        <div aria-hidden="true" className="planet-limb absolute -right-[20.8%] top-[61%] -z-10 max-sm:top-[76%] aspect-square w-[max(104%,56rem)]" />
        <Astronaut pose="arrival"
          className="absolute -bottom-5 right-[4%] -z-10 w-[38%] opacity-35 sm:right-[8%] sm:w-[min(30%,30svh)] plate:right-[32%] plate:w-[min(23.6%,42svh)] plate:opacity-100" />

        <div className="page-gutter flex min-h-[max(40rem,min(100svh,60rem))] flex-col pb-7 pt-32 plate:pt-40">
          <div className="flex flex-wrap items-start justify-between gap-10">
            <div className="min-w-0 max-w-[44rem] flex-[1_1_32rem] max-sm:basis-full">
              <p className="eyebrow"><SectionNumber n="01" />Threshold</p>
              <h1 id="home-title" className="display-hero mt-4 plate:max-w-[6.5em]">Worlds <span className="accent-word">beyond</span> our own.</h1>
              <div className="mt-10 flex flex-wrap gap-4">
                <Link to="/explore" className="button-primary">Start exploring</Link>
                <Link to="#premise" className="button-secondary bg-void/60">Explore the unknown<ArrowIcon /></Link>
              </div>
            </div>
            {/* On a phone the figure stands below the text, so the text keeps its height free. */}
            <p className="max-w-80 leading-relaxed text-mist max-sm:mb-[calc(72vw-4rem)]">
              An atlas of the universe, from planets and black holes to the ideas at the edge of physics. Every
              number traceable to its source; every picture labelled for what it is.
            </p>
          </div>
          <p className="plate-tag mt-auto flex-wrap self-start">
            <VisualClassMark of="artist" /><span className="text-starlight">Artist’s impression</span><span>· Drawn for Exoverse</span>
          </p>
        </div>
      </section>

      <section id="premise" aria-labelledby="premise-title"
        className="page-gutter flex flex-wrap items-end justify-between gap-12 border-t border-line py-20 plate:py-[8.75rem]">
        <div className="min-w-0 max-w-[62rem] flex-[999_1_35rem] max-sm:basis-full">
          <h2 id="premise-title" ref={premise} tabIndex={-1} className="eyebrow"><SectionNumber n="02" />Premise</h2>
          <p className="display-section mt-6">
            Some of what you see was observed. Some was rebuilt from data. Some is <span className="accent-word">imagined</span>.
            Exoverse always tells you which.
          </p>
        </div>
        <Counts />
      </section>

      <section aria-labelledby="index-title" className="page-gutter border-t border-line py-20 plate:py-[7.5rem]">
        <h2 id="index-title" className="eyebrow"><SectionNumber n="03" />The index</h2>
        <ExploreSearch q={null} display="index" />
        <SuggestedSearches terms="" />
        <CategoryCards />
      </section>

      <VisualClassLegend />
    </>
  );
}
