import { useLayoutEffect, useRef } from "react";
import { useLocation } from "react-router";

/**
 * Moves focus to a page's heading when the page appears, on every navigation, also to the address already
 * shown, and whenever `content` changes, so keyboard and screen-reader users start from the new content. It never scrolls: the app shell's <ScrollRestoration />
 * decides the position, and focusing with a scroll would undo the one it restores on Back.
 */
export function useFocusedHeading(content: string) {
  const { key } = useLocation();
  const heading = useRef<HTMLHeadingElement>(null);
  // Before other effects, so that a part of the page with a better claim to the focus can still take it.
  useLayoutEffect(() => { heading.current?.focus({ preventScroll: true }); }, [content, key]);
  return heading;
}
