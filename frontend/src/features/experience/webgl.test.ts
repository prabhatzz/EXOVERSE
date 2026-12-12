import { afterEach, expect, it, vi } from "vitest";
import { hasWebGL2 } from "./webgl";

afterEach(() => vi.restoreAllMocks());

const mockContext = (impl: () => unknown) =>
  vi.spyOn(HTMLCanvasElement.prototype, "getContext").mockImplementation(impl as never);

it("is true when a WebGL 2 context can be created, and releases the probe context", () => {
  const loseContext = vi.fn();
  const getContext = mockContext(() => ({ getExtension: (name: string) => name === "WEBGL_lose_context" ? { loseContext } : null }));

  expect(hasWebGL2()).toBe(true);
  expect(getContext).toHaveBeenCalledWith("webgl2");
  expect(loseContext).toHaveBeenCalledOnce();
});

it("is false when the browser returns no WebGL 2 context", () => {
  mockContext(() => null);
  expect(hasWebGL2()).toBe(false);
});

it("is false when creating the context throws", () => {
  mockContext(() => { throw new Error("synthetic GPU failure"); });
  expect(hasWebGL2()).toBe(false);
});
