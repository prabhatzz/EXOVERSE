import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider } from "react-router";
import { expect, it } from "vitest";
import { shouldRetry } from "../../../lib/queryClient";
import { server } from "../../../test/msw/server";
import { relatedUrl } from "../../../test/topicFixtures";
import type { RelatedTopicsDto } from "../types";
import { RelatedTopics } from "./RelatedTopics";

type Item = RelatedTopicsDto["items"][number];
const item = (slug: string, name: string, label: string): Item => ({
  slug, name, relationshipType: "SYNTHETIC", relationshipLabel: label, explanation: `Synthetic explanation: ${name}.`,
  source: { title: `Synthetic study for ${name}`, referenceLabel: `Synthetic citation ${name}`, doi: null, arxivId: null,
    url: `https://example.invalid/${slug}` },
});
// A is the topic being viewed. B is related to A; B is related back to A and onward to C.
const toB = item("topic-b", "Topic B", "Synthetic relation");
const backToA = item("topic-a", "Topic A", "Synthetic inverse relation");
const toC = item("topic-c", "Topic C", "Synthetic onward relation");

/** Serves A's and B's related topics, counting requests per slug. `forB` replaces B's response. */
function serve(forB: () => Response | Promise<Response> = () => HttpResponse.json({ items: [backToA, toC] })) {
  const calls: Record<string, number> = {};
  server.use(http.get(relatedUrl, ({ params }) => {
    const slug = String(params.slug);
    calls[slug] = (calls[slug] ?? 0) + 1;
    if (slug === "topic-a") return HttpResponse.json({ items: [toB] });
    if (slug === "topic-b") return forB();
    return new HttpResponse(null, { status: 500 });
  }));
  return calls;
}

async function open() {
  const router = createMemoryRouter([{ path: "*", element: <RelatedTopics slug="topic-a" /> }]);
  const client = new QueryClient({ defaultOptions: { queries: { retry: shouldRetry, retryDelay: 0 } } });
  render(<QueryClientProvider client={client}><RouterProvider router={router} /></QueryClientProvider>);
  await screen.findByRole("link", { name: "Topic B" });
  return { user: userEvent.setup(), toggle: screen.getByRole("button", { name: "Explore more connections of Topic B" }) };
}

it("is collapsed by default and requests nothing for the related topic before it is opened", async () => {
  const calls = serve();
  const { toggle } = await open();
  expect(toggle).toHaveAttribute("aria-expanded", "false");
  expect(toggle).not.toHaveAttribute("aria-controls");
  expect(screen.queryByRole("region", { name: "Connections of Topic B" })).not.toBeInTheDocument();
  expect(calls).toEqual({ "topic-a": 1 });
});

it("opens by keyboard, loads the related topic's own connections once, and leaves out the topic being viewed", async () => {
  const calls = serve(async () => { await delay(50); return HttpResponse.json({ items: [backToA, toC] }); });
  const { user, toggle } = await open();
  toggle.focus();
  await user.keyboard("{Enter}");

  expect(toggle).toHaveAttribute("aria-expanded", "true");
  const panel = screen.getByRole("region", { name: "Connections of Topic B" });
  expect(toggle).toHaveAttribute("aria-controls", panel.id);
  expect(within(panel).getByRole("status")).toHaveTextContent("Loading connections…");

  const link = await within(panel).findByRole("link", { name: "Topic C" });
  expect(link).toHaveAttribute("href", "/topic/topic-c");
  for (const text of ["Synthetic onward relation", "Synthetic explanation: Topic C.", "Synthetic study for Topic C"]) {
    expect(within(panel).getByText(text, { exact: false })).toBeVisible();
  }
  expect(within(panel).getByRole("link", { name: "Synthetic citation Topic C" })).toHaveAttribute("href", "https://example.invalid/topic-c");
  expect(within(panel).queryByText("Topic A")).not.toBeInTheDocument(); // the connection back is excluded
  expect(within(panel).queryByRole("button", { name: /Explore more connections/ })).not.toBeInTheDocument(); // one level only
  expect(calls).toEqual({ "topic-a": 1, "topic-b": 1 });

  // The original relationship keeps its label, explanation and source.
  const card = toggle.closest("li")!;
  for (const text of ["Synthetic relation", "Synthetic explanation: Topic B.", "Synthetic study for Topic B"]) {
    expect(within(card).getAllByText(text, { exact: false })[0]).toBeVisible();
  }

  await user.keyboard(" ");
  expect(toggle).toHaveAttribute("aria-expanded", "false");
  expect(screen.queryByRole("region", { name: "Connections of Topic B" })).not.toBeInTheDocument();
  await user.keyboard("{Enter}");
  expect(await screen.findByRole("link", { name: "Topic C" })).toBeVisible();
  expect(calls["topic-b"]).toBe(1); // reopening reuses the loaded connections
});

it("shows an error inside the panel and recovers on retry", async () => {
  let recovered = false;
  const calls = serve(() => recovered ? HttpResponse.json({ items: [backToA, toC] }) : new HttpResponse(null, { status: 503 }));
  const { user, toggle } = await open();
  await user.click(toggle);
  const panel = screen.getByRole("region", { name: "Connections of Topic B" });
  expect(await within(panel).findByRole("alert")).toHaveTextContent("Connections of Topic B couldn’t be loaded.");
  expect(calls["topic-b"]).toBe(3); // one request plus the client's two retries
  expect(screen.getByRole("link", { name: "Topic B" })).toBeVisible(); // the failure stays local
  recovered = true;
  await user.click(within(panel).getByRole("button", { name: "Try again" }));
  expect(await within(panel).findByRole("link", { name: "Topic C" })).toBeVisible();
  expect(within(panel).queryByRole("alert")).not.toBeInTheDocument();
});

it("says so when the related topic has no connections other than the topic being viewed", async () => {
  serve(() => HttpResponse.json({ items: [backToA] }));
  const { user, toggle } = await open();
  await user.click(toggle);
  const panel = screen.getByRole("region", { name: "Connections of Topic B" });
  await waitFor(() => expect(panel).toHaveTextContent("No further connections from Topic B."));
  expect(within(panel).queryByRole("list")).not.toBeInTheDocument();
});
