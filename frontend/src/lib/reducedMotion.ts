import { useSyncExternalStore } from "react";

const QUERY = "(prefers-reduced-motion: reduce)";

// matchMedia is missing in very old browsers (and in jsdom); treat that as no preference.
const mediaQuery = () => typeof window.matchMedia === "function" ? window.matchMedia(QUERY) : null;

function subscribe(onChange: () => void) {
  const query = mediaQuery();
  query?.addEventListener("change", onChange);
  return () => query?.removeEventListener("change", onChange);
}

/**
 * The preference at this moment. Event handlers use this rather than the last rendered value: the browser
 * reports a changed setting a frame later, so a click in between would otherwise act on the old one.
 */
export const prefersReducedMotion = (): boolean => mediaQuery()?.matches ?? false;

/**
 * True while the visitor's system asks for reduced motion. It follows changes live: React re-renders
 * when the setting changes, and the listener is removed when the component unmounts.
 */
export function usePrefersReducedMotion(): boolean {
  return useSyncExternalStore(subscribe, prefersReducedMotion, () => false);
}
