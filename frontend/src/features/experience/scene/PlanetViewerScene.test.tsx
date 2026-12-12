import { fireEvent, render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import type { ReactNode, Ref } from "react";
import { PerspectiveCamera, Spherical } from "three";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { experienceDetail } from "../../../test/experienceFixtures";
import type { ExperienceDetail } from "../types";
import PlanetViewerScene from "./PlanetViewerScene";
import { INITIAL_POSITION, ROTATE_STEP, ZOOM_FACTOR } from "./viewControls";

// jsdom has no WebGL, so React Three Fiber is replaced. The stand-in <Canvas> renders a plain <canvas>
// and gives its children a real camera and that element, so the scene's real OrbitControls, buttons and
// listeners run against them. Nothing here draws a pixel: real rendering is a browser check (README).
const r3f = vi.hoisted(() => ({ props: {} as Record<string, unknown>, cameras: [] as PerspectiveCamera[], invalidate: vi.fn() }));
vi.mock("@react-three/fiber", async () => {
  const React = await import("react");
  const { PerspectiveCamera } = await import("three");
  type State = { camera: PerspectiveCamera; gl: { domElement: HTMLCanvasElement }; invalidate: () => void };
  const Three = React.createContext<State | null>(null);
  function Canvas({ ref, children, frameloop, dpr, flat, camera, gl, ...dom }:
    { ref?: Ref<HTMLCanvasElement>; children?: ReactNode; [prop: string]: unknown }) {
    r3f.props = { frameloop, dpr, flat, camera, gl };
    const [state, setState] = React.useState<State | null>(null);
    const attach = React.useCallback((canvas: HTMLCanvasElement | null) => {
      if (typeof ref === "function") ref(canvas);
      else if (ref) ref.current = canvas;
      if (!canvas) return;
      const sceneCamera = new PerspectiveCamera();
      r3f.cameras.push(sceneCamera);
      setState({ camera: sceneCamera, gl: { domElement: canvas }, invalidate: r3f.invalidate });
    }, [ref]);
    return <div {...dom}><canvas ref={attach} />{state && <Three.Provider value={state}>{children}</Three.Provider>}</div>;
  }
  return { Canvas, useThree: <T,>(select: (state: State) => T) => select(React.useContext(Three)!) };
});
// The sphere and grid are Three.js objects only R3F can mount; their disposal is R3F's (see README).
vi.mock("./PlanetModel", () => ({ PlanetModel: () => null }));

let slot: HTMLDivElement;
beforeEach(() => {
  slot = document.createElement("div");
  document.body.append(slot);
  r3f.cameras = [];
  r3f.invalidate.mockClear();
});
afterEach(() => {
  slot.remove();
  vi.restoreAllMocks();
});

function renderScene(experience: ExperienceDetail = experienceDetail) {
  const onContextLost = vi.fn();
  const view = render(<PlanetViewerScene experience={experience} controlsSlot={slot} onContextLost={onContextLost} />);
  return { ...view, onContextLost };
}

const camera = () => r3f.cameras.at(-1)!;
const canvas = () => document.querySelector("canvas")!;
const cameraView = () => new Spherical().setFromVector3(camera().position);
const CONTROL_NAMES = ["Rotate left", "Rotate right", "Rotate up", "Rotate down", "Zoom in", "Zoom out", "Reset view"];

/** Listeners added to and removed from canvases, the document and the window, from now until the test ends. */
function liveListeners() {
  const live = new Set<string>();
  const ids = new WeakMap<object, number>();
  let nextId = 0;
  const id = (value: object) => {
    if (!ids.has(value)) ids.set(value, ++nextId);
    return ids.get(value)!;
  };
  const watched = (target: EventTarget) => target instanceof HTMLCanvasElement || target === document || target === window;
  const key = (target: EventTarget, type: string, listener: object, options?: boolean | EventListenerOptions) =>
    `${id(target)}|${type}|${id(listener)}|${typeof options === "boolean" ? options : Boolean(options?.capture)}`;
  const add = EventTarget.prototype.addEventListener;
  const remove = EventTarget.prototype.removeEventListener;
  vi.spyOn(EventTarget.prototype, "addEventListener").mockImplementation(function (this: EventTarget, type, listener, options) {
    if (listener && watched(this)) live.add(key(this, type, listener, options));
    add.call(this, type, listener, options);
  });
  vi.spyOn(EventTarget.prototype, "removeEventListener").mockImplementation(function (this: EventTarget, type, listener, options) {
    if (listener && watched(this)) live.delete(key(this, type, listener, options));
    remove.call(this, type, listener, options);
  });
  return live;
}

it("renders an on-demand, pixel-ratio-capped canvas, labelled as an illustrative sphere", () => {
  renderScene();

  const image = screen.getByRole("img", { name: /^Interactive 3D view for Synthetic experience: a plain sphere with a latitude and longitude grid\./ });
  expect(image).toHaveAccessibleDescription("Synthetic experience description.");
  expect(image.querySelector("canvas")).toBe(canvas());
  expect(r3f.props).toMatchObject({ frameloop: "demand", dpr: [1, 2], flat: true, gl: { powerPreference: "default" } });
  expect(r3f.props.camera).toMatchObject({ position: INITIAL_POSITION });
  expect(r3f.invalidate).toHaveBeenCalledOnce(); // the first frame; after that, only on change
});

it("has no accessible description when the experience has none", () => {
  renderScene({ ...experienceDetail, description: null });
  expect(screen.getByRole("img", { name: /^Interactive 3D view/ })).not.toHaveAttribute("aria-describedby");
});

it("renders the seven named controls and the pointer hint into the reserved slot, not into the frame", () => {
  const { container } = renderScene();

  const group = within(slot).getByRole("group", { name: "View controls" });
  expect(group).toHaveAccessibleDescription("Drag to rotate · scroll or pinch to zoom");
  const buttons = within(group).getAllByRole("button");
  expect(buttons.map(button => button.getAttribute("type"))).toEqual(Array(7).fill("button"));
  CONTROL_NAMES.forEach((name, i) => expect(buttons[i]).toHaveAccessibleName(name));
  expect(within(buttons[0]!).getByText("←")).toHaveAttribute("aria-hidden", "true");
  expect(within(container).queryByRole("button")).not.toBeInTheDocument();
});

it("works from the keyboard: Tab reaches each control in order, and Enter or Space moves the real camera", async () => {
  renderScene();
  const user = userEvent.setup();
  const expectView = (theta: number, polarDegrees: number, radius: number) => {
    const { theta: t, phi, radius: r } = cameraView();
    expect(t).toBeCloseTo(theta);
    expect(phi).toBeCloseTo(polarDegrees * Math.PI / 180);
    expect(r).toBeCloseTo(radius);
  };
  const steps: [name: string, keys: string, check: () => void][] = [
    ["Rotate left", "{Enter}", () => expectView(ROTATE_STEP, 75, 5)],
    ["Rotate right", "  ", () => expectView(-ROTATE_STEP, 75, 5)],
    ["Rotate up", "{Enter}", () => expectView(-ROTATE_STEP, 90, 5)],
    ["Rotate down", "  ", () => expectView(-ROTATE_STEP, 60, 5)],
    ["Zoom in", "{Enter}", () => expectView(-ROTATE_STEP, 60, 5 * ZOOM_FACTOR)],
    ["Zoom out", "  ", () => expectView(-ROTATE_STEP, 60, 5 / ZOOM_FACTOR)],
    ["Reset view", "{Enter}", () => expectView(0, 75, 5)],
  ];
  for (const [name, keys, check] of steps) {
    await user.tab();
    expect(within(slot).getByRole("button", { name })).toHaveFocus();
    const redraws = r3f.invalidate.mock.calls.length;
    await user.keyboard(keys);
    check();
    expect(r3f.invalidate.mock.calls.length).toBeGreaterThan(redraws); // each change asks for a frame
  }
});

it("adds no keyboard shortcuts: arrow, plus, minus and R keys on the page leave the camera alone", async () => {
  renderScene();
  const user = userEvent.setup();
  // With modifiers too: OrbitControls' own key handling (deliberately not enabled) rotates on Ctrl/Shift+arrow.
  await user.keyboard("{ArrowLeft}{ArrowUp}{ArrowRight}{ArrowDown}+-r{Control>}{ArrowLeft}{/Control}{Shift>}{ArrowUp}{/Shift}");
  camera().position.toArray().forEach((value, i) => expect(value).toBeCloseTo(INITIAL_POSITION[i]!));
});

it("connects OrbitControls to the scene's canvas: a drag turns the camera and a wheel zooms, each asking for a frame", () => {
  renderScene();
  const element = canvas();
  Object.defineProperty(element, "clientHeight", { value: 400 }); // jsdom has no layout or pointer capture
  element.setPointerCapture = () => {};
  element.releasePointerCapture = () => {};
  const redraws = r3f.invalidate.mock.calls.length;

  fireEvent.pointerDown(element, { pointerId: 1, pointerType: "mouse", button: 0, clientX: 100, clientY: 100 });
  fireEvent.pointerMove(document, { pointerId: 1, pointerType: "mouse", clientX: 60, clientY: 100 });
  fireEvent.pointerUp(document, { pointerId: 1, pointerType: "mouse", clientX: 60, clientY: 100 });
  expect(cameraView().theta).toBeGreaterThan(0.1);
  fireEvent.wheel(element, { deltaY: -200 });
  expect(cameraView().radius).toBeLessThan(5);
  expect(r3f.invalidate.mock.calls.length).toBeGreaterThan(redraws + 1);
});

it("reports a lost WebGL context to the launcher, and stops listening once unmounted", () => {
  const { onContextLost, unmount } = renderScene();
  const element = canvas();

  fireEvent(element, new Event("webglcontextlost"));
  expect(onContextLost).toHaveBeenCalledOnce();
  unmount();
  fireEvent(element, new Event("webglcontextlost"));
  expect(onContextLost).toHaveBeenCalledOnce();
});

it("on unmount, disposes of OrbitControls, removes every listener it added and empties the slot", () => {
  const live = liveListeners();
  const { unmount } = renderScene();
  const element = canvas();
  expect(live.size).toBeGreaterThan(0); // OrbitControls' pointer, wheel and document key listeners, plus context loss
  expect(element.style.touchAction).toBe("none");

  unmount();

  expect([...live]).toEqual([]);
  expect(element.style.touchAction).toBe(""); // OrbitControls disconnected from the canvas
  expect(slot).toBeEmptyDOMElement();
});

it("opening and closing repeatedly leaves no listeners behind, and a closed scene's camera no longer moves", () => {
  const live = liveListeners();
  let listenersWhileOpen: number | undefined;
  for (let round = 0; round < 3; round++) {
    const { unmount } = renderScene();
    listenersWhileOpen ??= live.size;
    expect(live.size).toBe(listenersWhileOpen); // the same set each time, never accumulating
    const element = canvas();
    const closedCamera = camera();
    unmount();
    expect(live.size).toBe(0);
    fireEvent.wheel(element, { deltaY: -200 });
    expect(closedCamera.position.length()).toBeCloseTo(5);
  }
  expect(r3f.cameras).toHaveLength(3);
});
