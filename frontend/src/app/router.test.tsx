import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { act, render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider, type RouteObject } from "react-router";
import { expect, it, onTestFinished, vi } from "vitest";
import { server } from "../test/msw/server";
import { buildRoutes, routes } from "./router";

function open(dev: boolean, path: string, appRoutes: RouteObject[] = buildRoutes(dev)) {
  const router = createMemoryRouter(appRoutes, { initialEntries: [path] });
  render(<QueryClientProvider client={new QueryClient()}><RouterProvider router={router} /></QueryClientProvider>);
  return router;
}

/** The pages sit in a pathless layout route under the app shell, which carries the error page. */
const pageRoutes = (appRoutes: RouteObject[]) => appRoutes[0]!.children![0]!.children!;
const paths = (dev: boolean) => pageRoutes(buildRoutes(dev)).map(route => route.path ?? "(index)");

/** Spies on the scrolling methods (no-ops in the test setup, as jsdom does not scroll), restored after the test. */
function spyOnScrolling() {
  const scrollTo = vi.spyOn(window, "scrollTo");
  const scrollIntoView = vi.spyOn(Element.prototype, "scrollIntoView");
  onTestFinished(() => {
    scrollTo.mockRestore();
    scrollIntoView.mockRestore();
  });
  return { scrollTo, scrollIntoView };
}

it("adds the demo route in development only, leaving every other route as it was", () => {
  expect(paths(false)).toEqual(["(index)", "explore", "topic/:slug", "*"]);
  expect(paths(true)).toEqual(["(index)", "explore", "topic/:slug", "dev/planet-viewer-demo", "*"]);
});

it("serves the demo page in development", async () => {
  open(true, "/dev/planet-viewer-demo");
  expect(await screen.findByRole("heading", { name: "Planet Viewer — Interactive Demo" })).toBeVisible();
});

it("treats the demo URL as an unknown page in production", () => {
  open(false, "/dev/planet-viewer-demo");
  expect(screen.getByRole("heading", { name: "Page not found" })).toBeVisible();
  expect(document.title).toBe("Page not found — Exoverse");
  expect(screen.queryByText(/Interactive Demo/)).not.toBeInTheDocument();
});

it("exports the application routes for the current environment (tests run in development mode)", () => {
  expect(routes).toHaveLength(1);
  expect(import.meta.env.DEV).toBe(true);
});

it("does not link to the demo from the home page or the navigation", async () => {
  open(true, "/");
  expect(await screen.findByRole("heading", { name: "Worlds beyond our own.", level: 1 })).toBeVisible();
  expect(screen.queryByRole("link", { name: /demo/i })).not.toBeInTheDocument();
});

it("titles an unknown page and links back to the home page", () => {
  open(false, "/no-such-page");
  expect(screen.getByRole("heading", { level: 1, name: "Page not found" })).toHaveFocus();
  expect(within(screen.getByRole("main")).getByRole("link", { name: "Explore all topics" })).toHaveAttribute("href", "/explore");
  expect(document.title).toBe("Page not found — Exoverse");
  expect(screen.getByRole("link", { name: "Back to the home page" })).toHaveAttribute("href", "/");
});

it("shows a page that fails to render as an error inside the shell, without the error, and recovers on navigation", async () => {
  const consoleError = vi.spyOn(console, "error").mockImplementation(() => {}); // React reports the caught error
  onTestFinished(() => consoleError.mockRestore());
  function Broken(): never {
    throw new Error("Synthetic secret failure detail");
  }
  const appRoutes = buildRoutes(false);
  pageRoutes(appRoutes).unshift({ path: "broken", element: <Broken /> });
  const router = open(false, "/broken", appRoutes);

  expect(screen.getByRole("heading", { level: 1, name: "Something went wrong" })).toHaveFocus();
  expect(document.title).toBe("Something went wrong — Exoverse");
  expect(screen.getByRole("link", { name: "Back to home" })).toHaveAttribute("href", "/");
  expect(screen.queryByText(/Synthetic secret failure detail/)).not.toBeInTheDocument();
  expect(screen.queryByText(/Unexpected Application Error/)).not.toBeInTheDocument();
  // The shell is still there: the error page sits in <main>, under the skip link and the navigation.
  expect(within(screen.getByRole("main")).getByRole("heading", { name: "Something went wrong" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Skip to main content" })).toHaveAttribute("href", "#main");
  expect(within(screen.getByRole("navigation", { name: "Primary" })).getByRole("link", { name: "Explore" })).toBeVisible();

  await act(() => router.navigate("/no-such-page"));
  expect(screen.getByRole("heading", { name: "Page not found" })).toBeVisible();
  expect(screen.queryByRole("heading", { name: "Something went wrong" })).not.toBeInTheDocument();
});

it("starts a newly visited page at the top and restores the position on going back", async () => {
  const { scrollTo } = spyOnScrolling();
  const router = open(false, "/first-page");
  const scrollY = Object.getOwnPropertyDescriptor(window, "scrollY");
  Object.defineProperty(window, "scrollY", { configurable: true, value: 480 }); // jsdom never scrolls by itself
  onTestFinished(() => {
    if (scrollY) Object.defineProperty(window, "scrollY", scrollY);
    else Reflect.deleteProperty(window, "scrollY");
  });
  scrollTo.mockClear();

  await act(() => router.navigate("/second-page"));
  expect(scrollTo).toHaveBeenCalledExactlyOnceWith(0, 0);

  scrollTo.mockClear();
  await act(() => router.navigate(-1));
  expect(router.state.location.pathname).toBe("/first-page");
  expect(scrollTo).toHaveBeenCalledExactlyOnceWith(0, 480);
});

it("scrolls to the Premise, not the top, when the home page's hero link is followed, and still focuses it", async () => {
  server.use(http.get("*/api/v1/categories", () => HttpResponse.json({ items: [] })));
  const { scrollTo, scrollIntoView } = spyOnScrolling();
  open(false, "/");
  scrollTo.mockClear();

  await userEvent.setup().click(screen.getByRole("link", { name: "Explore the unknown" }));
  expect(scrollIntoView.mock.contexts).toEqual([document.getElementById("premise")]);
  expect(scrollTo).not.toHaveBeenCalled();
  expect(screen.getByRole("heading", { level: 2, name: "Premise" })).toHaveFocus();
});
