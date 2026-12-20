import { onTestFinished, vi } from "vitest";

/**
 * For the current test only, replaces window.matchMedia (which jsdom lacks) with a reduced-motion
 * preference the test can change. set() notifies listeners as a browser does when the setting changes;
 * wrap it in act().
 */
export function stubReducedMotion(initial: boolean) {
  let matches = initial;
  const listeners = new Set<() => void>();
  const query = {
    get matches() { return matches; },
    addEventListener: (_type: "change", listener: () => void) => listeners.add(listener),
    removeEventListener: (_type: "change", listener: () => void) => listeners.delete(listener),
  };
  const matchMedia = vi.fn<(mediaQuery: string) => typeof query>(() => query);
  vi.stubGlobal("matchMedia", matchMedia);
  onTestFinished(() => void vi.unstubAllGlobals());
  return {
    matchMedia,
    /** notify: false changes the setting before the browser has reported it, as happens within a frame. */
    set(value: boolean, { notify = true } = {}) {
      matches = value;
      if (notify) listeners.forEach(listener => listener());
    },
    listenerCount: () => listeners.size,
  };
}
