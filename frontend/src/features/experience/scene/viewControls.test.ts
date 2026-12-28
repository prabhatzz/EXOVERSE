import { PerspectiveCamera, Spherical, Vector3 } from "three";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import type { Stance } from "../types";
import {
  createView, FIELD_OF_VIEW, HOME, MAX_DISTANCE, MAX_POLAR_ANGLE, MIN_DISTANCE, MIN_POLAR_ANGLE, OPENING, placePlanet,
  ROTATE_STEP, ZOOM_FACTOR, type View,
} from "./viewControls";

// Real OrbitControls and a real camera: no WebGL is needed for the camera maths or the input handling.
const STAGE = { left: 0, top: 0, width: 1000, height: 800, right: 1000, bottom: 800, x: 0, y: 0, toJSON: () => ({}) };
const PLANET = { width: 1000, height: 800, x: 600, y: 400, radius: 300 };
let canvas: HTMLElement, surface: HTMLElement, camera: PerspectiveCamera, view: View;
const redraw = vi.fn(), onStance = vi.fn<(stance: Stance) => void>();

beforeEach(() => {
  redraw.mockClear();
  onStance.mockClear();
  canvas = document.createElement("div");
  surface = document.createElement("div");
  surface.tabIndex = 0;
  document.body.append(canvas, surface);
  // jsdom has no layout and no pointer capture; dragging and pointing need both.
  for (const element of [canvas, surface]) element.getBoundingClientRect = () => STAGE;
  Object.defineProperty(surface, "clientHeight", { value: STAGE.height });
  surface.setPointerCapture = () => {};
  surface.releasePointerCapture = () => {};
  camera = new PerspectiveCamera(FIELD_OF_VIEW);
  placePlanet(camera, PLANET);
  view = createView(camera, canvas, surface, { redraw, onStance });
});
afterEach(() => {
  view.dispose();
  canvas.remove();
  surface.remove();
});

/** Lets the camera arrive where it is going, without the slow turn. */
const settle = () => { for (let i = 0; i < 400; i++) view.advance(0.05, true); };
const pose = () => new Spherical().setFromVector3(camera.position);
const home = new Spherical().setFromVector3(HOME);
const key = (name: string, init: KeyboardEventInit = {}) => {
  const event = new KeyboardEvent("keydown", { key: name, bubbles: true, cancelable: true, ...init });
  surface.dispatchEvent(event);
  return event;
};
function pointer(type: string, x: number, y: number, target: EventTarget = surface, init: PointerEventInit = {}) {
  target.dispatchEvent(new PointerEvent(type, { pointerId: 1, pointerType: "mouse", isPrimary: true, button: 0, clientX: x, clientY: y, bubbles: true, ...init }));
}
function drag(dx: number, dy: number, button = 0) {
  pointer("pointerdown", 600, 400, surface, { button });
  pointer("pointermove", 600 + dx, 400 + dy, document);
  pointer("pointerup", 600 + dx, 400 + dy, surface, { button });
}
const click = (x: number, y: number) => { pointer("pointerdown", x, y); pointer("pointerup", x, y); };
const wheel = (deltaY: number) => {
  const event = new WheelEvent("wheel", { deltaY, cancelable: true });
  surface.dispatchEvent(event);
  return event.defaultPrevented;
};
function expectHome() {
  settle();
  expect(camera.position.distanceTo(HOME)).toBeLessThan(1e-3);
}

it("stands the planet exactly in the given circle in the opening view, and keeps it round", () => {
  camera.updateMatrixWorld();
  const onStage = (point: Vector3) => {
    const { x, y } = point.project(camera);
    return [(x + 1) / 2 * STAGE.width, (1 - y) / 2 * STAGE.height] as const;
  };
  const [x, y] = onStage(new Vector3());
  expect(x).toBeCloseTo(PLANET.x);
  expect(y).toBeCloseTo(PLANET.y);
  // The limb, as seen from the camera: the circle where the lines of sight graze the sphere.
  const distance = OPENING.length(), toCamera = OPENING.clone().normalize();
  const across = new Vector3(0, 1, 0).cross(toCamera).normalize(), up = toCamera.clone().cross(across);
  for (const side of [across, up, across.clone().negate(), up.clone().negate()]) {
    const limb = toCamera.clone().multiplyScalar(1 / distance).addScaledVector(side, Math.sqrt(1 - 1 / distance ** 2));
    const [lx, ly] = onStage(limb);
    expect(Math.hypot(lx - PLANET.x, ly - PLANET.y)).toBeCloseTo(PLANET.radius);
  }
});

it("starts at the poster's view and glides to the home view without counting that as the visitor's move", () => {
  expect(camera.position.distanceTo(OPENING)).toBeLessThan(1e-6);
  view.advance(0.05, true);
  const first = camera.position.distanceTo(HOME);
  expect(first).toBeGreaterThan(0.1);
  expectHome();
  expect(onStance).not.toHaveBeenCalled();
});

it("turns with a drag, smoothly, and reports that the planet was turned", () => {
  settle();
  drag(-80, 0);
  view.advance(0.016, true);
  const early = pose().theta;
  settle();
  expect(early).toBeGreaterThan(0);
  expect(pose().theta).toBeGreaterThan(early);
  expect(pose().phi).toBeCloseTo(home.phi);
  expect(onStance.mock.calls).toEqual([["turned"]]);
});

it("does not pan: a right-button drag leaves the planet centred", () => {
  drag(60, 60, 2);
  expectHome();
  expect(view.controls.target.toArray()).toEqual([0, 0, 0]);
});

it.each([
  ["ArrowLeft", -40, 0], ["ArrowRight", 40, 0], ["ArrowUp", 0, -40], ["ArrowDown", 0, 40],
])("%s turns one step, the same way as a drag, and does not scroll the page", (name, dx, dy) => {
  settle();
  drag(dx, dy);
  settle();
  const dragged = pose();
  view.reset();
  settle();
  expect(key(name).defaultPrevented).toBe(true);
  settle();
  const pressed = pose();
  const sign = (value: number) => Math.abs(value) < 1e-3 ? 0 : Math.sign(value);
  expect(sign(pressed.theta - home.theta)).toBe(sign(dragged.theta - home.theta));
  expect(sign(pressed.phi - home.phi)).toBe(sign(dragged.phi - home.phi));
  expect(Math.abs(pressed.theta - home.theta) + Math.abs(pressed.phi - home.phi)).toBeCloseTo(ROTATE_STEP, 2);
});

it("zooms with + and −, stops at the limits, and resets with R", () => {
  key("+");
  settle();
  expect(pose().radius).toBeCloseTo(home.radius * ZOOM_FACTOR, 2);
  expect(onStance).toHaveBeenLastCalledWith("near");
  for (let i = 0; i < 20; i++) key("=");
  settle();
  expect(pose().radius).toBeCloseTo(MIN_DISTANCE, 2);
  for (let i = 0; i < 40; i++) key("-");
  settle();
  expect(pose().radius).toBeCloseTo(MAX_DISTANCE, 2);
  key("r");
  expectHome();
  expect(onStance).toHaveBeenLastCalledWith("home");
});

it("stops short of the poles", () => {
  for (let i = 0; i < 20; i++) key("ArrowUp");
  settle();
  expect(pose().phi).toBeCloseTo(MAX_POLAR_ANGLE, 2);
  for (let i = 0; i < 40; i++) key("ArrowDown");
  settle();
  expect(pose().phi).toBeCloseTo(MIN_POLAR_ANGLE, 2);
});

it("leaves keys alone that belong to the browser or the page: other keys, and any with a modifier", () => {
  for (const event of [key("Tab"), key("a"), key("ArrowLeft", { altKey: true }), key("+", { ctrlKey: true }), key("r", { metaKey: true })]) {
    expect(event.defaultPrevented).toBe(false);
  }
  document.body.dispatchEvent(new KeyboardEvent("keydown", { key: "ArrowLeft", bubbles: true }));
  expectHome();
});

it("brings a clicked place to the front, and ignores a click beside the planet", () => {
  settle();
  click(100, 100);
  expectHome();
  click(PLANET.x + 150, PLANET.y); // half way to the right limb
  settle();
  expect(pose().theta).toBeGreaterThan(0.3);
  expect(pose().radius).toBeCloseTo(home.radius, 2);
});

it("moves in on a double click and back out on the next, so that one finger can do everything without dragging", () => {
  settle();
  click(PLANET.x, PLANET.y);
  click(PLANET.x, PLANET.y);
  settle();
  expect(pose().radius).toBeLessThan(home.radius * 0.7);
  click(PLANET.x, PLANET.y);
  click(PLANET.x, PLANET.y);
  expectHome();
});

it("zooms with the wheel, and gives the wheel back to the page at the limit", () => {
  const clock = vi.spyOn(Event.prototype, "timeStamp", "get").mockReturnValue(1000);
  expect(wheel(-200)).toBe(true);
  settle();
  expect(pose().radius).toBeLessThan(home.radius);
  wheel(100_000);
  settle();
  expect(pose().radius).toBeCloseTo(MAX_DISTANCE, 2);
  expect(wheel(200)).toBe(true); // the same turn of the wheel: the page must not lurch
  clock.mockReturnValue(1600);
  expect(wheel(200)).toBe(false);
  expect(wheel(-200)).toBe(true);
  clock.mockRestore();
});

it("drifts by at most 3° with a mouse, never for a finger, and marks the place under the pointer", () => {
  settle();
  pointer("pointermove", 1000, 400, surface, { pointerType: "touch" });
  for (let i = 0; i < 100; i++) view.advance(0.05, false);
  expect(pose().theta).toBeCloseTo(home.theta, 3);
  pointer("pointermove", PLANET.x, PLANET.y);
  expect(view.pointed?.length()).toBeCloseTo(1);
  pointer("pointermove", 1000, 400);
  expect(view.pointed).toBeNull();
  for (let i = 0; i < 100; i++) view.advance(0.05, false);
  expect(Math.abs(pose().theta - home.theta)).toBeCloseTo(3 * Math.PI / 180, 2);
  expect(onStance).not.toHaveBeenCalled();
});

it("turns the planet slowly when left alone, waits after a touch, and stops when paused", () => {
  const seconds = (count: number, still: boolean) => { for (let i = 0; i < count * 20; i++) view.advance(0.05, still); };
  seconds(3, false);
  expect(view.turned).toBe(0);
  seconds(10, false);
  const turned = view.turned;
  expect(turned).toBeGreaterThan(0.1);
  seconds(10, true);
  const stopped = view.turned;
  seconds(10, true);
  expect(view.turned).toBeCloseTo(stopped);
  expect(view.advance(0.05, true)).toBe(false); // nothing left to draw
  expect(view.advance(0.05, false)).toBe(true);
});

it("stops listening once disposed, and gives touch scrolling back", () => {
  settle();
  expect(surface.style.touchAction).toBe("none");
  view.dispose();
  redraw.mockClear();
  drag(-80, 30);
  key("ArrowLeft");
  click(PLANET.x + 100, PLANET.y);
  expect(wheel(-300)).toBe(false);
  expectHome();
  expect(redraw).not.toHaveBeenCalled();
  expect(surface.style.touchAction).toBe("");
});
