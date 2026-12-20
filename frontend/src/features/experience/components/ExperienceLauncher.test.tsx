import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { act, render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { createPortal } from "react-dom";
import { beforeEach, expect, it, onTestFinished, vi } from "vitest";
import { shouldRetry } from "../../../lib/queryClient";
import { experienceDetail, experienceSummary, experienceUrl } from "../../../test/experienceFixtures";
import { server } from "../../../test/msw/server";
import { stubReducedMotion } from "../../../test/reducedMotion";
import { problemResponse } from "../../../test/searchFixtures";
import { EXPERIENCE_NOT_FOUND } from "../api";
import type { ExperienceDetail, ExperienceSceneProps } from "../types";
import { hasWebGL2 } from "../webgl";
import { ExperienceLauncher } from "./ExperienceLauncher";

// jsdom has no WebGL: the probe and the scene module are both replaced.
vi.mock("../webgl", () => ({ hasWebGL2: vi.fn() }));
const realSceneImports = vi.hoisted(() => ({ count: 0 }));
vi.mock("../scene/PlanetViewerScene", () => {
  realSceneImports.count++;
  return { default: ({ experience }: { experience: ExperienceDetail }) => <p>Mocked scene: {experience.title}</p> };
});

// Records each render's props, so a test can call the callbacks the launcher passed to the scene.
const fakeSceneRender = vi.fn<(props: ExperienceSceneProps) => void>();
function FakeScene(props: ExperienceSceneProps) {
  fakeSceneRender(props);
  return <>
    <p>Fake scene: {props.experience.title}</p>
    {props.controlsSlot && createPortal(<button type="button">Fake control</button>, props.controlsSlot)}
  </>;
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
  expect(frame()).toBe(reserved);
});

it("hides the evidence badge only when showEvidence is false (the local demo's option), leaving the caption", async () => {
  const user = userEvent.setup();
  render(<QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>
    <ExperienceLauncher experience={experienceSummary} showEvidence={false} loadScene={() => Promise.resolve(sceneModule)} />
  </QueryClientProvider>);
  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  await screen.findByText(`Fake scene: ${experienceDetail.title}`);
  expect(screen.queryByText(/Evidence:/)).not.toBeInTheDocument();
  expect(screen.queryByText("Hypothesis")).not.toBeInTheDocument();
  expect(screen.getByText(/Illustrative visualization\. Shape only/)).toBeVisible();
});

it("shows the evidence badge by default and with showEvidence true", async () => {
  for (const props of [{}, { showEvidence: true }]) {
    const user = userEvent.setup();
    const { unmount } = render(<QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>
      <ExperienceLauncher experience={experienceSummary} loadScene={() => Promise.resolve(sceneModule)} {...props} />
    </QueryClientProvider>);
    await user.click(screen.getByRole("button", { name: "Launch experience" }));
    await screen.findByText(`Fake scene: ${experienceDetail.title}`);
    expect(screen.getByText("Hypothesis").parentElement).toHaveTextContent("Evidence: Hypothesis");
    unmount();
  }
});

it("captions the open viewer with its image class and the disclaimer, below the canvas on phones", async () => {
  const user = renderLauncher(() => Promise.resolve(sceneModule));
  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  const figure = (await within(frame()).findByText(`Fake scene: ${experienceDetail.title}`)).closest("figure")!;
  const caption = figure.querySelector("figcaption")!;
  // Visual Guide §14.3: the same image class and wording as the static fallback's caption.
  expect(caption).toHaveTextContent("◐ Scientific visualization · Illustrative visualization. Shape only; it does not show this world’s real surface, colour or atmosphere.");
  expect(within(caption).getByText("◐")).toHaveAttribute("aria-hidden", "true");
  expect(within(caption).getByText("Scientific visualization")).toBeVisible();
  // jsdom applies no CSS, so check the layout contract: a canvas row and a caption row on phones,
  // the caption laid over the frame only from sm, where it no longer reaches the sphere.
  expect(figure).toHaveClass("grid", "grid-rows-[minmax(0,1fr)_auto]", "sm:block");
  expect(caption).toHaveClass("sm:absolute", "sm:bottom-0");
  expect(caption).not.toHaveClass("absolute");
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
  // jsdom applies no CSS, so check the layout contract that keeps a phone-height frame readable: tighter text
  // below sm, and "safe" centring with scrolling, so overflow never cuts off the top or the message.
  expect(caption.closest("figure")).toHaveClass("justify-center-safe", "overflow-y-auto", "max-sm:p-2");
  expect(caption).toHaveClass("max-sm:text-xs");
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

it("reserves the control row below the frame from Launch, before the scene arrives, and removes it on Close", async () => {
  const chunk = deferred<typeof sceneModule>();
  const user = renderLauncher(() => chunk.promise);
  expect(screen.queryByTestId("experience-controls")).not.toBeInTheDocument();

  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  const row = screen.getByTestId("experience-controls");
  expect(row).toBeEmptyDOMElement();
  expect(row).toHaveClass("min-h-[4.5rem]", "max-[358px]:min-h-[7.75rem]", "md:min-h-11"); // the height the scene's controls take, reserved
  expect(frame().compareDocumentPosition(row) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  chunk.resolve(sceneModule);

  expect(await within(row).findByRole("button", { name: "Fake control" })).toBeVisible();
  expect(screen.getByTestId("experience-controls")).toBe(row);
  expect(within(frame()).queryByRole("button", { name: "Fake control" })).not.toBeInTheDocument();
  await user.click(screen.getByRole("button", { name: "Close" }));
  expect(screen.queryByTestId("experience-controls")).not.toBeInTheDocument();
});

it("with reduced motion, Launch shows the static illustration and loads nothing: no probe, request or scene", async () => {
  stubReducedMotion(true);
  const loadScene = vi.fn(() => Promise.resolve(sceneModule));
  const user = renderLauncher(loadScene);
  const reserved = frame();

  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  const image = within(reserved).getByRole("img", { name: /illustrative outline of a generic sphere/i });
  expect(image).toBeVisible();
  expect(image.closest("figure")!.querySelector("figcaption")).toHaveTextContent("◐ Scientific visualization · Illustrative visualization.");
  expect(within(reserved).getByRole("status")).toHaveTextContent("Your device is set to reduce motion, so a static illustration is shown instead of the interactive view.");
  expect(within(reserved).queryByRole("button", { name: /try again/i })).not.toBeInTheDocument();
  expect(screen.queryByTestId("experience-controls")).not.toBeInTheDocument();
  expect(screen.getByRole("button", { name: "Close" })).toHaveFocus();
  await new Promise(resolve => setTimeout(resolve, 20));
  expect(hasWebGL2).not.toHaveBeenCalled();
  expect(loadScene).not.toHaveBeenCalled();
  expect(apiCalls).toBe(0);
  expect(frame()).toBe(reserved);

  await user.click(screen.getByRole("button", { name: "Close" }));
  expect(screen.getByRole("button", { name: "Launch experience" })).toHaveFocus();
});

it("reads the motion preference at the moment of Launch, even before the browser has reported a change", async () => {
  const motion = stubReducedMotion(false);
  const loadScene = vi.fn(() => Promise.resolve(sceneModule));
  const user = renderLauncher(loadScene);

  motion.set(true, { notify: false }); // changed, but the change event has not fired yet
  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  expect(within(frame()).getByRole("status")).toHaveTextContent("reduce motion");
  await new Promise(resolve => setTimeout(resolve, 20));
  expect(hasWebGL2).not.toHaveBeenCalled();
  expect(loadScene).not.toHaveBeenCalled();
  expect(apiCalls).toBe(0);

  await user.click(screen.getByRole("button", { name: "Close" }));
  motion.set(false, { notify: false });
  await user.click(screen.getByRole("button", { name: "Launch experience" }));

  expect(await within(frame()).findByText(`Fake scene: ${experienceDetail.title}`)).toBeVisible();
});

it("replaces an open viewer with the static illustration when reduced motion is turned on, and restores it when turned off", async () => {
  const motion = stubReducedMotion(false);
  const loadScene = vi.fn(() => Promise.resolve(sceneModule));
  const user = renderLauncher(loadScene);
  const reserved = frame();
  await user.click(screen.getByRole("button", { name: "Launch experience" }));
  await within(reserved).findByText(`Fake scene: ${experienceDetail.title}`);

  act(() => motion.set(true));

  expect(within(reserved).queryByText(/Fake scene/)).not.toBeInTheDocument(); // unmounted: its GPU resources go
  expect(within(reserved).getByRole("img", { name: /illustrative outline/i })).toBeVisible();
  expect(within(reserved).getByRole("status")).toHaveTextContent("reduce motion");
  expect(screen.getByRole("button", { name: "Close" })).toHaveFocus();

  act(() => motion.set(false));

  expect(await within(reserved).findByText(`Fake scene: ${experienceDetail.title}`)).toBeVisible();
  expect(loadScene).toHaveBeenCalledOnce();
  expect(apiCalls).toBe(1);
  expect(frame()).toBe(reserved);
});

it("shows the fallback with Try again when the WebGL context is lost, and rebuilds the scene on retry", async () => {
  const loadScene = vi.fn(() => Promise.resolve(sceneModule));
  const user = renderLauncher(loadScene);
  const reserved = frame();
  await user.click(screen.getByRole("button", { name: "Launch experience" }));
  await within(reserved).findByText(`Fake scene: ${experienceDetail.title}`);

  act(() => fakeSceneRender.mock.lastCall![0].onContextLost());

  expect(within(reserved).getByRole("alert")).toHaveTextContent("The interactive view stopped working.");
  expect(within(reserved).getByRole("img", { name: /illustrative outline/i })).toBeVisible();
  expect(within(reserved).queryByText(/Fake scene/)).not.toBeInTheDocument();
  expect(frame()).toBe(reserved);
  await user.click(within(reserved).getByRole("button", { name: /try again/i }));

  expect(await within(reserved).findByText(`Fake scene: ${experienceDetail.title}`)).toBeVisible();
  expect(within(reserved).queryByRole("alert")).not.toBeInTheDocument();
  expect(loadScene).toHaveBeenCalledTimes(2); // a fresh scene, with a fresh WebGL context
  expect(apiCalls).toBe(1);
  expect(screen.getByRole("button", { name: "Close" })).toHaveFocus();
});
