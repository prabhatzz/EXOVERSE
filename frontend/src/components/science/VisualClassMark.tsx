export type VisualClass = "observed" | "scientific" | "illustrative" | "artist";

// ● ◐ ◎ ○, drawn rather than typed: the site's fonts have no such characters, and a fallback font would vary.
const marks = {
  observed: <circle cx="8" cy="8" r="6" fill="currentColor" />,
  scientific: <><circle cx="8" cy="8" r="6" /><path d="M8 2a6 6 0 0 0 0 12Z" fill="currentColor" stroke="none" /></>,
  illustrative: <><circle cx="8" cy="8" r="6" /><circle cx="8" cy="8" r="2.75" /></>,
  artist: <circle cx="8" cy="8" r="6" />,
};

/** The mark of a visual class (Visual Guide §14.3). Always beside its name, which carries the meaning. */
export function VisualClassMark({ of, size = 10 }: { of: VisualClass; size?: number }) {
  return <svg aria-hidden="true" width={size} height={size} viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth="1.5" className="shrink-0">{marks[of]}</svg>;
}
