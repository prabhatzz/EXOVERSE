import { act, fireEvent, render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import type { ReactNode, Ref } from "react";
import { PerspectiveCamera } from "three";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import type { ExperienceSceneProps } from "../types";
import PlanetViewerScene from "./PlanetViewerScene";
import { HOME } from "./viewControls";

// jsdom has no WebGL. The canvas is a stand-in that gives the scene a real camera; the planet and the stars,
// which are only drawing, are left out. The camera, its controls and the buttons are the real ones.
const r3f = vi.hoisted(() => ({
  camera: null as unknown, props: {} as Record<string, unknown>, invalidate: vi.fn(),
  frame: null as ((state: unknown, seconds: number) => void) | null,
}));
vi.mock("@react-three/fiber", async () => {
  const { createContext, useContext, useState } = await import("react");
  const Element = createContext<HTMLCanvasElement | null>(null);
  return {
    Canvas: ({ ref, children, ...props }: { ref: Ref<HTMLCanvasElement>; children: ReactNode }) => {
      const [element, setElement] = useState<HTMLCanvasElement | null>(null);
      r3f.props = props;
      return <><canvas ref={node => {
        setElement(node);
        if (typeof ref === "function") ref(node); else if (ref) ref.current = node;
      }} />{element && <Element value={element}>{children}</Element>}</>;
    },
    useThree: (select: (state: unknown) => unknown) => {
      const domElement = useContext(Element);
      return select({ camera: r3f.camera, gl: { domElement }, invalidate: r3f.invalidate, size: SIZE });
    },
    useFrame: (callback: typeof r3f.frame) => { r3f.frame = callback; },
  };
});
const SIZE = { width: 1000, height: 800 };
vi.mock("./Backdrop", () => ({ Backdrop: () => null }));
const model = vi.hoisted(() => ({ prepared: true, finish: () => {} }));
vi.mock("./PlanetModel", async () => {
  const { useEffect } = await import("react");
  return { PlanetModel: ({ onPrepared }: { onPrepared: () => void }) => {
    useEffect(() => { model.finish = onPrepared; if (model.prepared) onPrepared(); }, [onPrepared]);
    return null;
  } };
});

let page: { poster: HTMLElement; surface: HTMLElement; slot: HTMLElement };
const camera = () => r3f.camera as PerspectiveCamera;
// In jsdom <group>, which turns the planet, is an unknown HTML element, so it is given the one property it needs.
const planet = () => document.querySelector("group") as unknown as { rotation: { y: number } };
const frames = (count: number) => act(() => { planet().rotation ??= { y: 0 }; for (let i = 0; i < count; i++) r3f.frame!(null, 0.05); });

beforeEach(() => {
  r3f.camera = new PerspectiveCamera(30);
  model.prepared = true;
  r3f.invalidate.mockClear();
  vi.spyOn(console, "error").mockImplementation(() => {}); // React does not know <mesh> outside a real Canvas
  const make = () => document.body.appendChild(document.createElement("div"));
  page = { poster: make(), surface: make(), slot: make() };
  page.surface.tabIndex = 0;
  page.poster.getBoundingClientRect = () => new DOMRect(300, 100, 600, 600);
});
afterEach(() => {
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
  Object.values(page).forEach(element => element.remove());
});

function renderScene() {
  const handlers = { onReady: vi.fn(), onStance: vi.fn<ExperienceSceneProps["onStance"]>(), onContextLost: vi.fn() };
  const view = render(<PlanetViewerScene poster={page.poster} surface={page.surface} controlsSlot={page.slot} {...handlers} />);
  return { ...view, ...handlers };
}

it("draws on demand, at a capped pixel ratio, on a canvas that takes no input and is not announced", () => {
  renderScene();
  expect(r3f.props).toMatchObject({
    frameloop: "demand", dpr: [1, 2], gl: { powerPreference: "default" }, "aria-hidden": "true", style: { pointerEvents: "none" },
  });
});

it("stands the planet where the poster is", () => {
  renderScene();
  // The poster's centre is (600, 400) on a 1000 × 800 canvas: the lens is shifted by the difference.
  expect(camera().view).toMatchObject({ fullWidth: 1000, fullHeight: 800, offsetX: -100, offsetY: 0 });
});

it("shows no view controls but Pause motion: no arrows and no zoom buttons", () => {
  renderScene();
  expect(within(page.slot).getAllByRole("button").map(button => button.textContent)).toEqual(["Pause motion"]);
});

it("offers Reset view only once the visitor has moved the planet, and hands the focus back to it", async () => {
  const { onStance } = renderScene();
  const user = userEvent.setup();
  act(() => page.surface.focus());
  await user.keyboard("{ArrowLeft}");
  expect(onStance).toHaveBeenLastCalledWith("turned");

  await user.click(screen.getByRole("button", { name: "Reset view" }));

  expect(onStance).toHaveBeenLastCalledWith("home");
  expect(page.surface).toHaveFocus();
  expect(screen.queryByRole("button", { name: "Reset view" })).not.toBeInTheDocument();
  frames(200);
  expect(camera().position.distanceTo(HOME)).toBeLessThan(0.01);
});

it("stops drawing when motion is paused, and starts again on resume", async () => {
  renderScene();
  const user = userEvent.setup();
  await user.click(screen.getByRole("button", { name: "Pause motion" }));
  frames(300);
  r3f.invalidate.mockClear();
  frames(1);
  expect(r3f.invalidate).not.toHaveBeenCalled();

  const angle = planet().rotation.y;
  await user.click(screen.getByRole("button", { name: "Resume motion" }));
  frames(200); // ten seconds: long enough at rest for the slow turn to start again
  expect(r3f.invalidate).toHaveBeenCalled();
  expect(planet().rotation.y).toBeGreaterThan(angle + 0.05);
});

it("draws nothing while the planet is off the screen", () => {
  let report!: (entries: { isIntersecting: boolean }[]) => void;
  const disconnect = vi.fn();
  vi.stubGlobal("IntersectionObserver", class {
    constructor(callback: typeof report) { report = callback; }
    observe() {}
    disconnect = disconnect;
  });
  const { unmount } = renderScene();
  act(() => report([{ isIntersecting: false }]));
  expect(r3f.props.frameloop).toBe("never");
  act(() => report([{ isIntersecting: true }]));
  expect(r3f.props.frameloop).toBe("demand");
  unmount();
  expect(disconnect).toHaveBeenCalledOnce();
});

it("draws nothing behind the poster while the planet is being prepared, and says when it has drawn it", async () => {
  model.prepared = false;
  const { onReady } = renderScene();
  expect(r3f.props.frameloop).toBe("never");

  act(() => model.finish());
  expect(r3f.props.frameloop).toBe("demand");
  await new Promise(resolve => setTimeout(resolve, 60));
  expect(onReady).not.toHaveBeenCalled(); // prepared is not drawn

  frames(3);
  await vi.waitFor(() => expect(onReady).toHaveBeenCalledOnce());
});

it("reports a lost WebGL context to the launcher, and stops listening once unmounted", () => {
  const { container, onContextLost, unmount } = renderScene();
  const canvas = container.querySelector("canvas")!;
  fireEvent(canvas, new Event("webglcontextlost"));
  expect(onContextLost).toHaveBeenCalledOnce();
  unmount();
  fireEvent(canvas, new Event("webglcontextlost"));
  expect(onContextLost).toHaveBeenCalledOnce();
});

it("leaves no listener behind, however often it is opened and closed", () => {
  const live = new Set<string>();
  const ids = new WeakMap<object, number>();
  let last = 0;
  const id = (value: object) => { if (!ids.has(value)) ids.set(value, ++last); return ids.get(value)!; };
  const watched = (target: EventTarget) => target === page.surface || target === document || target === window;
  const key = (target: EventTarget, type: string, listener: object, options?: boolean | EventListenerOptions) =>
    `${id(target)}|${type}|${id(listener)}|${typeof options === "boolean" ? options : Boolean(options?.capture)}`;
  const { addEventListener: add, removeEventListener: remove } = EventTarget.prototype;
  vi.spyOn(EventTarget.prototype, "addEventListener").mockImplementation(function (this: EventTarget, type, listener, options) {
    if (listener && watched(this)) live.add(key(this, type, listener, options));
    add.call(this, type, listener, options);
  });
  vi.spyOn(EventTarget.prototype, "removeEventListener").mockImplementation(function (this: EventTarget, type, listener, options) {
    if (listener && watched(this)) live.delete(key(this, type, listener, options));
    remove.call(this, type, listener, options);
  });
  for (let round = 0; round < 3; round++) {
    const { unmount } = renderScene();
    expect(live.size).toBeGreaterThan(5);
    unmount();
    expect([...live]).toEqual([]);
    expect(page.slot).toBeEmptyDOMElement();
  }
});
