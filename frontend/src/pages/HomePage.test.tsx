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

it("opens with the title, both ways in, and a drawing that is labelled as an artist's impression", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  open();
  expect(screen.getByRole("heading", { name: "Worlds beyond our own.", level: 1 })).toBeVisible();
  const hero = screen.getByRole("region", { name: "Worlds beyond our own." });
  expect(within(hero).getByRole("link", { name: "Start exploring" })).toHaveAttribute("href", "/explore");
  expect(within(hero).getByRole("link", { name: "Explore the unknown" })).toHaveAttribute("href", "/#premise");
  expect(within(hero).getByText("Artist’s impression")).toBeVisible();
  expect(document.title).toBe("Exoverse — Worlds beyond our own");
  for (const drawing of hero.querySelectorAll("svg")) expect(drawing).toHaveAttribute("aria-hidden", "true");
  await screen.findByText("Synthetic First");
});

it("counts the topics and collections from the server, and claims no count it does not have", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  open();
  const premise = screen.getByRole("region", { name: "Premise" });
  expect(premise).not.toHaveTextContent(/\d (topics|collections)/);
  expect(await within(premise).findByText("Counted from Exoverse’s own database")).toBeVisible();
  expect(premise).toHaveTextContent("3 topics");
  expect(premise).toHaveTextContent("3 collections");
  expect(premise).not.toHaveTextContent(/measurements|sources/);
});

it("explains the four visual classes, with Hypothetical as a qualifier and not a fifth class", () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  open();
  const legend = screen.getByRole("region", { name: "How to read what you see" });
  expect(within(legend).getAllByRole("term").map(term => term.textContent))
    .toEqual(["Observed image", "Scientific visualization", "Illustrative visualization", "Artist’s impression"]);
  expect(legend).toHaveTextContent("It never replaces the class.");
});

it("searches the atlas from the home page, showing the results on the Explore page", async () => {
  server.use(
    http.get(categoriesUrl, () => HttpResponse.json(categories)),
    http.get("*/api/v1/topics/search", () => HttpResponse.json({ items: [], page: 0, size: 20, totalItems: 0, totalPages: 0 })),
  );
  const user = open();
  await user.type(screen.getByRole("searchbox", { name: "Search the atlas" }), " red planet {Enter}");
  expect(user.router.state.location.pathname + user.router.state.location.search).toBe("/explore?q=red+planet");
});

it("lists the collections in the server's order with their published-topic counts", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  open();
  const section = screen.getByRole("region", { name: "The index" });
  const cards = within(await within(section).findByRole("list", { name: "Collections" })).getAllByRole("listitem");
  expect(cards.map(card => within(card).getByRole("heading", { level: 3 }).textContent))
    .toEqual(["Synthetic First", "Synthetic Single", "Synthetic Empty"]);
  expect(cards[0]).toHaveTextContent("2 published topics");
  expect(cards[1]).toHaveTextContent("1 published topic");
  expect(cards[2]).toHaveTextContent("No published topics yet");
});

it("links each collection with published topics to its Explore page, and an empty one nowhere", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  open();
  const section = screen.getByRole("region", { name: "The index" });
  const cards = within(await within(section).findByRole("list", { name: "Collections" })).getAllByRole("listitem");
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
  const section = screen.getByRole("region", { name: "The index" });
  expect(within(section).getByRole("status")).toHaveTextContent("Loading collections…");
  // Skeleton cards hold the list's place (Blueprint v0.3 section 8); only the text above is announced.
  expect(within(section).queryByRole("list", { name: "Collections" })).not.toBeInTheDocument();
  expect(section.querySelector("ul[aria-hidden='true']")).toBeInTheDocument();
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
  expect(screen.queryByRole("list", { name: "Collections" })).not.toBeInTheDocument();
});

it("moves focus to the Premise when the hero link is followed", async () => {
  server.use(http.get(categoriesUrl, () => HttpResponse.json(categories)));
  const user = open();
  await user.click(screen.getByRole("link", { name: "Explore the unknown" }));
  expect(screen.getByRole("heading", { name: "Premise", level: 2 })).toHaveFocus();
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
  expect(screen.getByRole("heading", { name: "Explore the universe.", level: 1 })).toHaveFocus();
});
