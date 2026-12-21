import "@testing-library/jest-dom/vitest";
import { cleanup } from "@testing-library/react";
import { afterAll, afterEach, beforeAll } from "vitest";
import { server } from "./msw/server";

// jsdom does not scroll: it lacks scrollIntoView and reports "Not implemented" for scrollTo. The app shell's
// <ScrollRestoration /> calls them on every navigation, so they are no-ops here; tests spy on them.
window.scrollTo = () => {};
Element.prototype.scrollIntoView = () => {};

// MSW exists for automated tests only. It is never imported by application code.
beforeAll(() => server.listen({ onUnhandledFrame: "error" }));
afterEach(() => {
  cleanup();
  server.resetHandlers();
});
afterAll(() => server.close());
