import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider } from "react-router";
import { beforeEach, expect, it } from "vitest";
import { routes } from "../app/router";
import type { CategoriesDto } from "../features/categories/types";
import type { TopicSearchItem, TopicSearchPage } from "../features/search/types";
import { shouldRetry } from "../lib/queryClient";
import { server } from "../test/msw/server";
import { makeItem, problemResponse } from "../test/searchFixtures";

// Synthetic test fixtures, not the approved collections or real topics.
const TOPICS_URL = "*/api/v1/topics";
const categories: CategoriesDto = {
  items: [
    { slug: "syn-first", name: "Synthetic First", publishedTopicCount: 45 },
    { slug: "syn-single", name: "Synthetic Single", publishedTopicCount: 1 },
    { slug: "syn-empty", name: "Synthetic Empty", publishedTopicCount: 0 },
  ],
};

function pageOf(items: TopicSearchItem[], page = 0, totalItems = items.length): TopicSearchPage {
  return { items, page, size: 20, totalItems, totalPages: Math.ceil(totalItems / 20) };
}

const worlds = (prefix: string, count: number) => Array.from({ length: count }, (_, i) =>
  makeItem({ slug: `${prefix.toLowerCase()}-${i + 1}`, name: `${prefix} ${i + 1}` }));

let requests: URL[];
beforeEach(() => {
  requests = [];
  server.use(http.get("*/api/v1/categories", () => HttpResponse.json(categories)));
});

/** Replies with `respond(url)` for every topic list request, after `delayMs`, recording each request. */
function topics(respond: (url: URL) => Response | TopicSearchPage, delayMs = 0) {
  server.use(http.get(TOPICS_URL, async ({ request }) => {
    const url = new URL(request.url);
    requests.push(url);
    if (delayMs) await delay(delayMs);
    const reply = respond(url);
    return reply instanceof Response ? reply : HttpResponse.json(reply);
  }));
}

function open(path: string) {
  const router = createMemoryRouter(routes, { initialEntries: [path] });
  const client = new QueryClient({ defaultOptions: { queries: { retry: shouldRetry, retryDelay: 0 } } });
  render(<QueryClientProvider client={client}><RouterProvider router={router} /></QueryClientProvider>);
  return Object.assign(userEvent.setup(), { router });
}

const params = (url: URL) => Object.fromEntries(url.searchParams);
// The search box in the navigation has its own live region, so statuses are looked for in <main> only.
const mainStatus = () => within(screen.getByRole("main")).getByRole("status");
const cardNames = () => within(screen.getByRole("list", { name: "Topics" }))
  .getAllByRole("heading", { level: 2 }).map(heading => heading.textContent);

it("lists all published topics, asking for the first page of 20 with no collection", async () => {
  topics(() => pageOf(worlds("Synthetic", 2)));
  open("/explore");

  const heading = screen.getByRole("heading", { level: 1, name: "Explore" });
  expect(heading).toHaveFocus();
  expect(await screen.findByRole("link", { name: "Synthetic 1" })).toBeVisible();
  expect(cardNames()).toEqual(["Synthetic 1", "Synthetic 2"]);
  expect(screen.getByText("All published topics")).toBeVisible();
  expect(document.title).toBe("Explore — Exoverse");
  expect(requests.map(params)).toEqual([{ page: "0", size: "20" }]);
  expect(screen.queryByRole("navigation", { name: "Pagination" })).not.toBeInTheDocument();
});

it("shows each topic's link, collection and hook, with its evidence label and research status as separate facts", async () => {
  topics(() => pageOf([
    makeItem({ slug: "syn-probed", name: "Synthetic Probed", category: { slug: "syn-first", name: "Synthetic First" },
      hook: "A synthetic hook.", evidenceLabel: "HYPOTHESIS", researchStatus: "UNDER_INVESTIGATION" }),
    makeItem({ slug: "syn-settled", name: "Synthetic Settled", hook: null, evidenceLabel: "OBSERVED", researchStatus: "NONE" }),
  ]));
  open("/explore");

  const [probed, settled] = within(await screen.findByRole("list", { name: "Topics" })).getAllByRole("listitem");
  expect(within(probed!).getByRole("link", { name: "Synthetic Probed" })).toHaveAttribute("href", "/topic/syn-probed");
  expect(probed).toHaveTextContent("Synthetic First");
  expect(probed).toHaveTextContent("A synthetic hook.");
  expect(within(probed!).getByText("Hypothesis").parentElement).toHaveTextContent("Evidence: Hypothesis");
  expect(within(probed!).getByText("Under investigation")).toBeVisible();
  expect(within(settled!).getByText("Observed").parentElement).toHaveTextContent("Evidence: Observed");
  expect(within(settled!).queryByText("Under investigation")).not.toBeInTheDocument();
});

it("offers All and each collection that has published topics as filters, marking the current one", async () => {
  topics(() => pageOf(worlds("First", 2), 0, 2));
  open("/explore?category=syn-first");

  const filters = screen.getByRole("navigation", { name: "Collections" });
  expect(within(filters).getByRole("link", { name: "All" })).toHaveAttribute("href", "/explore");
  expect(within(filters).getByRole("link", { name: "All" })).not.toHaveAttribute("aria-current");
  const first = await within(filters).findByRole("link", { name: "Synthetic First" });
  expect(first).toHaveAttribute("href", "/explore?category=syn-first");
  expect(first).toHaveAttribute("aria-current", "true");
  expect(within(filters).getByRole("link", { name: "Synthetic Single" })).toHaveAttribute("href", "/explore?category=syn-single");
  expect(within(filters).queryByRole("link", { name: "Synthetic Empty" })).not.toBeInTheDocument();

  expect(await screen.findByText("Collection: Synthetic First")).toBeVisible();
  expect(document.title).toBe("Synthetic First — Explore — Exoverse");
  expect(requests.map(params)).toEqual([{ category: "syn-first", page: "0", size: "20" }]);
});

it("loads another collection when its filter is chosen, never showing the previous collection's topics", async () => {
  topics(url => url.searchParams.get("category") === "syn-single" ? pageOf(worlds("Single", 1)) : pageOf(worlds("All", 2)), 30);
  const user = open("/explore");
  await screen.findByRole("link", { name: "All 1" });

  await user.click(await screen.findByRole("link", { name: "Synthetic Single" }));

  expect(mainStatus()).toHaveTextContent("Loading topics…");
  expect(screen.queryByRole("link", { name: "All 1" })).not.toBeInTheDocument();
  expect(await screen.findByRole("link", { name: "Single 1" })).toBeVisible();
  expect(screen.getByRole("heading", { level: 1, name: "Explore" })).toHaveFocus();
  expect(requests.map(params).at(-1)).toEqual({ category: "syn-single", page: "0", size: "20" });
});

it("pages with Previous and Next links, keeping the current page on screen while the next one loads", async () => {
  topics(url => {
    const page = Number(url.searchParams.get("page"));
    return pageOf(worlds(`Page${page + 1}`, page === 2 ? 5 : 20), page, 45);
  }, 30);
  const user = open("/explore");
  await screen.findByRole("link", { name: "Page1 1" });

  let pagination = screen.getByRole("navigation", { name: "Pagination" });
  expect(pagination).toHaveTextContent("Page 1 of 3");
  expect(within(pagination).queryByRole("link", { name: "Previous page" })).not.toBeInTheDocument();
  await user.click(within(pagination).getByRole("link", { name: "Next page" }));

  // The first page stays visible, marked busy, until the second arrives.
  expect(screen.getByRole("list", { name: "Topics", busy: true })).toHaveTextContent("Page1 1");
  expect(mainStatus()).toHaveTextContent("Loading page 2…");
  expect(await screen.findByRole("link", { name: "Page2 1" })).toBeVisible();
  expect(requests.map(params).at(-1)).toEqual({ page: "1", size: "20" });

  pagination = screen.getByRole("navigation", { name: "Pagination" });
  expect(pagination).toHaveTextContent("Page 2 of 3");
  expect(within(pagination).getByRole("link", { name: "Previous page" })).toHaveAttribute("href", "/explore");
  expect(within(pagination).getByRole("link", { name: "Next page" })).toHaveAttribute("href", "/explore?page=3");
  expect(screen.getByRole("heading", { level: 1, name: "Explore" })).toHaveFocus();
});

it("keeps the collection in the page links and has no Next link on the last page", async () => {
  topics(() => pageOf(worlds("Last", 5), 2, 45));
  open("/explore?category=syn-first&page=3");

  const pagination = await screen.findByRole("navigation", { name: "Pagination" });
  expect(pagination).toHaveTextContent("Page 3 of 3");
  expect(within(pagination).getByRole("link", { name: "Previous page" })).toHaveAttribute("href", "/explore?category=syn-first&page=2");
  expect(within(pagination).queryByRole("link", { name: "Next page" })).not.toBeInTheDocument();
  expect(requests.map(params)).toEqual([{ category: "syn-first", page: "2", size: "20" }]);
});

it("announces loading, then shows an error with a working retry", async () => {
  let failing = true;
  topics(() => failing ? problemResponse(503, "about:blank", "Service Unavailable") : pageOf(worlds("Retried", 1)));
  const user = open("/explore");

  expect(mainStatus()).toHaveTextContent("Loading topics…");
  const alert = await screen.findByRole("alert");
  expect(alert).toHaveTextContent("The topics couldn’t be loaded.");
  failing = false;
  await user.click(within(alert).getByRole("button", { name: "Try again" }));
  expect(await screen.findByRole("link", { name: "Retried 1" })).toBeVisible();
  expect(screen.queryByRole("alert")).not.toBeInTheDocument();
});

it("says so when no topic is published yet", async () => {
  topics(() => pageOf([]));
  open("/explore");
  expect(await screen.findByText("No topics are published yet.")).toBeVisible();
});

it("says so when a known collection has no published topics yet", async () => {
  topics(() => pageOf([]));
  open("/explore?category=syn-empty");
  expect(await screen.findByText("No published topics in this collection yet.")).toBeVisible();
  expect(screen.queryByRole("navigation", { name: "Pagination" })).not.toBeInTheDocument();
});

it("shows Collection not found for an unknown collection, with no filter marked current", async () => {
  topics(() => problemResponse(404, "urn:exoverse:error:category-not-found", "Category Not Found"));
  open("/explore?category=syn-missing");

  expect(await screen.findByRole("heading", { level: 2, name: "Collection not found" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Browse all topics" })).toHaveAttribute("href", "/explore");
  expect(document.title).toBe("Collection not found — Exoverse");
  const filters = screen.getByRole("navigation", { name: "Collections" });
  expect(within(filters).getByRole("link", { name: "All" })).not.toHaveAttribute("aria-current");
  expect(requests).toHaveLength(1);
});

it("makes no request for a malformed collection or page in the URL", async () => {
  topics(() => pageOf([]));
  open("/explore?category=Not_A_Slug");
  expect(screen.getByRole("heading", { level: 2, name: "Collection not found" })).toBeVisible();
  await screen.findByRole("link", { name: "Synthetic First" });
  expect(requests).toHaveLength(0);
});

it("shows Page not found for a malformed page number, linking to the first page", async () => {
  topics(() => pageOf([]));
  open("/explore?category=syn-first&page=abc");
  expect(screen.getByRole("heading", { level: 2, name: "Page not found" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Go to the first page" })).toHaveAttribute("href", "/explore?category=syn-first");
  await screen.findByRole("link", { name: "Synthetic First" });
  expect(requests).toHaveLength(0);
});

it("shows Page not found for a page past the end", async () => {
  topics(() => pageOf([], 8, 3));
  open("/explore?page=9");
  expect(await screen.findByRole("heading", { level: 2, name: "Page not found" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Go to the first page" })).toHaveAttribute("href", "/explore");
  expect(document.title).toBe("Page not found — Explore — Exoverse");
});

it("still lists topics when the collections cannot be loaded, offering a retry for the filters", async () => {
  server.use(http.get("*/api/v1/categories", () => problemResponse(503, "about:blank", "Service Unavailable")));
  topics(() => pageOf(worlds("Synthetic", 1)));
  open("/explore");

  expect(await screen.findByRole("link", { name: "Synthetic 1" })).toBeVisible();
  const filters = screen.getByRole("navigation", { name: "Collections" });
  expect(await within(filters).findByRole("alert")).toHaveTextContent("The collections couldn’t be loaded.");
  expect(within(filters).getByRole("link", { name: "All" })).toHaveAttribute("aria-current", "true");
});
