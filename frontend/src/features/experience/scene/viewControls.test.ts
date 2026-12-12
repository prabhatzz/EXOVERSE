import { PerspectiveCamera, Spherical } from "three";
import type { OrbitControls } from "three/addons/controls/OrbitControls.js";
import { afterEach, beforeEach, expect, it } from "vitest";
import {
  createViewControls, INITIAL_POSITION, MAX_DISTANCE, MAX_POLAR_ANGLE, MIN_DISTANCE, MIN_POLAR_ANGLE,
  ROTATE_ACTIONS, ROTATE_STEP, ZOOM_ACTIONS, ZOOM_FACTOR,
} from "./viewControls";

// Real OrbitControls on a real camera: no WebGL is needed for the camera maths or the input handling.
let canvas: HTMLCanvasElement;
let camera: PerspectiveCamera;
let controls: OrbitControls;

beforeEach(() => {
  canvas = document.createElement("canvas");
  // jsdom has no layout and no pointer capture; OrbitControls needs both to turn a drag into an angle.
  Object.defineProperty(canvas, "clientHeight", { value: 400 });
  canvas.setPointerCapture = () => {};
  canvas.releasePointerCapture = () => {};
  document.body.append(canvas);
  camera = new PerspectiveCamera(35, 16 / 9);
  controls = createViewControls(camera, canvas);
});

afterEach(() => {
  controls.dispose();
  canvas.remove();
});

const view = () => new Spherical().setFromVector3(camera.position);
const press = (label: string, times = 1) => {
  const action = [...ROTATE_ACTIONS, ...ZOOM_ACTIONS].find(candidate => candidate.label === label)!;
  for (let i = 0; i < times; i++) action.run(controls);
};

function drag(dx: number, dy: number, button = 0) {
  const at = (type: string, target: EventTarget, x: number, y: number) => target.dispatchEvent(
    new PointerEvent(type, { pointerId: 1, pointerType: "mouse", button, clientX: x, clientY: y, bubbles: true }));
  at("pointerdown", canvas, 100, 100);
  at("pointermove", document, 100 + dx, 100 + dy);
  at("pointerup", document, 100 + dx, 100 + dy);
}

const wheel = (deltaY: number) => canvas.dispatchEvent(new WheelEvent("wheel", { deltaY, cancelable: true }));

function expectInitialView() {
  camera.position.toArray().forEach((value, i) => expect(value).toBeCloseTo(INITIAL_POSITION[i]!));
  expect(controls.target.toArray()).toEqual([0, 0, 0]);
}

it("configures rotate and zoom with fixed limits, and no pan, inertia or auto-rotation", () => {
  expect(controls).toMatchObject({
    enableRotate: true, enableZoom: true, enablePan: false, enableDamping: false, autoRotate: false,
    minDistance: MIN_DISTANCE, maxDistance: MAX_DISTANCE, minPolarAngle: MIN_POLAR_ANGLE, maxPolarAngle: MAX_POLAR_ANGLE,
  });
  expectInitialView();
  expect(view().radius).toBeCloseTo(5);
  expect(canvas.style.touchAction).toBe("none"); // touch drags turn the sphere instead of scrolling the page
});

const sign = (value: number) => Math.abs(value) < 1e-9 ? 0 : Math.sign(value);

it.each([
  ["Rotate left", -40, 0],
  ["Rotate right", 40, 0],
  ["Rotate up", 0, -40],
  ["Rotate down", 0, 40],
])("%s turns the view one step, in the same direction as a drag that way", (label, dx, dy) => {
  const start = view();
  drag(dx, dy);
  const dragged = view();
  controls.reset();
  press(label);
  const pressed = view();

  expect(sign(pressed.theta - start.theta)).toBe(sign(dragged.theta - start.theta));
  expect(sign(pressed.phi - start.phi)).toBe(sign(dragged.phi - start.phi));
  expect(Math.abs(pressed.theta - start.theta) + Math.abs(pressed.phi - start.phi)).toBeCloseTo(ROTATE_STEP);
  expect(pressed.radius).toBeCloseTo(5);
});

it("stops turning up or down at the polar limits, short of the poles", () => {
  press("Rotate up", 20);
  expect(view().phi).toBeCloseTo(MAX_POLAR_ANGLE);
  press("Rotate down", 40);
  expect(view().phi).toBeCloseTo(MIN_POLAR_ANGLE);
});

it("zooms one step per press and stops at the distance limits, as the wheel does", () => {
  press("Zoom in");
  expect(view().radius).toBeCloseTo(5 * ZOOM_FACTOR);
  press("Zoom out", 2);
  expect(view().radius).toBeCloseTo(5 / ZOOM_FACTOR);
  press("Zoom in", 20);
  expect(view().radius).toBeCloseTo(MIN_DISTANCE);
  press("Zoom out", 20);
  expect(view().radius).toBeCloseTo(MAX_DISTANCE);

  wheel(-100_000);
  expect(view().radius).toBeCloseTo(MIN_DISTANCE);
  wheel(100_000);
  expect(view().radius).toBeCloseTo(MAX_DISTANCE);
});

it("does not pan: a right-button drag leaves the sphere centred and the camera still", () => {
  drag(60, 60, 2);
  expectInitialView();
});

it("Reset view returns exactly to the starting view after pointer and button input", () => {
  drag(-80, 30);
  wheel(-300);
  press("Rotate up", 2);
  press("Zoom in", 2);
  press("Reset view");
  expectInitialView();
});

it("stops responding to pointer and wheel input once disposed, and gives touch scrolling back", () => {
  controls.dispose();
  drag(-80, 30);
  wheel(-300);
  expectInitialView();
  expect(canvas.style.touchAction).toBe("");
});
