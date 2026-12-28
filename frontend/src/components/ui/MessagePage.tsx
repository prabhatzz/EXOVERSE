import type { ReactNode } from "react";
import { Link } from "react-router";
import { useFocusedHeading } from "./useFocusedHeading";

/** A page that only has something to say (not found, failed) and the ways on from there. */
export function MessagePage({ heading, text, children }: { heading: string; text: string; children: ReactNode }) {
  const ref = useFocusedHeading(heading);
  return <section>
    <title>{`${heading} — Exoverse`}</title>
    <h1 ref={ref} tabIndex={-1} className="text-3xl">{heading}</h1>
    <p className="my-3 text-mist">{text}</p>
    <div className="flex flex-wrap gap-x-6">{children}</div>
  </section>;
}

export function MessageLink({ to, children }: { to: string; children: ReactNode }) {
  return <Link to={to} className="inline-flex min-h-11 items-center text-ice underline">{children}</Link>;
}
