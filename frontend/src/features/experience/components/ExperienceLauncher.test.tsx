import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { act, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { useEffect } from "react";
import { createPortal } from "react-dom";
import { createMemoryRouter, RouterProvider } from "react-router";
import { beforeEach, expect, it, onTestFinished, vi } from "vitest";
import { shouldRetry } from "../../../lib/queryClient";
import { experienceDetail, experienceSummary, experienceUrl } from "../../../test/experienceFixtures";
import { server } from "../../../test/msw/server";
import { stubReducedMotion } from "../../../test/reducedMotion";
import { problemResponse } from "../../../test/searchFixtures";
import { EXPERIENCE_NOT_FOUND } from "../api";
import type { ExperienceSceneProps } from "../types";
import { hasWebGL2 } from "../webgl";
import { ExperienceLauncher } from "./ExperienceLauncher";

// jsdom has no WebGL: the probe and the scene module are both replaced.
vi.mock("../webgl", () => ({ hasWebGL2: vi.fn() }));
const realSceneImports = vi.hoisted(() => ({ count: 0 }));
vi.mock("../scene/PlanetViewerScene", () => {
  realSceneImports.count++;
  return { default: () => <p>Mocked scene</p> };
});

// Records each render's props, so a test can call the callbacks the launcher passed to the scene.
const fakeSceneRender = vi.fn<(props: ExperienceSceneProps) => void>();
function FakeScene(props: ExperienceSceneProps) {
  fakeSceneRender(props);
  const { onReady } = props;
  useEffect(onReady, [onReady]);
  return <>
    <p>Fake scene</p>
    {props.controlsSlot && createPortal(<button type="button">Fake control</button>, props.controlsSlot)}
  </>;
}
const sceneModule = { default: FakeScene };
const loadsScene = () => vi.fn(() => Promise.resolve(sceneModule));

function deferred<T>() {
  let resolve!: (value: T) => void;
  const promise = new Promise<T>(res => { resolve = res; });
  return { promise, resolve };
}

let apiCalls: number;
function experienceResponds(respond: () => Response | Promise<Response>) {
  apiCalls = 0;
  server.use(http.get(experienceUrl, () => { apiCalls++; return respond(); }));
}

function renderStage({ loadScene, at = "/topic/world", showEvidence }: {
  loadScene?: () => Promise<typeof sceneModule>; at?: string; showEvidence?: boolean;
} = {}) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: shouldRetry, retryDelay: 0 } } });
  const stage = <main><ExperienceLauncher experience={experienceSummary} facts={<p>Fact beside the planet</p>} companion={<p>Companion</p>}
    {...(loadScene ? { loadScene } : {})} {...(showEvidence === undefined ? {} : { showEvidence })}><h1>World</h1></ExperienceLauncher></main>;
  const router = createMemoryRouter([
    { path: "/topic/world", element: <><header><input aria-label="Site search" /></header>{stage}</> },
    { path: "*", element: <p>Another page</p> },
  ], { initialEntries: ["/before", at], initialIndex: 1 });
  const view = render(<QueryClientProvider client={client}><RouterProvider router={router} /></QueryClientProvider>);
  return Object.assign(userEvent.setup(), { router, ...view });
}

const enterButton = () => screen.getByRole("button", { name: "Enter observatory" });
const surface = () => screen.getByRole("application", { name: `3D view of ${experienceSummary.title}` });
const stage = () => document.querySelector(".world-stage")!;
const poster = () => screen.getByRole("img", { name: /imagined rocky world/ });
const pause = () => new Promise(resolve => setTimeout(resolve, 20));

beforeEach(() => {
  fakeSceneRender.mockClear();
  vi.mocked(hasWebGL2).mockReset().mockReturnValue(true);
  experienceResponds(() => HttpResponse.json(experienceDetail));
});

it("opens on one stage: the title, the planet's picture and the values together, with nothing else loaded", async () => {
  const loadScene = loadsScene();
  renderStage({ loadScene });

  for (const part of [screen.getByRole("heading", { name: "World" }), poster(), screen.getByText("Fact beside the planet"), enterButton()]) {
    expect(stage()).toContainElement(part);
  }
  expect(screen.queryByRole("application")).not.toBeInTheDocument();
  await pause();
  expect(hasWebGL2).not.toHaveBeenCalled();
  expect(loadScene).not.toHaveBeenCalled();
  expect(apiCalls).toBe(0);
});

it("says at all times that the planet is an artist's impression, and what it does not show", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  const caption = () => screen.getByText("Artist’s impression.").closest("p");
  const words = "Artist’s impression. The surface is invented, and so are its light, its slow turn and the astronaut. It is not an observation, and it does not show this world’s real surface, colour, atmosphere or rotation.";
  expect(caption()).toHaveTextContent(words);
  await user.click(enterButton());
  await screen.findByText("Fake scene");
  expect(caption()).toHaveTextContent(words);
});

it("imports the real scene module only on entering", async () => {
  const user = renderStage(); // the default loader: a dynamic import of the (mocked) scene module
  await pause();
  expect(realSceneImports.count).toBe(0);
  await user.click(enterButton());
  expect(await screen.findByText("Mocked scene")).toBeInTheDocument();
  expect(realSceneImports.count).toBe(1);
});

it("on entering, loads the scene and the experience together and keeps the poster until the scene has drawn", async () => {
  const chunk = deferred<typeof sceneModule>();
  const loadScene = vi.fn(() => chunk.promise);
  const user = renderStage({ loadScene });
  const picture = poster();

  await user.click(enterButton());

  expect(hasWebGL2).toHaveBeenCalledOnce();
  expect(loadScene).toHaveBeenCalledOnce();
  await waitFor(() => expect(apiCalls).toBe(1)); // requested while the chunk is still pending
  expect(screen.getByRole("status")).toHaveTextContent("Loading visualization…");
  expect(poster()).toBe(picture);
  expect(stage()).not.toHaveAttribute("data-live");

  chunk.resolve(sceneModule);
  await screen.findByText("Fake scene");
  await waitFor(() => expect(stage()).toHaveAttribute("data-live"));
  expect(poster()).toBe(picture); // the same element: the scene stands its planet on it
  expect(screen.getByRole("status")).toHaveTextContent("The planet is ready to explore.");
  expect(fakeSceneRender.mock.lastCall![0].poster).toBe(picture.parentElement);
  expect(fakeSceneRender.mock.lastCall![0].surface).toBe(surface());
});

it("shows the experience's own description and evidence label, from the API", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  expect((await screen.findByText("Hypothesis")).parentElement).toHaveTextContent("Evidence for this view: Hypothesis");
  expect(screen.getByText(experienceDetail.description!)).toBeVisible();
  expect(surface()).toHaveAccessibleDescription(expect.stringContaining(experienceDetail.description!));
});

it("hides the evidence label only when showEvidence is false (the local demo's option)", async () => {
  const user = renderStage({ loadScene: loadsScene(), showEvidence: false });
  await user.click(enterButton());
  await screen.findByText(experienceDetail.description!);
  expect(screen.queryByText("Hypothesis")).not.toBeInTheDocument();
});

it("names every way to move the planet, and shows no button that does it", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  await screen.findByText("Fake scene");
  expect(surface()).toHaveAccessibleDescription(expect.stringMatching(/Drag to turn, scroll to zoom.*arrows turn, \+ and − zoom, R resets, Esc leaves/));
  expect(within(screen.getByRole("main")).getAllByRole("button").map(button => button.textContent)).toEqual(["Close", "Fake control"]);
});

it("moves the focus to the planet on entering and back to the button on closing", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  expect(surface()).toHaveFocus();
  await user.click(screen.getByRole("button", { name: "Close" }));
  expect(enterButton()).toHaveFocus();
  expect(screen.queryByText("Fake scene")).not.toBeInTheDocument();
  expect(stage()).not.toHaveAttribute("data-live");
});

it("closes on Escape anywhere on the page, but not from the site's search above it", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  await user.click(screen.getByRole("textbox", { name: "Site search" }));
  await user.keyboard("{Escape}");
  expect(surface()).toBeInTheDocument();
  act(() => surface().focus());
  await user.keyboard("{Escape}");
  await waitFor(() => expect(enterButton()).toHaveFocus());
});

it("has its own address: Back leaves it, Close goes back rather than adding a step", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  expect(user.router.state.location.search).toBe("?view=observatory");
  await act(() => user.router.navigate(-1));
  expect(user.router.state.location.search).toBe("");
  expect(enterButton()).toHaveFocus();

  await user.click(enterButton());
  await user.click(screen.getByRole("button", { name: "Close" }));
  await waitFor(() => expect(user.router.state.location.search).toBe(""));
  await act(() => user.router.navigate(-1));
  expect(user.router.state.location.pathname).toBe("/before"); // one step back from the topic, not into the planet
});

it("opens entered from a shared address, without taking the focus, and closes in place", async () => {
  const user = renderStage({ loadScene: loadsScene(), at: "/topic/world?view=observatory&from=x" });
  expect(await screen.findByText("Fake scene")).toBeInTheDocument();
  expect(surface()).not.toHaveFocus();
  await user.click(screen.getByRole("button", { name: "Close" }));
  expect(user.router.state.location).toMatchObject({ pathname: "/topic/world", search: "?from=x" });
  expect(enterButton()).toHaveFocus();
});

it.each([
  ["without WebGL 2", /WebGL 2 isn’t available/, () => { vi.mocked(hasWebGL2).mockReturnValue(false); }, 1],
  ["with reduced motion", /set to reduce motion/, () => { stubReducedMotion(true); }, 0],
])("%s, keeps the still picture, says why, and loads nothing", async (_, message, arrange, probes) => {
  arrange();
  const loadScene = loadsScene();
  const user = renderStage({ loadScene });
  await user.click(enterButton());

  expect(screen.getByRole("status")).toHaveTextContent(message);
  expect(poster()).toBeVisible();
  expect(screen.getByRole("button", { name: "Close" })).toHaveFocus();
  expect(screen.queryByRole("application")).not.toBeInTheDocument();
  expect(screen.queryByRole("button", { name: "Try again" })).not.toBeInTheDocument();
  await pause();
  expect(hasWebGL2).toHaveBeenCalledTimes(probes);
  expect(loadScene).not.toHaveBeenCalled();
  expect(apiCalls).toBe(0);
});

it("reads the motion preference at the moment of entering, even before the browser has reported a change", async () => {
  const motion = stubReducedMotion(false);
  const loadScene = loadsScene();
  const user = renderStage({ loadScene });
  motion.set(true, { notify: false }); // changed, but the change event has not fired yet
  await user.click(enterButton());
  expect(screen.getByRole("status")).toHaveTextContent("reduce motion");
  await pause();
  expect(loadScene).not.toHaveBeenCalled();
});

it("goes back to the still picture when reduced motion is turned on, and to the scene when it is turned off", async () => {
  const motion = stubReducedMotion(false);
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  await screen.findByText("Fake scene");
  act(() => motion.set(true));
  expect(screen.queryByText("Fake scene")).not.toBeInTheDocument(); // unmounted: its GPU resources go
  expect(stage()).not.toHaveAttribute("data-live");
  expect(screen.getByRole("status")).toHaveTextContent("reduce motion");
  act(() => motion.set(false));
  expect(await screen.findByText("Fake scene")).toBeInTheDocument();
  expect(apiCalls).toBe(1);
});

it("explains a 404 without offering to try again", async () => {
  experienceResponds(() => problemResponse(404, EXPERIENCE_NOT_FOUND, "Experience not found"));
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  expect(await screen.findByRole("alert")).toHaveTextContent("no longer available");
  expect(screen.queryByRole("button", { name: "Try again" })).not.toBeInTheDocument();
  expect(poster()).toBeVisible();
  expect(apiCalls).toBe(1);
});

it.each(["server", "network"])("shows a %s failure after the shared retries, and recovers with Try again", async failure => {
  let recovered = false;
  experienceResponds(() => recovered ? HttpResponse.json(experienceDetail)
    : failure === "network" ? HttpResponse.error() : new HttpResponse(null, { status: 503 }));
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  expect(await screen.findByRole("alert")).toHaveTextContent("The visualization couldn’t be loaded.");
  expect(apiCalls).toBe(3); // one request plus two retries
  recovered = true;
  await user.click(screen.getByRole("button", { name: "Try again" }));
  expect(await screen.findByText(experienceDetail.description!)).toBeVisible();
  expect(screen.queryByRole("alert")).not.toBeInTheDocument();
  expect(screen.getByRole("button", { name: "Close" })).toHaveFocus();
});

it("says when the scene cannot be loaded, and loads it on Try again", async () => {
  // React reports errors its boundaries catch through console.error; capture it to keep output clean.
  const consoleError = vi.spyOn(console, "error").mockImplementation(() => {});
  onTestFinished(() => consoleError.mockRestore());
  const loadScene = vi.fn()
    .mockRejectedValueOnce(new TypeError("Failed to fetch dynamically imported module"))
    .mockResolvedValue(sceneModule);
  const user = renderStage({ loadScene });
  await user.click(enterButton());
  expect(await screen.findByRole("alert")).toHaveTextContent("The interactive view couldn’t be loaded.");
  await user.click(screen.getByRole("button", { name: "Try again" }));
  expect(await screen.findByText("Fake scene")).toBeInTheDocument();
  expect(loadScene).toHaveBeenCalledTimes(2);
  expect(apiCalls).toBe(1); // the experience itself was not refetched
});

it("goes back to the still picture when the WebGL context is lost, and rebuilds the scene on Try again", async () => {
  const loadScene = loadsScene();
  const user = renderStage({ loadScene });
  await user.click(enterButton());
  await screen.findByText("Fake scene");
  act(() => fakeSceneRender.mock.lastCall![0].onContextLost());
  expect(screen.getByRole("alert")).toHaveTextContent("The interactive view stopped working.");
  expect(screen.queryByText("Fake scene")).not.toBeInTheDocument();
  expect(stage()).not.toHaveAttribute("data-live");
  await user.click(screen.getByRole("button", { name: "Try again" }));
  expect(await screen.findByText("Fake scene")).toBeInTheDocument();
  expect(loadScene).toHaveBeenCalledTimes(2); // a fresh scene, with a fresh WebGL context
  expect(screen.queryByRole("alert")).not.toBeInTheDocument();
});

it("lets the page know how close the planet is, for the words around it", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  await user.click(enterButton());
  await screen.findByText("Fake scene");
  expect(stage()).toHaveAttribute("data-stance", "home");
  act(() => fakeSceneRender.mock.lastCall![0].onStance("near"));
  expect(stage()).toHaveAttribute("data-stance", "near");
});

it("takes one step for several presses: Close and Escape together leave the planet, not the page", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  const enter = enterButton();
  act(() => { enter.click(); enter.click(); });
  await screen.findByText("Fake scene");
  const close = screen.getByRole("button", { name: "Close" });
  act(() => { close.click(); close.click(); fireEvent.keyDown(document.body, { key: "Escape" }); });
  await waitFor(() => expect(enterButton()).toHaveFocus());
  await pause();
  expect(user.router.state.location).toMatchObject({ pathname: "/topic/world", search: "" });
  await act(() => user.router.navigate(-1));
  expect(user.router.state.location.pathname).toBe("/before");
});

it("does not take a held key for more presses, in or out", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  // A browser clicks a button again for every repeat of Enter, unless the key press is refused.
  expect(fireEvent.keyDown(enterButton(), { key: "Enter" })).toBe(true);
  expect(fireEvent.keyDown(enterButton(), { key: "Enter", repeat: true })).toBe(false);
  await user.click(enterButton());
  await screen.findByText("Fake scene");
  fireEvent.keyDown(surface(), { key: "Escape", repeat: true }); // Escape held since before, for something else
  await pause();
  expect(user.router.state.location.search).toBe("?view=observatory");
  expect(fireEvent.keyDown(screen.getByRole("button", { name: "Close" }), { key: "Enter", repeat: true })).toBe(false);
  expect(fireEvent.keyDown(surface(), { key: "ArrowLeft", repeat: true })).toBe(true); // but the planet goes on turning
});

it("does not go straight back in when Enter is pressed twice on Close", async () => {
  const user = renderStage({ loadScene: loadsScene() });
  const longer = () => new Promise(resolve => setTimeout(resolve, 450)); // than the two halves of a double press
  await user.click(enterButton());
  await screen.findByText("Fake scene");
  await longer();
  act(() => screen.getByRole("button", { name: "Close" }).focus());
  await user.keyboard("{Enter}");
  await waitFor(() => expect(enterButton()).toHaveFocus());
  await user.keyboard("{Enter}"); // the second press now lands on Enter observatory
  await pause();
  expect(user.router.state.location.search).toBe("");
  await longer();
  await user.keyboard("{Enter}"); // meant this time
  expect(user.router.state.location.search).toBe("?view=observatory");
});
