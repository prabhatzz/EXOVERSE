import type { ReactNode } from "react";
import { Link } from "react-router";
import { Astronaut, CompanionTag } from "../art/Astronaut";
import { useFocusedHeading } from "./useFocusedHeading";

/** A page that only has something to say (not found, failed) and the ways on from there. */
export function MessagePage({ heading, text, children }: { heading: string; text: string; children: ReactNode }) {
  const ref = useFocusedHeading(heading);
  return <section className="page-gutter relative min-h-[36rem] overflow-clip py-16 plate:py-24">
    <title>{`${heading} — Exoverse`}</title>
    <h1 ref={ref} tabIndex={-1} className="display-page max-w-[44rem]">{heading}</h1>
    <p className="mt-5 mb-6 text-lg text-mist">{text}</p>
    <div className="flex flex-wrap gap-x-6">{children}</div>
    <Astronaut pose="drifting" className="absolute right-[14%] bottom-24 w-44 max-plate:hidden" />
    <CompanionTag className="absolute right-[13%] bottom-8" />
  </section>;
}

export function MessageLink({ to, children }: { to: string; children: ReactNode }) {
  return <Link to={to} className="text-action">{children}</Link>;
}
