import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider } from "react-router";
import { expect, it } from "vitest";
import { routes } from "../app/router";
import { publishedTopicsLabel } from "../features/categories/format";
import type { CategoriesDto } from "../features/categories/types";
import { shouldRetry } from "../lib/queryClient";
import { server } from "../test/msw/server";
import { problemResponse } from "../test/searchFixtures";

// Synthetic test fixtures, not the approved collections.
const categoriesUrl = "*/api/v1/categories";
const categories: CategoriesDto = {
  items: [
    { slug: "syn-first", name: "Synthetic First", publishedTopicCount: 2 },
    { slug: "syn-single", name: "Synthetic Single", publishedTopicCount: 1 },
    { slug: "syn-empty", name: "Synthetic Empty", publishedTopicCount: 0 },
  ],
};

function open(path = "/") {
  const router = createMemoryRouter(routes, { initialEntries: [path] });
  const client = new QueryClient({ defaultOptions: { queries: { retry: shouldRetry, retryDelay: 0 } } });
  render(<QueryClientProvider client={client}><RouterProvider router={router} /></QueryClientProvider>);
  return Object.assign(userEvent.setup(), { router });
}

it("shows the static placeholder hero with the title, tagline and a link to the Explore section", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  open();
  expect(screen.getByRole("heading", { name: "Exoverse", level: 1 })).toBeVisible();
  expect(screen.getByText("Worlds beyond our own")).toBeVisible();
  expect(screen.getByRole("link", { name: "Explore the collections" })).toHaveAttribute("href", "/#explore");
  expect(document.title).toBe("Exoverse — Worlds beyond our own");
  // The neutral stand-in for the M7 artwork is decoration only: it says nothing and is skipped by screen readers.
  expect(screen.getByRole("region", { name: "Exoverse" }).querySelector("svg")).toHaveAttribute("aria-hidden", "true");
  await screen.findByText("Synthetic First");
});

it("lists the collections in the server's order with their published-topic counts", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  open();
  const section = screen.getByRole("region", { name: "Explore" });
  const cards = await within(section).findAllByRole("listitem");
  expect(cards.map(card => within(card).getByRole("heading", { level: 3 }).textContent))
    .toEqual(["Synthetic First", "Synthetic Single", "Synthetic Empty"]);
  expect(cards[0]).toHaveTextContent("2 published topics");
  expect(cards[1]).toHaveTextContent("1 published topic");
  expect(cards[2]).toHaveTextContent("No published topics yet");
});

it("links each collection with published topics to its Explore page, and an empty one nowhere", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  open();
  const section = screen.getByRole("region", { name: "Explore" });
  const cards = await within(section).findAllByRole("listitem");
  expect(within(cards[0]!).getByRole("link", { name: "Synthetic First" })).toHaveAttribute("href", "/explore?category=syn-first");
  expect(within(cards[1]!).getByRole("link", { name: "Synthetic Single" })).toHaveAttribute("href", "/explore?category=syn-single");
  expect(within(cards[2]!).queryByRole("link")).not.toBeInTheDocument();
  expect(within(cards[2]!).getByRole("heading", { level: 3, name: "Synthetic Empty" })).toBeVisible();
});

it("words the count for zero, one and many topics", () => {
  expect(publishedTopicsLabel(0)).toBe("No published topics yet");
  expect(publishedTopicsLabel(1)).toBe("1 published topic");
  expect(publishedTopicsLabel(7)).toBe("7 published topics");
});

it("announces loading while the collections are on their way", async () => {
  server.use(http.get(categoriesUrl, async () => {
    await delay(50);
    return HttpResponse.json(categories);
  }));
  open();
  const section = screen.getByRole("region", { name: "Explore" });
  expect(within(section).getByRole("status")).toHaveTextContent("Loading collections…");
  // Skeleton cards hold the list's place (Blueprint v0.3 section 8); only the text above is announced.
  expect(within(section).queryByRole("list")).not.toBeInTheDocument();
  expect(within(section).getByRole("list", { hidden: true })).toHaveAttribute("aria-hidden", "true");
  expect(await within(section).findByText("Synthetic First")).toBeVisible();
  expect(within(section).queryByRole("status")).not.toBeInTheDocument();
});

it("shows an error with a working retry when the collections cannot be loaded", async () => {
  let failing = true;
  server.use(http.get(categoriesUrl, () => failing
    ? problemResponse(503, "about:blank", "Service Unavailable")
    : HttpResponse.json(categories)));
  const user = open();
  const alert = await screen.findByRole("alert");
  expect(alert).toHaveTextContent("The collections couldn’t be loaded.");
  failing = false;
  await user.click(within(alert).getByRole("button", { name: "Try again" }));
  expect(await screen.findByText("Synthetic First")).toBeVisible();
  expect(screen.queryByRole("alert")).not.toBeInTheDocument();
});

it("says so when no collection exists yet", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json({ items: [] })));
  open();
  expect(await screen.findByText("No collections are published yet.")).toBeVisible();
  expect(screen.queryByRole("listitem")).not.toBeInTheDocument();
});

it("moves focus to the Explore section when the hero link is followed", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  const user = open();
  await user.click(screen.getByRole("link", { name: "Explore the collections" }));
  expect(screen.getByRole("heading", { name: "Explore", level: 2 })).toHaveFocus();
});

it("offers Explore in the primary navigation, leading to the Explore page", async () => {
  server.use(
    http.get(categoriesUrl, () => HttpResponse.json(categories)),
    http.get("*/api/v1/topics", () => HttpResponse.json({ items: [], page: 0, size: 20, totalItems: 0, totalPages: 0 })),
  );
  const user = open();
  const nav = screen.getByRole("navigation", { name: "Primary" });
  const explore = within(nav).getByRole("link", { name: "Explore" });
  expect(explore).toHaveAttribute("href", "/explore");
  await user.click(explore);
  expect(screen.getByRole("heading", { name: "Explore", level: 1 })).toHaveFocus();
});
