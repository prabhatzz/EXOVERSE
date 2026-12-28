import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { cleanup, render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider } from "react-router";
import { expect, it } from "vitest";
import { routes } from "../app/router";
import { shouldRetry } from "../lib/queryClient";
import { experienceSummary, experienceUrl } from "../test/experienceFixtures";
import { server } from "../test/msw/server";
import { problemResponse } from "../test/searchFixtures";
import { detailUrl, emptyRelated, fullTopic, makeTopic, related, relatedUrl, source } from "../test/topicFixtures";

function open(slug = fullTopic.slug) {
  const router = createMemoryRouter(routes, { initialEntries: [`/topic/${slug}`] });
  const client = new QueryClient({ defaultOptions: { queries: { retry: shouldRetry, retryDelay: 0 } } });
  render(<QueryClientProvider client={client}><RouterProvider router={router} /></QueryClientProvider>);
  return Object.assign(userEvent.setup(), { client });
}

it("loads identity and overview first, gives the heading focus, and discloses sourced measurements by keyboard", async () => {
  server.use(http.get(detailUrl, () => HttpResponse.json(fullTopic)), emptyRelated);
  const user = open();
  expect(screen.getByText("Loading topic…")).toBeInTheDocument();
  expect(await screen.findByRole("heading", { name: fullTopic.name })).toHaveFocus();
  expect(document.title).toBe(`${fullTopic.name} — Exoverse`);
  for (const text of ["Synthetic Category", "Established", "Under investigation", "Synthetic research note.", "Synthetic introduction.", "Second paragraph."]) {
    expect(screen.getByText(text)).toBeVisible();
  }
  const toggle = screen.getByRole("button", { name: /Explore the science/i });
  const panel = document.getElementById(toggle.getAttribute("aria-controls")!)!;
  expect(panel).toHaveAttribute("inert");
  toggle.focus();
  await user.keyboard("{Enter}");
  expect(toggle).toHaveAttribute("aria-expanded", "true");
  expect(panel).not.toHaveAttribute("inert");
  for (const text of ["0.125 +0.01/−0.02 m", "Model prediction", "Theoretical", "2 measurements", "1 measurement", "Synthetic class"]) {
    expect(within(panel).getByText(text)).toBeVisible();
  }
  await user.keyboard(" ");
  expect(toggle).toHaveAttribute("aria-expanded", "false");
  await user.tab();
  expect(panel.contains(document.activeElement)).toBe(false);
  expect(screen.queryByText(/studies differ/i)).not.toBeInTheDocument();
});

it("shows evidence by text and shape only, with no evidence-specific color", async () => {
  server.use(http.get(detailUrl, () => HttpResponse.json(fullTopic)), emptyRelated);
  open();
  await screen.findByRole("heading", { name: fullTopic.name });
  const badge = screen.getByText("Established");
  expect(badge.className).not.toMatch(/evidence-|violet|green|amber/);
  expect(badge.querySelector('svg[aria-hidden="true"]')).not.toBeNull();
  expect(badge.parentElement).toHaveTextContent("Evidence: Established");
});

it("keeps a loaded topic visible when a background refetch fails", async () => {
  let failing = false, calls = 0;
  server.use(http.get(detailUrl, () => {
    calls++;
    return failing ? new HttpResponse(null, { status: 503 }) : HttpResponse.json(fullTopic);
  }), emptyRelated);
  const { client } = open();
  await screen.findByRole("heading", { name: fullTopic.name });
  expect(calls).toBe(1);
  failing = true;
  const key = ["topic", fullTopic.slug];
  await client.invalidateQueries({ queryKey: key });
  await waitFor(() => expect(client.getQueryState(key)?.status).toBe("error"));
  expect(calls).toBe(4); // one refetch plus two retries
  expect(screen.getByRole("heading", { name: fullTopic.name })).toBeVisible();
  expect(screen.getByText("Synthetic introduction.")).toBeVisible();
  expect(screen.queryByRole("alert")).not.toBeInTheDocument();
  expect(screen.queryByText("Topic unavailable")).not.toBeInTheDocument();
});

it("shows the experience launcher only when the topic has one, between Overview and Explore the Science", async () => {
  let experienceCalls = 0;
  server.use(http.get(detailUrl, ({ params }) => HttpResponse.json(params.slug === "with-experience"
    ? makeTopic({ ...fullTopic, slug: "with-experience", experience: experienceSummary }) : fullTopic)),
  http.get(experienceUrl, () => { experienceCalls++; return HttpResponse.json({}); }), emptyRelated);

  open();
  await screen.findByRole("heading", { name: fullTopic.name });
  expect(screen.queryByRole("button", { name: "Launch experience" })).not.toBeInTheDocument();
  expect(screen.queryByText("Visualization")).not.toBeInTheDocument();
  cleanup();

  open("with-experience");
  await screen.findByRole("heading", { name: fullTopic.name });
  const launcher = screen.getByRole("region", { name: experienceSummary.title });
  expect(within(launcher).getByRole("button", { name: "Launch experience" })).toBeVisible();
  const overview = screen.getByRole("heading", { name: "Overview" });
  const science = screen.getByRole("button", { name: /Explore the science/i });
  expect(overview.compareDocumentPosition(launcher) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  expect(launcher.compareDocumentPosition(science) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  expect(experienceCalls).toBe(0); // nothing is fetched until Launch
});

it("retains timeline order, date precision and source provenance", async () => {
  server.use(http.get(detailUrl, () => HttpResponse.json(fullTopic)), emptyRelated);
  open();
  const timeline = await screen.findByRole("region", { name: "Discovery timeline" });
  const events = within(timeline).getAllByRole("listitem");
  expect(events[0]).toHaveTextContent("2019");
  expect(events[1]).toHaveTextContent("2020-02-01");
  expect(within(timeline).getByRole("link")).toHaveAttribute("href", source.url);
  const sources = screen.getByRole("region", { name: "Scientific sources" });
  for (const text of ["Synthetic study", "Synthetic citation", "Dataset", "Synthetic publisher", source.doi!, source.arxivId!, "2020-02", "2024-01-02", "Unverified"]) {
    expect(sources).toHaveTextContent(text);
  }
  expect(sources).not.toHaveTextContent("2020-02-01");
  expect(within(sources).getByRole("link")).toHaveAttribute("rel", "noopener noreferrer");
});

it("omits unavailable sections and ignores a note when research status is NONE", async () => {
  server.use(http.get(detailUrl, () => HttpResponse.json(makeTopic({ overview: "  ", hook: null, researchStatusNote: "Hidden note" }))), emptyRelated);
  open();
  await screen.findByRole("heading", { name: fullTopic.name });
  await waitFor(() => expect(screen.queryAllByRole("heading", { level: 2 })).toHaveLength(0));
  expect(screen.queryByText(/Hidden note|Under investigation/)).not.toBeInTheDocument();
});

it.each(["bad_slug", "absent"])("renders not-found for %s without fetching related topics", async slug => {
  let detailCalls = 0, relatedCalls = 0;
  server.use(http.get(detailUrl, () => {
    detailCalls++;
    return problemResponse(404, "urn:exoverse:error:topic-not-found", "Missing");
  }), http.get(relatedUrl, () => { relatedCalls++; return HttpResponse.json(related); }));
  open(slug);
  expect(await screen.findByRole("heading", { name: "Topic not found" })).toBeVisible();
  expect(screen.getByRole("heading", { name: "Topic not found" })).toHaveFocus();
  // Blueprint v0.3 section 8, "404 topic": a themed not-found with a link back to Explore.
  expect(screen.getByRole("link", { name: "Explore all topics" })).toHaveAttribute("href", "/explore");
  expect(screen.getByRole("link", { name: /back to home/i })).toHaveAttribute("href", "/");
  expect(detailCalls).toBe(slug === "absent" ? 1 : 0);
  expect(relatedCalls).toBe(0);
});

it.each(["proxy 404", "server", "network"])("distinguishes %s failure from not-found and recovers on retry", async failure => {
  let calls = 0, recovered = false;
  server.use(http.get(detailUrl, () => {
    calls++;
    if (recovered) return HttpResponse.json(fullTopic);
    return failure === "network" ? HttpResponse.error() : new HttpResponse(null, { status: failure === "server" ? 503 : 404 });
  }), emptyRelated);
  const user = open();
  await screen.findByRole("alert");
  expect(screen.getByRole("heading", { name: "Topic unavailable" })).toHaveFocus();
  expect(calls).toBe(failure === "proxy 404" ? 1 : 3);
  recovered = true;
  await user.click(screen.getByRole("button", { name: /try again/i }));
  expect(await screen.findByRole("heading", { name: fullTopic.name })).toBeVisible();
});

it("retries related independently and never displays old science under the next topic's URL", async () => {
  let recovered = false, details = 0;
  server.use(http.get(detailUrl, async ({ params }) => {
    details++;
    if (params.slug === fullTopic.slug) return HttpResponse.json(fullTopic);
    await delay(120);
    return HttpResponse.json(makeTopic({ slug: "next-world", name: "Synthetic neighbor" }));
  }), http.get(relatedUrl, () => recovered ? HttpResponse.json(related) : new HttpResponse(null, { status: 503 })));
  const user = open();
  await screen.findByRole("alert");
  expect(screen.getByRole("heading", { name: fullTopic.name })).toBeVisible();
  recovered = true;
  await user.click(screen.getByRole("button", { name: /try again/i }));
  const link = await screen.findByRole("link", { name: "Synthetic neighbor" });
  expect(details).toBe(1);
  expect(link).toHaveAttribute("href", "/topic/next-world");
  await user.click(link);
  expect(screen.getByText("Loading topic…")).toBeVisible();
  expect(screen.queryByText("Synthetic introduction.")).not.toBeInTheDocument();
  expect(await screen.findByRole("heading", { name: "Synthetic neighbor" })).toHaveFocus();
});
