import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider } from "react-router";
import { beforeEach, expect, it, onTestFinished, vi } from "vitest";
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

  const heading = screen.getByRole("heading", { level: 1, name: "Explore the universe." });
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

it("opens with a plate for every collection, in the server's order, linking those that have published topics", async () => {
  topics(() => pageOf(worlds("Synthetic", 1)));
  open("/explore");

  const plates = screen.getByRole("navigation", { name: "Collections" });
  expect(await within(plates).findByRole("link", { name: "Synthetic First, 45 published topics" })).toHaveAttribute("href", "/explore?category=syn-first");
  expect(within(plates).getAllByRole("heading").map(heading => heading.textContent))
    .toEqual(["Synthetic First, 45 published topics", "Synthetic Single, 1 published topic", "Synthetic Empty"]);
  expect(within(plates).getAllByRole("link")).toHaveLength(2);
  expect(within(plates).getByText("No published topics yet")).toBeVisible();
  expect(screen.getByText("Explore · 3 collections")).toBeVisible();
  await screen.findByRole("link", { name: "Synthetic 1" });
});

it("says that the collection drawings are illustrations, and gives them no visual class of its own", async () => {
  topics(() => pageOf([]));
  open("/explore");
  await screen.findByRole("link", { name: "Synthetic First, 45 published topics" });
  expect(screen.getByText(/The drawings are illustrations made for Exoverse\. They are not observations/)).toBeVisible();
  expect(within(screen.getByRole("navigation", { name: "Collections" })).queryByText(/observed|impression|visualization/i)).not.toBeInTheDocument();
});

it("replaces the plates with the filter row once anything is chosen", async () => {
  topics(() => pageOf(worlds("Synthetic", 1)));
  const user = open("/explore");
  await screen.findByRole("link", { name: "Synthetic First, 45 published topics" });
  expect(within(screen.getByRole("navigation", { name: "Collections" })).queryByRole("link", { name: "All" })).not.toBeInTheDocument();
  await user.click(screen.getByRole("link", { name: "Synthetic First, 45 published topics" }));
  expect(within(screen.getByRole("navigation", { name: "Collections" })).getByRole("link", { name: "All" })).toHaveAttribute("href", "/explore");
  expect(screen.queryByText("No published topics yet")).not.toBeInTheDocument();
});

it("offers All and each collection that has published topics as filters, marking the current one", async () => {
  topics(() => pageOf(worlds("First", 2), 0, 2));
  open("/explore?category=syn-first");

  const filters = screen.getByRole("navigation", { name: "Collections" });
  expect(within(filters).getByRole("link", { name: "All" })).toHaveAttribute("href", "/explore");
  expect(within(filters).getByRole("link", { name: "All" })).not.toHaveAttribute("aria-current");
  const first = await within(filters).findByRole("link", { name: "Synthetic First, 45 published topics" });
  expect(first).toHaveAttribute("href", "/explore?category=syn-first");
  expect(first).toHaveAttribute("aria-current", "true");
  const single = within(filters).getByRole("link", { name: "Synthetic Single, 1 published topic" });
  expect(single).toHaveAttribute("href", "/explore?category=syn-single");
  expect(single).not.toHaveAttribute("aria-current");
  expect(within(filters).queryByRole("link", { name: /Synthetic Empty/ })).not.toBeInTheDocument();

  expect(await screen.findByRole("heading", { level: 1, name: "Synthetic First" })).toHaveFocus();
  expect(screen.getByText("Collection 01")).toBeVisible();
  expect(document.title).toBe("Synthetic First — Explore — Exoverse");
  expect(requests.map(params)).toEqual([{ category: "syn-first", page: "0", size: "20" }]);
});

it("loads another collection when its filter is chosen, never showing the previous collection's topics", async () => {
  topics(url => url.searchParams.get("category") === "syn-single" ? pageOf(worlds("Single", 1)) : pageOf(worlds("All", 2)), 30);
  const user = open("/explore");
  await screen.findByRole("link", { name: "All 1" });

  await user.click(await screen.findByRole("link", { name: "Synthetic Single, 1 published topic" }));

  expect(mainStatus()).toHaveTextContent("Loading topics…");
  expect(screen.queryByRole("link", { name: "All 1" })).not.toBeInTheDocument();
  expect(await screen.findByRole("link", { name: "Single 1" })).toBeVisible();
  expect(screen.getByRole("heading", { level: 1, name: "Synthetic Single" })).toHaveFocus();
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
  expect(screen.getByRole("heading", { level: 1, name: "Explore the universe." })).toHaveFocus();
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

it("says how many topics the list has in all, not just on this page", async () => {
  topics(() => pageOf(worlds("Counted", 20), 0, 45));
  const user = open("/explore");
  expect(await screen.findByText("45 topics")).toBeVisible();

  topics(() => pageOf(worlds("Single", 1)));
  await user.router.navigate("/explore?category=syn-single");
  expect(await screen.findByText("1 topic")).toBeVisible();
});

it("moves focus to the heading without scrolling, so going Back keeps the restored position", async () => {
  topics(() => pageOf(worlds("Synthetic", 2)));
  const focus = vi.spyOn(HTMLElement.prototype, "focus");
  onTestFinished(() => focus.mockRestore());
  open("/explore");
  const heading = screen.getByRole("heading", { level: 1, name: "Explore the universe." });
  expect(heading).toHaveFocus();
  expect(focus.mock.calls[focus.mock.contexts.indexOf(heading)]).toEqual([{ preventScroll: true }]);
  await screen.findByRole("link", { name: "Synthetic 1" });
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

/** The API's answer for a well-formed collection slug that no collection has (Blueprint v0.3 section 7). */
function invalidParameter(field: string, message: string) {
  return HttpResponse.json(
    { type: "urn:exoverse:error:validation-failed", title: "Validation Failed", status: 400,
      detail: "One or more request parameters failed validation.", errors: [{ field, message }] },
    { status: 400, headers: { "Content-Type": "application/problem+json" } });
}

it("shows Collection not found for an unknown collection, with no filter marked current", async () => {
  topics(() => invalidParameter("category", "must be the slug of an existing collection"));
  open("/explore?category=syn-missing");

  expect(await screen.findByRole("heading", { level: 2, name: "Collection not found" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Browse all topics" })).toHaveAttribute("href", "/explore");
  expect(document.title).toBe("Collection not found — Exoverse");
  const filters = screen.getByRole("navigation", { name: "Collections" });
  expect(within(filters).getByRole("link", { name: "All" })).not.toHaveAttribute("aria-current");
  expect(requests).toHaveLength(1);
});

it("shows Collection not found for an unknown collection with an evidence label, without retrying", async () => {
  topics(() => invalidParameter("category", "must be the slug of an existing collection"));
  open("/explore?category=syn-missing&evidence=OBSERVED&page=2");

  expect(await screen.findByRole("heading", { level: 2, name: "Collection not found" })).toBeVisible();
  expect(screen.queryByRole("alert")).not.toBeInTheDocument();
  expect(requests.map(params)).toEqual([{ category: "syn-missing", evidence: "OBSERVED", page: "1", size: "20" }]);
});

it("treats a 400 about another parameter as a load error, not as a missing collection", async () => {
  topics(() => invalidParameter("evidence", "must be one of OBSERVED, ESTABLISHED, THEORETICAL, HYPOTHESIS, SPECULATIVE"));
  open("/explore?category=syn-first");

  expect(await screen.findByRole("alert")).toHaveTextContent("The topics couldn’t be loaded.");
  expect(screen.queryByRole("heading", { level: 2, name: "Collection not found" })).not.toBeInTheDocument();
});

it("makes no request for a malformed collection or page in the URL", async () => {
  topics(() => pageOf([]));
  open("/explore?category=Not_A_Slug");
  expect(screen.getByRole("heading", { level: 2, name: "Collection not found" })).toBeVisible();
  await screen.findByRole("link", { name: "Synthetic First, 45 published topics" });
  expect(requests).toHaveLength(0);
});

it("shows Page not found for a malformed page number, linking to the first page", async () => {
  topics(() => pageOf([]));
  open("/explore?category=syn-first&page=abc");
  expect(screen.getByRole("heading", { level: 2, name: "Page not found" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Go to the first page" })).toHaveAttribute("href", "/explore?category=syn-first");
  await screen.findByRole("link", { name: "Synthetic First, 45 published topics" });
  expect(requests).toHaveLength(0);
});

it("shows Page not found for a page past the end", async () => {
  topics(() => pageOf([], 8, 3));
  open("/explore?page=9");
  expect(await screen.findByRole("heading", { level: 2, name: "Page not found" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Go to the first page" })).toHaveAttribute("href", "/explore");
  expect(document.title).toBe("Page not found — Explore — Exoverse");
});

it("still lists topics when the plates cannot be loaded, offering a retry that brings them", async () => {
  server.use(http.get("*/api/v1/categories", () => problemResponse(503, "about:blank", "Service Unavailable")));
  topics(() => pageOf(worlds("Synthetic", 1)));
  const user = open("/explore");

  expect(await screen.findByRole("link", { name: "Synthetic 1" })).toBeVisible();
  const plates = screen.getByRole("navigation", { name: "Collections" });
  expect(await within(plates).findByRole("alert")).toHaveTextContent("The collections couldn’t be loaded.");
  server.use(http.get("*/api/v1/categories", () => HttpResponse.json(categories)));
  await user.click(within(plates).getByRole("button", { name: "Try again" }));
  expect(await screen.findByRole("link", { name: "Synthetic First, 45 published topics" })).toBeVisible();
  expect(screen.getByRole("heading", { level: 2, name: "All published topics" })).toBeVisible();
});

it("names a collection by its address when neither the collections nor its topics can be loaded", async () => {
  server.use(http.get("*/api/v1/categories", () => problemResponse(503, "about:blank", "Service Unavailable")));
  topics(() => problemResponse(503, "about:blank", "Service Unavailable"));
  open("/explore?category=syn-first");
  expect(await screen.findByRole("heading", { level: 1, name: "syn-first" })).toBeVisible();
});

it("still lists topics when the collections cannot be loaded, offering a retry for the filters", async () => {
  server.use(http.get("*/api/v1/categories", () => problemResponse(503, "about:blank", "Service Unavailable")));
  topics(() => pageOf(worlds("Synthetic", 1)));
  open("/explore?evidence=OBSERVED");

  expect(await screen.findByRole("link", { name: "Synthetic 1" })).toBeVisible();
  const filters = screen.getByRole("navigation", { name: "Collections" });
  expect(await within(filters).findByRole("alert")).toHaveTextContent("The collections couldn’t be loaded.");
  expect(within(filters).getByRole("link", { name: "All" })).toHaveAttribute("aria-current", "true");
  expect(within(filters).getAllByRole("link").map(link => link.textContent)).toEqual(["All"]);
});

// ---- the evidence filter ----------------------------------------------------------------------

const evidenceFilter = () => screen.getByRole("navigation", { name: "Evidence" });
const location = (router: { state: { location: { pathname: string; search: string } } }) =>
  router.state.location.pathname + router.state.location.search;

it("offers Any evidence and the five labels, strongest first, keeping the collection and dropping the page", async () => {
  topics(() => pageOf(worlds("First", 2), 1, 22));
  open("/explore?category=syn-first&page=2");

  const links = within(evidenceFilter()).getAllByRole("link");
  expect(links.map(link => link.textContent)).toEqual(
    ["Any evidence", "Observed", "Established", "Theoretical", "Hypothesis", "Speculative"]);
  expect(links.map(link => link.getAttribute("href"))).toEqual([
    "/explore?category=syn-first",
    "/explore?category=syn-first&evidence=OBSERVED",
    "/explore?category=syn-first&evidence=ESTABLISHED",
    "/explore?category=syn-first&evidence=THEORETICAL",
    "/explore?category=syn-first&evidence=HYPOTHESIS",
    "/explore?category=syn-first&evidence=SPECULATIVE",
  ]);
  expect(within(evidenceFilter()).getByRole("link", { name: "Any evidence" })).toHaveAttribute("aria-current", "true");
  await screen.findByRole("link", { name: "First 1" });
});

it("filters by the chosen label: the URL changes, the page resets, and the previous list is never shown", async () => {
  topics(url => url.searchParams.get("evidence") === "HYPOTHESIS"
    ? pageOf([makeItem({ slug: "syn-hyp", name: "Synthetic Hyp", evidenceLabel: "HYPOTHESIS" })])
    : pageOf(worlds("Any", 20), 1, 45), 30);
  const user = open("/explore?category=syn-first&page=2");
  await screen.findByRole("link", { name: "Any 1" });

  await user.click(within(evidenceFilter()).getByRole("link", { name: "Hypothesis" }));

  expect(location(user.router)).toBe("/explore?category=syn-first&evidence=HYPOTHESIS");
  expect(mainStatus()).toHaveTextContent("Loading topics…");
  expect(screen.queryByRole("link", { name: "Any 1" })).not.toBeInTheDocument();
  expect(await screen.findByRole("link", { name: "Synthetic Hyp" })).toBeVisible();
  expect(requests.map(params).at(-1)).toEqual({ category: "syn-first", evidence: "HYPOTHESIS", page: "0", size: "20" });
  expect(within(evidenceFilter()).getByRole("link", { name: "Hypothesis" })).toHaveAttribute("aria-current", "true");
  expect(within(evidenceFilter()).getByRole("link", { name: "Any evidence" })).not.toHaveAttribute("aria-current");
  expect(await screen.findByText("Evidence: Hypothesis")).toBeVisible();
  expect(document.title).toBe("Synthetic First · Hypothesis — Explore — Exoverse");
  expect(screen.getByRole("heading", { level: 1, name: "Synthetic First" })).toHaveFocus();

  // Back returns to the unfiltered second page.
  await user.router.navigate(-1);
  expect(await screen.findByRole("link", { name: "Any 1" })).toBeVisible();
  expect(location(user.router)).toBe("/explore?category=syn-first&page=2");
  expect(within(evidenceFilter()).getByRole("link", { name: "Any evidence" })).toHaveAttribute("aria-current", "true");
});

it("restores the evidence label and page from the URL, and keeps both in the pagination and collection links", async () => {
  topics(() => pageOf(worlds("Observed", 20).map(item => ({ ...item, evidenceLabel: "OBSERVED" as const })), 1, 45));
  open("/explore?evidence=OBSERVED&page=2");

  await screen.findByRole("link", { name: "Observed 1" });
  expect(requests.map(params)).toEqual([{ evidence: "OBSERVED", page: "1", size: "20" }]);
  expect(within(evidenceFilter()).getByRole("link", { name: "Observed" })).toHaveAttribute("aria-current", "true");
  expect(screen.getByText("All published topics · Evidence: Observed")).toBeVisible();
  expect(document.title).toBe("Observed — Explore — Exoverse");

  const pagination = screen.getByRole("navigation", { name: "Pagination" });
  expect(pagination).toHaveTextContent("Page 2 of 3");
  expect(within(pagination).getByRole("link", { name: "Previous page" })).toHaveAttribute("href", "/explore?evidence=OBSERVED");
  expect(within(pagination).getByRole("link", { name: "Next page" })).toHaveAttribute("href", "/explore?evidence=OBSERVED&page=3");

  const collections = screen.getByRole("navigation", { name: "Collections" });
  expect(within(collections).getByRole("link", { name: "All" })).toHaveAttribute("href", "/explore?evidence=OBSERVED");
  expect(await within(collections).findByRole("link", { name: "Synthetic Single" }))
    .toHaveAttribute("href", "/explore?category=syn-single&evidence=OBSERVED");
});

it("combines a collection with the evidence label when a collection is chosen", async () => {
  topics(url => pageOf([makeItem({ slug: `syn-${url.searchParams.get("category") ?? "all"}`,
    name: `Speculative in ${url.searchParams.get("category") ?? "all"}`, evidenceLabel: "SPECULATIVE" })]));
  const user = open("/explore?evidence=SPECULATIVE");
  await screen.findByRole("link", { name: "Speculative in all" });

  await user.click(await within(screen.getByRole("navigation", { name: "Collections" })).findByRole("link", { name: "Synthetic Single" }));

  expect(location(user.router)).toBe("/explore?category=syn-single&evidence=SPECULATIVE");
  expect(await screen.findByRole("link", { name: "Speculative in syn-single" })).toBeVisible();
  expect(requests.map(params).at(-1)).toEqual({ category: "syn-single", evidence: "SPECULATIVE", page: "0", size: "20" });
  expect(within(evidenceFilter()).getByRole("link", { name: "Speculative" })).toHaveAttribute("aria-current", "true");
});

it("clears the evidence label with Any evidence, keeping the collection and going back to the first page", async () => {
  topics(url => url.searchParams.has("evidence") ? pageOf(worlds("Filtered", 20), 1, 30) : pageOf(worlds("Everything", 2)));
  const user = open("/explore?category=syn-first&evidence=THEORETICAL&page=2");
  await screen.findByRole("link", { name: "Filtered 1" });

  await user.click(within(evidenceFilter()).getByRole("link", { name: "Any evidence" }));

  expect(location(user.router)).toBe("/explore?category=syn-first");
  expect(await screen.findByRole("link", { name: "Everything 1" })).toBeVisible();
  expect(requests.map(params).at(-1)).toEqual({ category: "syn-first", page: "0", size: "20" });
  expect(screen.getByRole("heading", { level: 1, name: "Synthetic First" })).toBeVisible();
  expect(screen.queryByText("Evidence: Theoretical")).not.toBeInTheDocument();
});

it("says so when no published topic has the chosen label, with or without a collection", async () => {
  topics(() => pageOf([]));
  open("/explore?evidence=SPECULATIVE");
  expect(await screen.findByText("No published topics are labelled Speculative yet.")).toBeVisible();
});

it("says so when no published topic in the collection has the chosen label", async () => {
  topics(() => pageOf([]));
  open("/explore?category=syn-first&evidence=ESTABLISHED");
  expect(await screen.findByText("No published topics in this collection are labelled Established yet.")).toBeVisible();
  expect(screen.queryByRole("navigation", { name: "Pagination" })).not.toBeInTheDocument();
});

it("shows an error with a retry that keeps the evidence label", async () => {
  let failing = true;
  topics(() => failing ? problemResponse(503, "about:blank", "Service Unavailable")
    : pageOf([makeItem({ slug: "syn-retried", name: "Synthetic Retried", evidenceLabel: "THEORETICAL" })]));
  const user = open("/explore?evidence=THEORETICAL");

  expect(mainStatus()).toHaveTextContent("Loading topics…");
  const alert = await screen.findByRole("alert");
  expect(alert).toHaveTextContent("The topics couldn’t be loaded.");
  failing = false;
  await user.click(within(alert).getByRole("button", { name: "Try again" }));
  expect(await screen.findByRole("link", { name: "Synthetic Retried" })).toBeVisible();
  expect(requests.map(params).every(p => p.evidence === "THEORETICAL")).toBe(true);
});

it("makes no request for an unknown evidence label and offers the way back with the collection kept", async () => {
  topics(() => pageOf([]));
  open("/explore?category=syn-first&evidence=observed&page=2");

  expect(screen.getByRole("heading", { level: 2, name: "Unknown evidence label" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Show topics with any evidence label" })).toHaveAttribute("href", "/explore?category=syn-first");
  expect(document.title).toBe("Unknown evidence label — Exoverse");
  for (const link of within(evidenceFilter()).getAllByRole("link")) expect(link).not.toHaveAttribute("aria-current");
  // An unknown label filters nothing, so the collections keep their counts.
  await screen.findByRole("link", { name: "Synthetic First, 45 published topics" });
  expect(requests).toHaveLength(0);
});

it("keeps the evidence label in the first-page link of Page not found", async () => {
  topics(() => pageOf([], 8, 3));
  open("/explore?evidence=HYPOTHESIS&page=9");
  expect(await screen.findByRole("heading", { level: 2, name: "Page not found" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Go to the first page" })).toHaveAttribute("href", "/explore?evidence=HYPOTHESIS");
});

// ---- the collection counts --------------------------------------------------------------------

const collectionFilter = () => screen.getByRole("navigation", { name: "Collections" });

it("shows each collection's published-topic count from the server, but none for All or an empty collection", async () => {
  topics(() => pageOf([]));
  open("/explore?category=syn-first");

  const first = await within(collectionFilter()).findByRole("link", { name: "Synthetic First, 45 published topics" });
  // The digit is what is seen; the spoken count comes from the screen-reader text instead.
  expect(within(first).getByText("45")).toHaveAttribute("aria-hidden", "true");
  expect(within(first).getByText(", 45 published topics")).toHaveClass("sr-only");
  const single = within(collectionFilter()).getByRole("link", { name: "Synthetic Single, 1 published topic" });
  expect(within(single).getByText("1")).toHaveAttribute("aria-hidden", "true");

  const all = within(collectionFilter()).getByRole("link", { name: "All" });
  expect(all).toHaveTextContent(/^All$/);
  expect(within(collectionFilter()).queryByRole("link", { name: /Synthetic Empty/ })).not.toBeInTheDocument();
  expect(within(collectionFilter()).queryByText("0")).not.toBeInTheDocument();
});

it("hides the counts while an evidence label is chosen, and shows them again for Any evidence", async () => {
  topics(() => pageOf([]));
  const user = open("/explore?evidence=OBSERVED");

  const first = await within(collectionFilter()).findByRole("link", { name: "Synthetic First" });
  expect(within(collectionFilter()).getByRole("link", { name: "Synthetic Single" })).toBeVisible();
  for (const link of within(collectionFilter()).getAllByRole("link")) expect(link.textContent).not.toMatch(/\d|published/);
  expect(first).toHaveTextContent(/^Synthetic First$/);

  await user.click(within(evidenceFilter()).getByRole("link", { name: "Any evidence" }));
  expect(await within(collectionFilter()).findByRole("link", { name: "Synthetic First, 45 published topics" })).toBeVisible();

  await user.click(within(evidenceFilter()).getByRole("link", { name: "Hypothesis" }));
  expect(await within(collectionFilter()).findByRole("link", { name: "Synthetic First" })).toBeVisible();
  expect(within(collectionFilter()).queryByText("45")).not.toBeInTheDocument();
});

it("shows no counts while the collections are loading", async () => {
  let release!: () => void;
  const loaded = new Promise<void>(resolve => { release = resolve; });
  server.use(http.get("*/api/v1/categories", async () => { await loaded; return HttpResponse.json(categories); }));
  topics(() => pageOf(worlds("Synthetic", 1)));
  open("/explore?category=syn-first");

  await screen.findByRole("link", { name: "Synthetic 1" });
  expect(within(collectionFilter()).getAllByRole("link").map(link => link.textContent)).toEqual(["All"]);
  expect(within(collectionFilter()).queryByText(/\d/)).not.toBeInTheDocument();

  release();
  expect(await within(collectionFilter()).findByRole("link", { name: "Synthetic First, 45 published topics" })).toBeVisible();
});

// ---- search -----------------------------------------------------------------------------------

let searches: URL[];
/** Replies with `respond(url)` for every search request, after `delayMs`, recording each request. */
function searchResults(respond: (url: URL) => Response | TopicSearchPage, delayMs = 0) {
  searches = [];
  server.use(http.get("*/api/v1/topics/search", async ({ request }) => {
    const url = new URL(request.url);
    searches.push(url);
    if (delayMs) await delay(delayMs);
    const reply = respond(url);
    return reply instanceof Response ? reply : HttpResponse.json(reply);
  }));
}

const searchButton = () => within(screen.getByRole("search", { name: "Explore" })).getByRole("button", { name: "Search" });
const searchBox = () => screen.getByRole("searchbox", { name: "Search all topics" });
/** Every link in both filters, as [name, href, aria-disabled]. */
const filterLinks = () => [collectionFilter(), evidenceFilter()].flatMap(nav => within(nav).getAllByRole("link"))
  .map(link => [link.textContent, link.getAttribute("href"), link.getAttribute("aria-disabled")]);

it("searches all topics with the trimmed terms in the URL, asking the search API for 20, with the filters off", async () => {
  topics(() => pageOf(worlds("Listed", 1)));
  searchResults(() => pageOf(worlds("Found", 2)));
  const user = open("/explore?category=syn-first&evidence=OBSERVED");
  await screen.findByRole("link", { name: "Listed 1" });
  expect(within(collectionFilter()).getByRole("link", { name: "Synthetic First" })).toHaveAttribute("aria-current", "true");

  await user.type(searchBox(), "  red planet  ");
  await user.click(searchButton());

  expect(location(user.router)).toBe("/explore?q=red+planet");
  expect(await screen.findByRole("link", { name: "Found 1" })).toBeVisible();
  expect(cardNames()).toEqual(["Found 1", "Found 2"]);
  expect(searches.map(params)).toEqual([{ q: "red planet", page: "0", size: "20" }]);
  expect(screen.getByText("Search: “red planet”")).toBeVisible();
  expect(document.title).toBe("Search: red planet — Explore — Exoverse");
  expect(searchBox()).toHaveValue("red planet");
  expect(screen.getByRole("heading", { level: 1, name: "Explore the universe." })).toHaveFocus();

  // Every filter is shown but off: no target, announced as unavailable, none marked current.
  expect(screen.getByText("The collection and evidence filters are off while you search. Clear the search to use them.")).toBeVisible();
  const links = filterLinks();
  expect(links.length).toBe(9); // All, two collections, Any evidence and five labels
  for (const [, href, disabled] of links) {
    expect(href).toBeNull();
    expect(disabled).toBe("true");
  }
  for (const nav of [collectionFilter(), evidenceFilter()]) {
    for (const link of within(nav).getAllByRole("link")) expect(link).not.toHaveAttribute("aria-current");
  }
  expect(screen.getByRole("link", { name: "Clear search" })).toHaveAttribute("href", "/explore");
});

it("searches with Enter too, and ignores a collection or label beside the terms in the URL", async () => {
  topics(() => pageOf(worlds("Listed", 1)));
  searchResults(() => pageOf(worlds("Found", 1)));
  const user = open("/explore");
  await screen.findByRole("link", { name: "Listed 1" });
  await user.type(searchBox(), "mars{Enter}");
  expect(location(user.router)).toBe("/explore?q=mars");
  expect(await screen.findByRole("link", { name: "Found 1" })).toBeVisible();

  requests = [];
  searchResults(() => pageOf(worlds("Again", 1)));
  await user.router.navigate("/explore?q=venus&category=syn-first&evidence=HYPOTHESIS");
  expect(await screen.findByRole("link", { name: "Again 1" })).toBeVisible();
  expect(searches.map(params)).toEqual([{ q: "venus", page: "0", size: "20" }]);
  expect(requests).toHaveLength(0); // no list request with the collection or label
  expect(screen.getByText("Search: “venus”")).toBeVisible();
  expect(filterLinks().every(([, href]) => href === null)).toBe(true);
});

it("pages through search results with the terms kept, keeping the current page on screen while the next loads", async () => {
  searchResults(url => {
    const page = Number(url.searchParams.get("page"));
    return pageOf(worlds(`Hit${page + 1}`, page === 0 ? 20 : 5), page, 25);
  }, 30);
  const user = open("/explore?q=fixture");
  await screen.findByRole("link", { name: "Hit1 1" });

  let pagination = screen.getByRole("navigation", { name: "Pagination" });
  expect(pagination).toHaveTextContent("Page 1 of 2");
  expect(within(pagination).getByRole("link", { name: "Next page" })).toHaveAttribute("href", "/explore?q=fixture&page=2");
  await user.click(within(pagination).getByRole("link", { name: "Next page" }));

  expect(screen.getByRole("list", { name: "Topics", busy: true })).toHaveTextContent("Hit1 1");
  expect(await screen.findByRole("link", { name: "Hit2 1" })).toBeVisible();
  expect(cardNames()).toHaveLength(5);
  expect(searches.map(params)).toEqual([{ q: "fixture", page: "0", size: "20" }, { q: "fixture", page: "1", size: "20" }]);
  pagination = screen.getByRole("navigation", { name: "Pagination" });
  expect(pagination).toHaveTextContent("Page 2 of 2");
  expect(within(pagination).getByRole("link", { name: "Previous page" })).toHaveAttribute("href", "/explore?q=fixture");
  expect(within(pagination).queryByRole("link", { name: "Next page" })).not.toBeInTheDocument();
  expect(searchBox()).toHaveValue("fixture");
});

it("never shows the previous search's results while a new search loads", async () => {
  searchResults(url => pageOf(worlds(url.searchParams.get("q") === "mars" ? "Mars" : "Venus", 1)), 30);
  const user = open("/explore?q=mars");
  await screen.findByRole("link", { name: "Mars 1" });

  await user.clear(searchBox());
  await user.type(searchBox(), "venus{Enter}");
  expect(mainStatus()).toHaveTextContent("Loading topics…");
  expect(screen.queryByRole("link", { name: "Mars 1" })).not.toBeInTheDocument();
  expect(await screen.findByRole("link", { name: "Venus 1" })).toBeVisible();
});

it("opens a later page of a search from the URL, and shows Page not found past the last one", async () => {
  searchResults(url => {
    const page = Number(url.searchParams.get("page"));
    return page === 1 ? pageOf(worlds("Second", 5), 1, 25) : pageOf([], page, 25);
  });
  const user = open("/explore?q=fixture&page=2");
  expect(await screen.findByRole("link", { name: "Second 1" })).toBeVisible();
  expect(searches.map(params)).toEqual([{ q: "fixture", page: "1", size: "20" }]);

  await user.router.navigate("/explore?q=fixture&page=9");
  expect(await screen.findByRole("heading", { level: 2, name: "Page not found" })).toBeVisible();
  expect(screen.getByRole("link", { name: "Go to the first page" })).toHaveAttribute("href", "/explore?q=fixture");
});

it("says so when nothing matches", async () => {
  searchResults(() => pageOf([]));
  open("/explore?q=zzz");
  expect(await screen.findByText("No published topics match “zzz”.")).toBeVisible();
  const suggestions = screen.getByRole("list", { name: "Suggested searches" });
  expect(within(suggestions).getAllByRole("link").map(link => link.getAttribute("href")))
    .toEqual(["/explore?q=habitable+exoplanets", "/explore?q=black+holes"]);
  expect(screen.queryByRole("navigation", { name: "Pagination" })).not.toBeInTheDocument();
  expect(screen.queryByRole("list", { name: "Topics" })).not.toBeInTheDocument();
});

it("does not suggest the search that has just found nothing", async () => {
  searchResults(() => pageOf([]));
  open("/explore?q=Black+Holes");
  const suggestions = await screen.findByRole("list", { name: "Suggested searches" });
  expect(within(suggestions).getAllByRole("link").map(link => link.textContent)).toEqual(["habitable exoplanets"]);
});

it("goes Back to the filtered list and Forward to the search, with the box following the URL", async () => {
  topics(() => pageOf(worlds("Listed", 1)));
  searchResults(() => pageOf(worlds("Found", 1)));
  const user = open("/explore?category=syn-first");
  await screen.findByRole("link", { name: "Listed 1" });
  await user.type(searchBox(), "mars{Enter}");
  await screen.findByRole("link", { name: "Found 1" });

  await user.router.navigate(-1);
  expect(location(user.router)).toBe("/explore?category=syn-first");
  expect(await screen.findByRole("link", { name: "Listed 1" })).toBeVisible();
  expect(searchBox()).toHaveValue("");
  expect(screen.queryByRole("link", { name: "Clear search" })).not.toBeInTheDocument();
  expect(within(collectionFilter()).getByRole("link", { name: "Synthetic First, 45 published topics" })).toHaveAttribute("aria-current", "true");
  expect(within(collectionFilter()).getByRole("link", { name: "All" })).toHaveAttribute("href", "/explore");

  await user.router.navigate(1);
  expect(location(user.router)).toBe("/explore?q=mars");
  expect(await screen.findByRole("link", { name: "Found 1" })).toBeVisible();
  expect(searchBox()).toHaveValue("mars");
  expect(searches).toHaveLength(1); // the cached result, not a new request
});

it("clears the search with its link or an empty box, back to all topics with the filters on", async () => {
  topics(() => pageOf(worlds("Listed", 1)));
  searchResults(() => pageOf(worlds("Found", 1)));
  const user = open("/explore?q=mars");
  await screen.findByRole("link", { name: "Found 1" });

  await user.click(screen.getByRole("link", { name: "Clear search" }));
  expect(location(user.router)).toBe("/explore");
  expect(await screen.findByRole("link", { name: "Listed 1" })).toBeVisible();
  expect(searchBox()).toHaveValue("");
  expect(within(evidenceFilter()).getByRole("link", { name: "Any evidence" })).toHaveAttribute("aria-current", "true");
  expect(screen.queryByText(/filters are off/)).not.toBeInTheDocument();

  await user.router.navigate("/explore?q=mars");
  await screen.findByRole("link", { name: "Found 1" });
  await user.clear(searchBox());
  await user.type(searchBox(), "   {Enter}");
  expect(location(user.router)).toBe("/explore");
  expect(await screen.findByRole("link", { name: "Listed 1" })).toBeVisible();
});

it("does nothing for an empty box while browsing, and adds no history entry for the search already shown", async () => {
  topics(() => pageOf(worlds("Listed", 1)));
  searchResults(() => pageOf(worlds("Found", 1)));
  const user = open("/explore?category=syn-first");
  await screen.findByRole("link", { name: "Listed 1" });

  await user.click(searchButton());
  expect(location(user.router)).toBe("/explore?category=syn-first");
  expect(searches).toHaveLength(0);

  await user.type(searchBox(), "mars{Enter}");
  await screen.findByRole("link", { name: "Found 1" });
  expect(user.router.state.historyAction).toBe("PUSH");
  await user.click(searchButton());
  expect(user.router.state.historyAction).toBe("REPLACE");
  await user.router.navigate(-1);
  expect(location(user.router)).toBe("/explore?category=syn-first");
});

it("makes no request for search terms outside 2 to 80 characters, explaining why", async () => {
  topics(() => pageOf([]));
  searchResults(() => pageOf([]));
  const user = open("/explore?q=a");
  expect(screen.getByRole("heading", { level: 2, name: "Invalid search" })).toBeVisible();
  expect(screen.getByText("Search terms need 2 to 80 characters, not counting spaces at either end.")).toBeVisible();
  expect(screen.getByRole("link", { name: "Browse all topics" })).toHaveAttribute("href", "/explore");
  expect(document.title).toBe("Invalid search — Exoverse");
  expect(searchBox()).toHaveValue("a");

  await user.router.navigate(`/explore?q=${"a".repeat(81)}`);
  expect(screen.getByRole("heading", { level: 2, name: "Invalid search" })).toBeVisible();
  await screen.findByRole("link", { name: "Synthetic First, 45 published topics" }); // the collections have loaded
  expect(searches).toHaveLength(0);
  expect(requests).toHaveLength(0);
});

it("announces a search that is loading, then shows an error with a working retry", async () => {
  let failing = true;
  searchResults(() => failing ? problemResponse(503, "about:blank", "Service Unavailable") : pageOf(worlds("Retried", 1)));
  const user = open("/explore?q=mars");

  expect(mainStatus()).toHaveTextContent("Loading topics…");
  const alert = await within(screen.getByRole("main")).findByRole("alert");
  expect(alert).toHaveTextContent("The topics couldn’t be loaded.");
  failing = false;
  await user.click(within(alert).getByRole("button", { name: "Try again" }));
  expect(await screen.findByRole("link", { name: "Retried 1" })).toBeVisible();
});
