import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider } from "react-router";
import { describe, expect, it, onTestFinished, vi } from "vitest";
import { routes } from "../../../app/router";
import { server } from "../../../test/msw/server";
import { emptyRelated, makeTopic } from "../../../test/topicFixtures";
import { makeItem, makePage, problemResponse, SEARCH_URL, searchHandler } from "../../../test/searchFixtures";

const searchButton = () => within(screen.getByRole("navigation", { name: "Primary" })).getByRole("button", { name: "Search" });

/** Opens the app on the homepage with the header's search open, as after a click on its button. */
function renderApp({ searchOpen = true } = {}) {
  // The app opens on the homepage, which lists the collections; an empty list keeps it quiet.
  server.use(emptyRelated, http.get("*/api/v1/categories", () => HttpResponse.json({ items: [] })), ...[alpha, beta].map(item =>
    http.get(`*/api/v1/topics/${item.slug}`, () => HttpResponse.json(makeTopic(item)))));
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  const router = createMemoryRouter(routes, { initialEntries: ["/"] });
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>,
  );
  if (searchOpen) fireEvent.click(searchButton());
  return { router, user: userEvent.setup() };
}

const combobox = () => screen.getByRole("combobox", { name: "Search topics" });

const alpha = makeItem({ slug: "alpha-world", name: "Alpha World" });
const beta = makeItem({ slug: "beta-world", name: "Beta World", hook: null, researchStatus: "UNDER_INVESTIGATION" });

describe("TopicSearch requests", () => {
  it("sends one debounced request with q, page=0 and size=8 for rapid typing", async () => {
    const seen: URL[] = [];
    server.use(searchHandler([alpha], seen));
    const { user } = renderApp();

    await user.type(combobox(), "synthetic");
    await screen.findByRole("option", { name: /Alpha World/ });

    expect(seen).toHaveLength(1);
    expect(seen[0]?.searchParams.get("q")).toBe("synthetic");
    expect(seen[0]?.searchParams.get("page")).toBe("0");
    expect(seen[0]?.searchParams.get("size")).toBe("8");
  });

  it("trims whitespace and no-break spaces before searching", async () => {
    const seen: URL[] = [];
    server.use(searchHandler([alpha], seen));
    const { user } = renderApp();

    await user.type(combobox(), "\u00A0 ab \u00A0");
    await screen.findByRole("option", { name: /Alpha World/ });

    expect(seen.map((url) => url.searchParams.get("q"))).toEqual(["ab"]);
  });

  it("makes no request for blank or one-character input", async () => {
    const seen: URL[] = [];
    server.use(searchHandler([alpha], seen));
    const { user } = renderApp();

    await user.type(combobox(), "   ");
    await user.clear(combobox());
    await user.type(combobox(), " a ");
    await delay(400);

    expect(seen).toHaveLength(0);
    expect(screen.queryByRole("option")).not.toBeInTheDocument();
    expect(screen.queryByText("Searching…")).not.toBeInTheDocument();
  });

  it("explains the 80-character limit instead of sending a request the API would reject", async () => {
    const seen: URL[] = [];
    server.use(searchHandler([alpha], seen));
    const { user } = renderApp();

    await user.type(combobox(), "a".repeat(81));

    expect(await screen.findByText(/up to 80 characters/)).toBeInTheDocument();
    await delay(400);
    expect(seen).toHaveLength(0);
  });
});

describe("TopicSearch results and states", () => {
  it("shows the server's order, category, optional hook and separate evidence and research labels", async () => {
    server.use(searchHandler([alpha, beta]));
    const { user } = renderApp();

    await user.type(combobox(), "world");

    const options = await screen.findAllByRole("option");
    expect(options.map((option) => option.textContent)).toEqual([
      expect.stringContaining("Alpha World"),
      expect.stringContaining("Beta World"),
    ]);
    expect(options[0]).toHaveTextContent("A synthetic one-line hook for tests.");
    expect(options[0]).toHaveTextContent("Established");
    expect(options[0]).not.toHaveTextContent("Under investigation");
    expect(options[1]).toHaveTextContent("Under investigation");
    expect(screen.getByRole("status")).toHaveTextContent("2 suggestions available");
  });

  it("shows a loading state, then an empty state for a 200 with no items", async () => {
    server.use(searchHandler([], [], 150));
    const { user } = renderApp();

    await user.type(combobox(), "zzzz");

    expect(await screen.findByText("Searching…")).toBeInTheDocument();
    expect(await screen.findByText("No matching topics found.")).toBeInTheDocument();
    // Blueprint v0.3 section 8, "Empty search": a friendly message plus suggested searches.
    const suggestions = within(screen.getByRole("search", { name: "Site" })).getByRole("list", { name: "Suggested searches" });
    expect(within(suggestions).getAllByRole("link").map((link) => [link.textContent, link.getAttribute("href")])).toEqual([
      ["habitable exoplanets", "/explore?q=habitable+exoplanets"],
      ["black holes", "/explore?q=black+holes"],
    ]);
  });

  it("says the listbox is expanded only while there are options to choose from", async () => {
    server.use(searchHandler([]));
    const { user } = renderApp();

    await user.type(combobox(), "zzzz");
    await screen.findByText("No matching topics found.");

    expect(combobox()).toHaveAttribute("aria-expanded", "false");
  });

  it("links to every result on the Explore page when more topics match than the list shows", async () => {
    server.use(
      http.get(SEARCH_URL, () => HttpResponse.json({ ...makePage([alpha, beta]), totalItems: 12, totalPages: 2 })),
      http.get("*/api/v1/topics", () => HttpResponse.json(makePage([]))),
    );
    const { router, user } = renderApp();

    await user.type(combobox(), " world ");
    await screen.findByRole("option", { name: /Alpha World/ });
    await user.tab();
    const all = screen.getByRole("link", { name: "See all 12 results" });
    expect(all).toHaveFocus();
    await user.keyboard("{Enter}");

    expect(router.state.location.pathname + router.state.location.search).toBe("/explore?q=world");
    expect(screen.queryByRole("option")).not.toBeInTheDocument();
    expect(screen.queryByRole("combobox")).not.toBeInTheDocument();
  });

  it("offers no link to more results when the list already shows them all", async () => {
    server.use(searchHandler([alpha, beta]));
    const { user } = renderApp();

    await user.type(combobox(), "world");
    await screen.findByRole("option", { name: /Alpha World/ });

    expect(screen.queryByRole("link", { name: /See all/ })).not.toBeInTheDocument();
  });

  it("names its search landmark, so it can be told apart from the Explore page's search", () => {
    renderApp();
    expect(screen.getByRole("search", { name: "Site" })).toContainElement(combobox());
  });

  it("shows an error state for a server failure and recovers with Try again", async () => {
    let fail = true;
    server.use(
      http.get(SEARCH_URL, () =>
        fail ? problemResponse(500, "urn:exoverse:error:internal-error", "Internal Server Error") : HttpResponse.json(makePage([alpha])),
      ),
    );
    const { user } = renderApp();

    await user.type(combobox(), "alpha");
    expect(await screen.findByRole("alert")).toHaveTextContent("Search is unavailable right now.");

    fail = false;
    await user.click(screen.getByRole("button", { name: "Try again" }));

    expect(await screen.findByRole("option", { name: /Alpha World/ })).toBeInTheDocument();
    expect(screen.queryByRole("alert")).not.toBeInTheDocument();
  });

  it("shows an error state when the network fails", async () => {
    server.use(http.get(SEARCH_URL, () => HttpResponse.error()));
    const { user } = renderApp();

    await user.type(combobox(), "alpha");

    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});

describe("TopicSearch stale responses", () => {
  it("never shows a slower response for an earlier query", async () => {
    server.use(
      http.get(SEARCH_URL, async ({ request }) => {
        const q = new URL(request.url).searchParams.get("q");
        if (q === "alpha") {
          await delay(700);
          return HttpResponse.json(makePage([alpha]));
        }
        return HttpResponse.json(makePage([beta]));
      }),
    );
    const { user } = renderApp();

    await user.type(combobox(), "alpha");
    await screen.findByText("Searching…");
    await user.clear(combobox());
    await user.type(combobox(), "beta");

    expect(await screen.findByRole("option", { name: /Beta World/ })).toBeInTheDocument();
    await delay(900);
    expect(screen.queryByRole("option", { name: /Alpha World/ })).not.toBeInTheDocument();
    expect(screen.getByRole("option", { name: /Beta World/ })).toBeInTheDocument();
  });

  it("hides old suggestions as soon as the text changes, before the new request starts", async () => {
    server.use(searchHandler([alpha]));
    const { user } = renderApp();

    await user.type(combobox(), "alpha");
    await screen.findByRole("option", { name: /Alpha World/ });
    await user.type(combobox(), "x");

    expect(screen.queryByRole("option")).not.toBeInTheDocument();
    expect(screen.getByText("Searching…")).toBeInTheDocument();
  });
});

describe("TopicSearch keyboard and navigation", () => {
  it("Enter opens the first result when none is highlighted", async () => {
    server.use(searchHandler([alpha, beta]));
    const { router, user } = renderApp();

    await user.type(combobox(), "world");
    await screen.findByRole("option", { name: /Alpha World/ });
    await user.keyboard("{Enter}");

    expect(router.state.location.pathname).toBe("/topic/alpha-world");
    expect(await screen.findByRole("heading", { name: alpha.name })).toBeInTheDocument();
    expect(screen.queryByRole("combobox")).not.toBeInTheDocument();
  });

  it("arrow keys move the highlighted option, announced through aria-activedescendant, and Enter opens it", async () => {
    server.use(searchHandler([alpha, beta]));
    const { router, user } = renderApp();

    await user.type(combobox(), "world");
    await screen.findByRole("option", { name: /Alpha World/ });

    await user.keyboard("{ArrowDown}");
    expect(screen.getByRole("option", { name: /Alpha World/ })).toHaveAttribute("aria-selected", "true");
    await user.keyboard("{ArrowDown}");
    const betaOption = screen.getByRole("option", { name: /Beta World/ });
    expect(betaOption).toHaveAttribute("aria-selected", "true");
    expect(combobox()).toHaveAttribute("aria-activedescendant", betaOption.id);
    await user.keyboard("{ArrowDown}");
    expect(screen.getByRole("option", { name: /Alpha World/ })).toHaveAttribute("aria-selected", "true");
    await user.keyboard("{ArrowUp}");
    expect(combobox()).toHaveAttribute("aria-activedescendant", betaOption.id);

    await user.keyboard("{Enter}");

    expect(router.state.location.pathname).toBe("/topic/beta-world");
  });

  it("scrolls the option highlighted by the keyboard into view, but never moves the list under the mouse", async () => {
    server.use(searchHandler([alpha, beta]));
    const scrollIntoView = vi.spyOn(Element.prototype, "scrollIntoView");
    onTestFinished(() => scrollIntoView.mockRestore());
    const { user } = renderApp();
    await user.type(combobox(), "world");
    const betaOption = await screen.findByRole("option", { name: /Beta World/ });

    await user.hover(betaOption);
    expect(betaOption).toHaveAttribute("aria-selected", "true");
    expect(scrollIntoView).not.toHaveBeenCalled();

    await user.keyboard("{ArrowUp}");
    expect(scrollIntoView.mock.contexts).toEqual([screen.getByRole("option", { name: /Alpha World/ })]);
    expect(scrollIntoView).toHaveBeenCalledWith({ block: "nearest" });
  });

  it("clicking a suggestion navigates to its topic route", async () => {
    server.use(searchHandler([alpha, beta]));
    const { router, user } = renderApp();

    await user.type(combobox(), "world");
    await user.click(await screen.findByRole("option", { name: /Beta World/ }));

    expect(router.state.location.pathname).toBe("/topic/beta-world");
  });

  it("pressing a suggestion keeps focus in the input, so the list stays open for the click", async () => {
    server.use(searchHandler([alpha, beta]));
    const { user } = renderApp();

    await user.type(combobox(), "world");
    const option = await screen.findByRole("option", { name: /Beta World/ });

    // fireEvent returns false when the default (moving focus away from the input) was prevented.
    expect(fireEvent.mouseDown(option)).toBe(false);
    expect(combobox()).toHaveFocus();
    expect(screen.getByRole("listbox", { name: "Topic suggestions" })).toBeVisible();
  });

  it("encodes unusual slugs in the route", async () => {
    server.use(searchHandler([makeItem({ slug: "a b/c", name: "Odd Slug" })]));
    const { router, user } = renderApp();

    await user.type(combobox(), "odd");
    await screen.findByRole("option", { name: /Odd Slug/ });
    await user.keyboard("{Enter}");

    expect(router.state.location.pathname).toBe("/topic/a%20b%2Fc");
  });

  it("Escape closes the list without navigating, and Enter then does nothing", async () => {
    server.use(searchHandler([alpha]));
    const { router, user } = renderApp();

    await user.type(combobox(), "alpha");
    await screen.findByRole("option", { name: /Alpha World/ });
    await user.keyboard("{Escape}");

    expect(combobox()).toHaveAttribute("aria-expanded", "false");
    expect(screen.queryByRole("option")).not.toBeInTheDocument();
    await user.keyboard("{Enter}");
    expect(router.state.location.pathname).toBe("/");
    expect(combobox()).toHaveValue("alpha");
  });

  it("Enter does nothing while results are still loading", async () => {
    server.use(searchHandler([alpha], [], 300));
    const { router, user } = renderApp();

    await user.type(combobox(), "alpha");
    await user.keyboard("{Enter}");

    expect(router.state.location.pathname).toBe("/");
    await screen.findByRole("option", { name: /Alpha World/ });
  });

  it("closes the list when focus leaves the search, and Tab reaches the retry button", async () => {
    server.use(http.get(SEARCH_URL, () => HttpResponse.error()));
    const { user } = renderApp();

    await user.type(combobox(), "alpha");
    await screen.findByRole("alert");
    await user.tab();
    expect(screen.getByRole("button", { name: "Try again" })).toHaveFocus();

    await user.tab({ shift: true });
    await user.tab({ shift: true });
    expect(searchButton()).toHaveFocus();
    await waitFor(() => expect(combobox()).toHaveAttribute("aria-expanded", "false"));
  });

  it("closes with Tab too, forward out of the search and on to the page", async () => {
    server.use(http.get(SEARCH_URL, () => HttpResponse.error()));
    const { user } = renderApp();

    await user.type(combobox(), "alpha");
    await screen.findByRole("alert");
    await user.tab();
    expect(screen.getByRole("button", { name: "Try again" })).toHaveFocus();
    await user.tab();
    expect(screen.getByRole("main")).toContainElement(document.activeElement as HTMLElement);
    expect(screen.queryByRole("combobox")).not.toBeInTheDocument();
  });

  it("the whole journey works from the keyboard alone, starting from a skip link", async () => {
    server.use(searchHandler([alpha]));
    const { router, user } = renderApp({ searchOpen: false });

    await user.tab();
    expect(screen.getByRole("link", { name: "Skip to main content" })).toHaveFocus();
    await user.tab();
    expect(screen.getByRole("link", { name: "Exoverse" })).toHaveFocus();
    await user.tab();
    expect(screen.getByRole("link", { name: "Explore" })).toHaveFocus();
    await user.tab();
    expect(searchButton()).toHaveFocus();
    await user.keyboard("{Enter}");
    expect(combobox()).toHaveFocus();
    await user.keyboard("alpha");
    await screen.findByRole("option", { name: /Alpha World/ });
    await user.keyboard("{Enter}");

    expect(router.state.location.pathname).toBe("/topic/alpha-world");
  });
});
