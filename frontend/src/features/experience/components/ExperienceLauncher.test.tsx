import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, expect, it, onTestFinished, vi } from "vitest";
import { shouldRetry } from "../../../lib/queryClient";
import { experienceDetail, experienceSummary, experienceUrl } from "../../../test/experienceFixtures";
import { server } from "../../../test/msw/server";
import { problemResponse } from "../../../test/searchFixtures";
import { EXPERIENCE_NOT_FOUND } from "../api";
import type { ExperienceDetail } from "../types";
import { hasWebGL2 } from "../webgl";
import { ExperienceLauncher } from "./ExperienceLauncher";

// jsdom has no WebGL: the probe and the scene module are both replaced.
vi.mock("../webgl", () => ({ hasWebGL2: vi.fn() }));
const realSceneImports = vi.hoisted(() => ({ count: 0 }));
vi.mock("../scene/PlanetViewerScene", () => {
  realSceneImports.count++;
  return { default: ({ experience }: { experience: ExperienceDetail }) => <p>Mocked scene: {experience.title}</p> };
});

function FakeScene({ experience }: { experience: ExperienceDetail }) {
  return <p>Fake scene: {experience.title}</p>;
}
const sceneModule = { default: FakeScene };

function deferred<T>() {
  let resolve!: (value: T) => void, reject!: (reason: unknown) => void;
  const promise = new Promise<T>((res, rej) => { resolve = res; reject = rej; });
  return { promise, resolve, reject };
}

let apiCalls: number;
function experienceResponds(respond: () => Response | Promise<Response>) {
  apiCalls = 0;
  server.use(http.get(experienceUrl, () => { apiCalls++; return respond(); }));
}

function renderLauncher(loadScene?: () => Promise<typeof sceneModule>) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: shouldRetry, retryDelay: 0 } } });
  render(<QueryClientProvider client={client}>
    <ExperienceLauncher experience={experienceSummary} {...(loadScene ? { loadScene } : {})} />
  </QueryClientProvider>);
  return userEvent.setup();
}

const frame = () => screen.getByTestId("experience-frame");

beforeEach(() => {
  vi.mocked(hasWebGL2).mockReset().mockReturnValue(true);
  experienceResponds(() => HttpResponse.json(experienceDetail));
});

it("reserves the frame and does nothing until Launch: no WebGL probe, no request, no scene import", async () => {
  const loadScene = vi.fn(() => Promise.resolve(sceneModule));
  renderLauncher(loadScene);

  expect(screen.getByRole("heading", { name: experienceSummary.title })).toBeVisible();
  expect(frame()).toHaveClass("aspect-video");
  expect(within(frame()).getByText(/loads only when you launch it/)).toBeVisible();
  expect(within(frame()).getByRole("button", { name: "Launch experience" })).toBeVisible();
  expect(screen.queryByRole("button", { name: "Close" })).not.toBeInTheDocument();
  await new Promise(resolve => setTimeout(resolve, 20));
  expect(hasWebGL2).not.toHaveBeenCalled();
  expect(loadScene).not.toHaveBeenCalled();
  expect(apiCalls).toBe(0);
});

it("imports the real scene module only after Launch is clicked", async () => {
  const user = renderLauncher(); // the default loader: a dynamic import of the (mocked) scene module
  await new Promise(resolve => setTimeout(resolve, 20));
  expect(realSceneImports.count).toBe(0);

  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  expect(await screen.findByText(`Mocked scene: ${experienceDetail.title}`)).toBeVisible();
  expect(realSceneImports.count).toBe(1);
});

it("on Launch, starts the scene chunk and the experience request in parallel, in the same frame", async () => {
  const chunk = deferred<typeof sceneModule>();
  const response = deferred<Response>();
  experienceResponds(() => response.promise);
  const loadScene = vi.fn(() => chunk.promise);
  const user = renderLauncher(loadScene);
  const reserved = frame();

  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  expect(hasWebGL2).toHaveBeenCalledOnce();
  expect(loadScene).toHaveBeenCalledOnce();
  await waitFor(() => expect(apiCalls).toBe(1)); // requested while the chunk is still pending
  expect(within(reserved).getByRole("status")).toHaveTextContent("Loading visualization…");
  expect(frame()).toBe(reserved);

  response.resolve(HttpResponse.json(experienceDetail));
  await new Promise(resolve => setTimeout(resolve, 20));
  expect(within(reserved).getByText("Loading visualization…")).toBeVisible(); // still waiting for the chunk
  chunk.resolve(sceneModule);

  expect(await within(reserved).findByText(`Fake scene: ${experienceDetail.title}`)).toBeVisible();
  expect(within(reserved).getByText("Hypothesis").parentElement).toHaveTextContent("Evidence: Hypothesis");
  expect(within(reserved).getByText(/^Illustrative visualization\./)).toBeVisible();
  expect(frame()).toBe(reserved);
});

it("shows the static fallback without WebGL 2, and never requests the experience or imports the scene", async () => {
  vi.mocked(hasWebGL2).mockReturnValue(false);
  const loadScene = vi.fn(() => Promise.resolve(sceneModule));
  const user = renderLauncher(loadScene);
  const reserved = frame();

  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  const image = within(reserved).getByRole("img", { name: /illustrative outline of a generic sphere/i });
  expect(image).toBeVisible();
  expect(image.getAttribute("src")).not.toMatch(/^data:/); // a separate asset, not inlined
  expect(within(reserved).getByRole("status")).toHaveTextContent("WebGL 2 isn’t available");
  const caption = image.closest("figure")!.querySelector("figcaption")!;
  expect(caption).toHaveTextContent("◐ Scientific visualization · Illustrative visualization. Shape only; it does not show this world’s real surface, colour or atmosphere.");
  expect(within(caption).getByText("◐")).toHaveAttribute("aria-hidden", "true");
  expect(within(caption).getByText("Scientific visualization")).toBeVisible();
  expect(within(reserved).queryByRole("button", { name: /try again/i })).not.toBeInTheDocument();
  await new Promise(resolve => setTimeout(resolve, 20));
  expect(loadScene).not.toHaveBeenCalled();
  expect(apiCalls).toBe(0);
  expect(frame()).toBe(reserved);
});

it("explains a 404 without retrying, inside the reserved frame", async () => {
  experienceResponds(() => problemResponse(404, EXPERIENCE_NOT_FOUND, "Experience not found"));
  const user = renderLauncher(() => Promise.resolve(sceneModule));
  const reserved = frame();

  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  expect(await within(reserved).findByRole("alert")).toHaveTextContent("no longer available");
  expect(within(reserved).getByRole("img", { name: /illustrative outline/i })).toBeVisible();
  expect(within(reserved).queryByRole("button", { name: /try again/i })).not.toBeInTheDocument();
  expect(apiCalls).toBe(1);
  expect(frame()).toBe(reserved);
});

it.each(["server", "network"])("shows a %s failure after the shared retries, and recovers with Try again", async failure => {
  let recovered = false;
  experienceResponds(() => recovered ? HttpResponse.json(experienceDetail)
    : failure === "network" ? HttpResponse.error() : new HttpResponse(null, { status: 503 }));
  const user = renderLauncher(() => Promise.resolve(sceneModule));
  const reserved = frame();

  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  expect(await within(reserved).findByRole("alert")).toHaveTextContent("The visualization couldn’t be loaded.");
  expect(apiCalls).toBe(3); // one request plus two retries
  expect(frame()).toBe(reserved);
  recovered = true;
  await user.click(within(reserved).getByRole("button", { name: /try again/i }));
  expect(await within(reserved).findByText(`Fake scene: ${experienceDetail.title}`)).toBeVisible();
  expect(screen.getByRole("button", { name: "Close" })).toHaveFocus();
});

it("shows the fallback with Try again when the scene chunk fails to import, and loads it on retry", async () => {
  // React reports errors its boundaries catch through console.error; capture it to keep output clean.
  const consoleError = vi.spyOn(console, "error").mockImplementation(() => {});
  onTestFinished(() => consoleError.mockRestore());
  const loadScene = vi.fn()
    .mockRejectedValueOnce(new TypeError("Failed to fetch dynamically imported module"))
    .mockResolvedValue(sceneModule);
  const user = renderLauncher(loadScene);
  const reserved = frame();

  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  expect(await within(reserved).findByRole("alert")).toHaveTextContent("The interactive view couldn’t be loaded.");
  expect(within(reserved).getByRole("img", { name: /illustrative outline/i })).toBeVisible();
  expect(frame()).toBe(reserved);
  await user.click(within(reserved).getByRole("button", { name: /try again/i }));

  expect(await within(reserved).findByText(`Fake scene: ${experienceDetail.title}`)).toBeVisible();
  expect(loadScene).toHaveBeenCalledTimes(2);
  expect(apiCalls).toBe(1); // the experience itself was not refetched
});

it("moves focus to Close on Launch and back to Launch on Close, from the scene and from an error", async () => {
  const user = renderLauncher(() => Promise.resolve(sceneModule));

  await user.click(screen.getByRole("button", { name: "Launch experience" }));
  await screen.findByText(`Fake scene: ${experienceDetail.title}`);
  expect(screen.getByRole("button", { name: "Close" })).toHaveFocus();
  await user.click(screen.getByRole("button", { name: "Close" }));
  expect(screen.getByRole("button", { name: "Launch experience" })).toHaveFocus();
  expect(screen.queryByText(/Fake scene/)).not.toBeInTheDocument();

  vi.mocked(hasWebGL2).mockReturnValue(false);
  await user.keyboard("{Enter}");
  expect(screen.getByRole("button", { name: "Close" })).toHaveFocus();
  await user.keyboard("{Enter}");
  expect(screen.getByRole("button", { name: "Launch experience" })).toHaveFocus();
});
