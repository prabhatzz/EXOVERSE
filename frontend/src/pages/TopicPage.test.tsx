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

function open(slug = fullTopic.slug, search = "") {
  const router = createMemoryRouter(routes, { initialEntries: [`/topic/${slug}${search}`] });
  const client = new QueryClient({ defaultOptions: { queries: { retry: shouldRetry, retryDelay: 0 } } });
  render(<QueryClientProvider client={client}><RouterProvider router={router} /></QueryClientProvider>);
  return Object.assign(userEvent.setup(), { client });
}

it("loads identity and overview first and gives the heading focus", async () => {
  server.use(http.get(detailUrl, () => HttpResponse.json(fullTopic)), emptyRelated);
  open();
  expect(screen.getByText("Loading topic…")).toBeInTheDocument();
  expect(await screen.findByRole("heading", { name: fullTopic.name })).toHaveFocus();
  expect(document.title).toBe(`${fullTopic.name} — Exoverse`);
  for (const text of ["Synthetic Category", "Established", "Under investigation", "Synthetic research note.", "Synthetic introduction.", "Second paragraph."]) {
    expect(screen.getByText(text)).toBeVisible();
  }
});

it("tables every value with its uncertainty, unit, value kind, evidence label and source, open from the start", async () => {
  server.use(http.get(detailUrl, () => HttpResponse.json(fullTopic)), emptyRelated);
  open();
  const table = within(await screen.findByRole("region", { name: "Measurements" })).getByRole("table");
  expect(within(table).getAllByRole("columnheader").map(cell => cell.textContent))
    .toEqual(["Quantity", "Value", "Uncertainty", "Unit", "Value kind", "Evidence", "Source"]);
  const [, number, text] = within(table).getAllByRole("row");
  const cells = (row: HTMLElement) => within(row).getAllByRole("cell").map(cell => cell.textContent);
  expect(within(number!).getByRole("rowheader")).toHaveTextContent("Synthetic property2 measurements");
  expect(cells(number!)).toEqual(["0.125", "+0.01/−0.02", "m", "Model prediction", "Theoretical", "Synthetic citation · 2020-02"]);
  expect(within(number!).getByRole("link", { name: "Synthetic citation" })).toHaveAttribute("href", source.url);
  // Nothing stored is said to be nothing stored, never left to look like an exact value.
  expect(within(text!).getByRole("rowheader")).toHaveTextContent("Synthetic classification1 measurement");
  expect(cells(text!)).toEqual(["Synthetic class", "None stored", "None", "Estimated", "Hypothesis", "Synthetic citation · 2020-02"]);
  expect(screen.queryByText(/studies differ/i)).not.toBeInTheDocument();
});

it("repeats the first three values beside the title, each still with its kind, evidence label and source", async () => {
  const property = fullTopic.keyProperties[0]!;
  const keyProperties = [1, 2, 3, 4].map(n => ({ ...property, key: `p${n}`, label: `Property ${n}` }));
  server.use(http.get(detailUrl, () => HttpResponse.json(makeTopic({ keyProperties }))), emptyRelated);
  open();
  await screen.findByRole("heading", { name: fullTopic.name });
  const values = document.querySelector("header dl") as HTMLElement;
  expect(within(values).getAllByRole("term").map(term => term.textContent)).toEqual(["Property 1", "Property 2", "Property 3"]);
  expect(within(values).getAllByRole("definition")[0]).toHaveTextContent("0.125 +0.01/−0.02 m · Model prediction · Theoretical · Synthetic citation");
});

it("leaves a value too long for the margin to the table", async () => {
  const [number, text] = fullTopic.keyProperties;
  const long = { ...text!, key: "long", label: "Long classification", valueText: "A synthetic classification that takes a whole sentence to state" };
  server.use(http.get(detailUrl, () => HttpResponse.json(makeTopic({ keyProperties: [long, number!] }))), emptyRelated);
  open();
  await screen.findByRole("heading", { name: fullTopic.name });
  const values = document.querySelector("header dl") as HTMLElement;
  expect(within(values).getAllByRole("term").map(term => term.textContent)).toEqual([number!.label]);
  expect(within(screen.getByRole("table")).getByText(long.valueText)).toBeInTheDocument();
});

it("says where the topic sits, and that its drawing is not a picture of it", async () => {
  server.use(http.get(detailUrl, () => HttpResponse.json(fullTopic)), emptyRelated);
  open();
  const trail = await screen.findByRole("navigation", { name: "Breadcrumb" });
  expect(within(trail).getAllByRole("link").map(link => [link.textContent, link.getAttribute("href")]))
    .toEqual([["Explore", "/explore"], [fullTopic.category.name, `/explore?category=${fullTopic.category.slug}`]]);
  expect(within(trail).getByText(fullTopic.name)).toHaveAttribute("aria-current", "page");
  expect(screen.getByText(/Not a picture of/)).toHaveTextContent(`Illustration · Not a picture of ${fullTopic.name}`);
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

it("opens a topic with an experience on its planet, with the title and first values around it, and other topics on the drawing", async () => {
  let experienceCalls = 0;
  server.use(http.get(detailUrl, ({ params }) => HttpResponse.json(params.slug === "with-experience"
    ? makeTopic({ ...fullTopic, slug: "with-experience", experience: experienceSummary }) : fullTopic)),
  http.get(experienceUrl, () => { experienceCalls++; return HttpResponse.json({}); }), emptyRelated);

  open();
  await screen.findByRole("heading", { name: fullTopic.name });
  expect(screen.queryByRole("button", { name: "Enter observatory" })).not.toBeInTheDocument();
  expect(screen.queryByText("Artist’s impression.")).not.toBeInTheDocument();
  cleanup();

  open("with-experience");
  const title = await screen.findByRole("heading", { level: 1, name: fullTopic.name });
  const stage = title.closest("header")!;
  expect(title).toHaveFocus();
  expect(within(stage).getByRole("region", { name: experienceSummary.title })).toContainElement(screen.getByRole("button", { name: "Enter observatory" }));
  expect(within(stage).getByRole("img", { name: /imagined rocky world/ })).toBeVisible();
  expect(within(stage).getByText("Artist’s impression.")).toBeVisible();
  // Every value beside the planet keeps its kind, evidence label and source.
  expect(within(stage).getAllByRole("definition")[0]).toHaveTextContent("0.125 +0.01/−0.02 mModel prediction · TheoreticalSynthetic citation");
  expect(experienceCalls).toBe(0); // nothing is fetched until the visitor enters
});

// VIS-C12: the invented planet, its picture and its turning are for experiences marked synthetic, and for nothing else.
it.each([
  ["a real world, whose approved type is PLANET_VIEWER", "TRAPPIST-1e", "trappist-1e", "PLANET_VIEWER"],
  ["a type the frontend does not know", "TRAPPIST-1e", "trappist-1e", "SOMETHING_NEW"],
  ["an empty type", "TRAPPIST-1e", "trappist-1e", ""],
  ["a type that only resembles the mark", "TRAPPIST-1e", "trappist-1e", "synthetic_planet_viewer"],
  ["a topic that is synthetic by name and address only", "Synthetic demo sphere", "demo-synthetic-sphere", "PLANET_VIEWER"],
])("never shows the invented planet for %s, not even at the observatory's address", async (_, name, slug, experienceType) => {
  let experienceCalls = 0;
  server.use(http.get(detailUrl, () => HttpResponse.json(makeTopic({ ...fullTopic, name, slug, experience: { ...experienceSummary, slug: `${slug}-synthetic`, experienceType } }))),
    http.get(experienceUrl, () => { experienceCalls++; return HttpResponse.json({}); }), emptyRelated);

  open(slug, "?view=observatory");
  await screen.findByRole("heading", { level: 1, name });
  expect(document.querySelector(".world-stage")).not.toBeInTheDocument();
  expect(screen.queryByRole("img", { name: /imagined rocky world/ })).not.toBeInTheDocument();
  expect(screen.queryByRole("button", { name: "Enter observatory" })).not.toBeInTheDocument();
  expect(screen.queryByRole("application")).not.toBeInTheDocument();
  // A still drawing instead, which says what it is; the topic's own content is all there.
  expect(screen.getByText(/Not a picture of/)).toHaveTextContent(`Illustration · Not a picture of ${name}`);
  expect(screen.getByRole("region", { name: "Measurements" })).toBeVisible();
  expect(experienceCalls).toBe(0);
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
