import { act, renderHook } from "@testing-library/react";
import { expect, it } from "vitest";
import { stubReducedMotion } from "../../test/reducedMotion";
import { usePrefersReducedMotion } from "./reducedMotion";

it("is false when the browser cannot report the preference", () => {
  expect(renderHook(usePrefersReducedMotion).result.current).toBe(false); // jsdom has no matchMedia
});

it("follows the preference live, and stops listening when unmounted", () => {
  const motion = stubReducedMotion(true);
  const { result, unmount } = renderHook(usePrefersReducedMotion);

  expect(result.current).toBe(true);
  expect(motion.matchMedia).toHaveBeenCalledWith("(prefers-reduced-motion: reduce)");
  act(() => motion.set(false));
  expect(result.current).toBe(false);
  act(() => motion.set(true));
  expect(result.current).toBe(true);
  expect(motion.listenerCount()).toBe(1);

  unmount();
  expect(motion.listenerCount()).toBe(0);
});
