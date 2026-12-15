import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider } from "react-router";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { buildRoutes } from "../app/router";
import type { ExperienceDetail } from "../features/experience/types";
import { hasWebGL2 } from "../features/experience/webgl";
import { server } from "../test/msw/server";
import { demoDetail } from "./demoExperience";

// jsdom has no WebGL: the probe is replaced and the scene module is a stand-in. The launcher, which is
// what the demo reuses, is the real one. (The viewer itself is covered by PlanetViewerScene.test.tsx.)
vi.mock("../features/experience/webgl", () => ({ hasWebGL2: vi.fn() }));
vi.mock("../features/experience/scene/PlanetViewerScene", () => ({
  default: ({ experience }: { experience: ExperienceDetail }) => <p>Mocked scene: {experience.title}</p>,
}));

let apiCalls = 0;
beforeEach(() => {
  apiCalls = 0;
  vi.mocked(hasWebGL2).mockReset().mockReturnValue(true);
  // Any request to the experience API would be counted; the demo must make none.
  server.use(http.get("*/api/v1/experiences/:slug", () => { apiCalls++; return HttpResponse.json({}, { status: 500 }); }));
});
afterEach(() => vi.useRealTimers());

function openDemo() {
  const router = createMemoryRouter(buildRoutes(true), { initialEntries: ["/dev/planet-viewer-demo"] });
  // The app's own client, as in main.tsx: the demo must not read from or write to it.
  const appClient = new QueryClient();
  render(<QueryClientProvider client={appClient}><RouterProvider router={router} /></QueryClientProvider>);
  return { user: userEvent.setup(), appClient };
}

it("is labelled as a synthetic demo and says it is not a scientific model", async () => {
  openDemo();

  expect(await screen.findByRole("heading", { level: 1, name: "Planet Viewer — Interactive Demo" })).toBeVisible();
  expect(screen.getByText("Demo · Synthetic")).toBeVisible();
  expect(screen.getByText(/procedural demonstration sphere, not a scientifically accurate planetary model/)).toBeVisible();
  expect(screen.getByRole("button", { name: "Launch experience" })).toBeVisible();
});

it("labels its metadata synthetic, with no evidence classification at all", () => {
  expect(demoDetail.description).toMatch(/^Synthetic demonstration data, not a scientific record/);
  expect(demoDetail.title).toMatch(/^Synthetic/);
  expect(demoDetail).not.toHaveProperty("evidenceLabel");
});

it("launches the real launcher with the synthetic details, shows no evidence badge, and makes no API request", async () => {
  const { user, appClient } = openDemo();
  await user.click(await screen.findByRole("button", { name: "Launch experience" }));

  expect(await screen.findByText(`Mocked scene: ${demoDetail.title}`)).toBeVisible();
  expect(screen.queryByText(/Evidence:/)).not.toBeInTheDocument();
  for (const label of ["Observed", "Established", "Theoretical", "Hypothesis", "Speculative"]) {
    expect(screen.queryByText(label)).not.toBeInTheDocument();
  }
  // The image-class caption still applies to the picture, and says it is illustrative.
  expect(screen.getByText("Scientific visualization")).toBeVisible();
  expect(screen.getByText(/Illustrative visualization\. Shape only/)).toBeVisible();
  expect(apiCalls).toBe(0);
  // The synthetic entry lives only in the demo's own client; the app's cache holds just the nav search's query.
  expect(appClient.getQueryCache().getAll().map(query => query.queryKey[0])).not.toContain("experience");
});

it("still makes no request when Launch is pressed long after the page opened", async () => {
  vi.useFakeTimers({ toFake: ["Date"] });
  const { user } = openDemo();
  const launch = await screen.findByRole("button", { name: "Launch experience" });

  vi.setSystemTime(Date.now() + 60 * 60 * 1000); // far beyond the launcher's 60 s staleness window
  await user.click(launch);

  expect(await screen.findByText(`Mocked scene: ${demoDetail.title}`)).toBeVisible();
  expect(apiCalls).toBe(0);
});

it("closes back to the demo's Launch button, with focus on it, and can launch again", async () => {
  const { user } = openDemo();
  await user.click(await screen.findByRole("button", { name: "Launch experience" }));
  await screen.findByText(`Mocked scene: ${demoDetail.title}`);

  await user.click(screen.getByRole("button", { name: "Close" }));

  const launch = screen.getByRole("button", { name: "Launch experience" });
  await waitFor(() => expect(launch).toHaveFocus());
  expect(screen.queryByText(/Mocked scene/)).not.toBeInTheDocument();
  expect(screen.getByRole("heading", { level: 1, name: "Planet Viewer — Interactive Demo" })).toBeVisible();

  await user.click(launch);
  expect(await screen.findByText(`Mocked scene: ${demoDetail.title}`)).toBeVisible();
  expect(apiCalls).toBe(0);
});
