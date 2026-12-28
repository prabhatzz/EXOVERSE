import { useEffect, useRef } from "react";

/**
 * Moves focus to a page's heading when the page appears and whenever `key` changes, so keyboard and
 * screen-reader users start from the new content. It never scrolls: the app shell's <ScrollRestoration />
 * decides the position, and focusing with a scroll would undo the one it restores on Back.
 */
export function useFocusedHeading(key: string) {
  const heading = useRef<HTMLHeadingElement>(null);
  useEffect(() => { heading.current?.focus({ preventScroll: true }); }, [key]);
  return heading;
}
