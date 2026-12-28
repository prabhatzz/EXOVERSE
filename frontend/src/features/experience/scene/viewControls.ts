import { MathUtils, PerspectiveCamera, Raycaster, Sphere, Spherical, Vector2, Vector3 } from "three";
import { OrbitControls } from "three/addons/controls/OrbitControls.js";
import type { Stance } from "../types";

// The planet has radius 1 and sits at the origin. Distances are in the same units.
export const FIELD_OF_VIEW = 30;
export const MIN_DISTANCE = 1.9;
export const MAX_DISTANCE = 7;
const NEAR_DISTANCE = 3.7;
// Stop 10° short of each pole so the camera never flips over the top or bottom.
export const MIN_POLAR_ANGLE = MathUtils.degToRad(10);
export const MAX_POLAR_ANGLE = MathUtils.degToRad(170);
/** One arrow key press. */
export const ROTATE_STEP = MathUtils.degToRad(15);
/** One + press multiplies the distance by this; one − press divides by it. */
export const ZOOM_FACTOR = 0.82;

const place = (distance: number, polar: number, azimuth: number) =>
  new Vector3().setFromSphericalCoords(distance, MathUtils.degToRad(polar), MathUtils.degToRad(azimuth));
/** The poster is this view, so the scene takes over from it without a jump. */
export const OPENING = place(4.45, 78, -12);
/** Where the opening move ends, and what Reset view returns to. */
export const HOME = place(4.2, 76, 0);

// Seconds for the camera to cover most of the way to where it is going.
const ENTRANCE_PACE = 0.75, GLIDE_PACE = 0.32, HAND_PACE = 0.085, DRIFT_PACE = 0.4;
/** Pointer drift (Visual and Interaction Specification K3): at most 3° across and 2° up or down. */
const DRIFT = { across: MathUtils.degToRad(3), up: MathUtils.degToRad(2) };
/** The slow turn: 1.4° a second, resumed this long after the visitor's last input. */
const TURN_SPEED = MathUtils.degToRad(1.4), REST_SECONDS = 4;
/** After zooming to a limit, the wheel goes back to scrolling the page once it has rested this long. */
const WHEEL_REST_MS = 300;
const TAP = { distance: 6, milliseconds: 350, doubleMilliseconds: 350 };

/** Where the planet stands on the canvas, in CSS pixels. */
export interface Placement { width: number; height: number; x: number; y: number; radius: number }

/**
 * Points the camera's lens so that the planet, in the opening view, exactly fills the given circle. Shifting
 * the lens rather than turning the camera keeps the planet round wherever it stands.
 */
export function placePlanet(camera: PerspectiveCamera, { width, height, x, y, radius }: Placement) {
  const atOpening = Math.tan(Math.asin(1 / OPENING.length())) / Math.tan(MathUtils.degToRad(camera.fov / 2)) * height / 2;
  camera.zoom = radius / atOpening;
  camera.setViewOffset(width, height, width / 2 - x, height / 2 - y, width, height);
}

const shortWay = (angle: number) => MathUtils.euclideanModulo(angle + Math.PI, 2 * Math.PI) - Math.PI;

export interface View {
  controls: OrbitControls;
  /** Where the pointer touches the planet, for the marker; null when it is elsewhere. */
  pointed: Vector3 | null;
  /** How far the planet has turned by itself. */
  turned: number;
  /** Moves everything on by `seconds`. True while there is more to draw. */
  advance: (seconds: number, still: boolean) => boolean;
  reset: () => void;
  dispose: () => void;
}

/**
 * The visitor's hand on the planet. OrbitControls (drag, wheel, pinch, and the limits) moves an unseen camera
 * at once, and the real one glides after it: that one rule smooths dragging, zooming, keys, taps and Reset.
 *
 * Every listener is on `surface`, the area around the planet, so the rest of the page scrolls and selects as usual.
 */
export function createView(camera: PerspectiveCamera, canvas: HTMLElement, surface: HTMLElement, { redraw, onStance }: {
  redraw: () => void;
  onStance: (stance: Stance) => void;
}): View {
  const goal = new PerspectiveCamera();
  goal.position.copy(HOME);
  const controls = new OrbitControls(goal, surface);
  controls.enablePan = false;
  controls.cursorStyle = "grab";
  controls.rotateSpeed = 0.45; // about one to one: the ground stays under the finger
  controls.zoomSpeed = 0.9;
  controls.minDistance = MIN_DISTANCE;
  controls.maxDistance = MAX_DISTANCE;
  controls.minPolarAngle = MIN_POLAR_ANGLE;
  controls.maxPolarAngle = MAX_POLAR_ANGLE;
  controls.update();
  controls.saveState();

  const pose = new Spherical().setFromVector3(OPENING), aim = new Spherical();
  const drift = new Vector2(), driftGoal = new Vector2();
  const planet = new Sphere(new Vector3(), 1), raycaster = new Raycaster(), pointer = new Vector2();
  let pace = ENTRANCE_PACE, resting = 0, turning = 0, stance: Stance = "home", dragging = false, lastZoom = -Infinity;
  let down: { x: number; y: number; at: number } | null = null, lastTap = -Infinity;
  const view: View = { controls, pointed: null, turned: 0, advance, reset, dispose };

  function moved(newPace: number) {
    pace = newPace;
    resting = 0;
    const next = controls.getDistance() < NEAR_DISTANCE ? "near" : goal.position.distanceTo(HOME) > 1e-3 ? "turned" : "home";
    if (next !== stance) onStance(stance = next);
    redraw();
  }

  function advance(seconds: number, still: boolean) {
    const dt = Math.min(seconds, 0.1); // the first frame after a pause must not jump
    aim.setFromVector3(goal.position);
    const step = 1 - Math.exp(-dt / pace), driftStep = 1 - Math.exp(-dt / DRIFT_PACE);
    const left = { theta: shortWay(aim.theta - pose.theta), phi: aim.phi - pose.phi, radius: aim.radius - pose.radius };
    pose.theta += left.theta * step;
    pose.phi += left.phi * step;
    pose.radius += left.radius * step;
    if (still || dragging) driftGoal.set(0, 0);
    drift.lerp(driftGoal, driftStep);
    camera.position.setFromSphericalCoords(pose.radius, MathUtils.clamp(pose.phi + drift.y, 0.05, Math.PI - 0.05), pose.theta + drift.x);
    camera.lookAt(0, 0, 0);

    resting += dt;
    turning += ((still || resting < REST_SECONDS ? 0 : TURN_SPEED) - turning) * driftStep;
    view.turned += turning * dt;
    const moving = Math.abs(left.theta) + Math.abs(left.phi) + Math.abs(left.radius) + drift.distanceTo(driftGoal) + turning;
    return !still || moving > 5e-4;
  }

  function reset() {
    controls.reset();
    moved(GLIDE_PACE);
  }

  /** The point of the planet under a pointer event, or null. */
  function pointAt(event: { clientX: number; clientY: number }): Vector3 | null {
    const { left, top, width, height } = canvas.getBoundingClientRect();
    pointer.set((event.clientX - left) / width * 2 - 1, 1 - (event.clientY - top) / height * 2);
    raycaster.setFromCamera(pointer, camera);
    return raycaster.ray.intersectSphere(planet, new Vector3());
  }

  /** Turns the planet so that `point` faces the visitor, `distance` away. */
  function face(point: Vector3, distance: number) {
    const to = new Spherical().setFromVector3(point);
    to.phi = MathUtils.clamp(to.phi, MIN_POLAR_ANGLE, MAX_POLAR_ANGLE);
    to.radius = distance;
    goal.position.setFromSpherical(to);
    controls.update();
    moved(GLIDE_PACE);
  }

  function tapped(event: PointerEvent) {
    const point = pointAt(event);
    if (!point) return;
    const double = event.timeStamp - lastTap < TAP.doubleMilliseconds;
    lastTap = double ? -Infinity : event.timeStamp;
    if (!double) face(point, controls.getDistance());
    // A second double tap comes back out, so one finger without dragging can do everything.
    else if (controls.getDistance() < HOME.length() * 0.7) reset();
    else face(point, HOME.length() * 0.58);
  }

  const keys: Record<string, () => void> = {
    ArrowLeft: () => controls.rotateLeft(-ROTATE_STEP),
    ArrowRight: () => controls.rotateLeft(ROTATE_STEP),
    ArrowUp: () => controls.rotateUp(-ROTATE_STEP),
    ArrowDown: () => controls.rotateUp(ROTATE_STEP),
    "+": () => controls.dollyIn(ZOOM_FACTOR),
    "=": () => controls.dollyIn(ZOOM_FACTOR),
    "-": () => controls.dollyOut(ZOOM_FACTOR),
    _: () => controls.dollyOut(ZOOM_FACTOR),
    r: reset,
    R: reset,
  };

  const listeners: { [Type in keyof HTMLElementEventMap]?: (event: HTMLElementEventMap[Type]) => void } = {
    keydown(event) {
      const act = keys[event.key];
      if (!act || event.ctrlKey || event.metaKey || event.altKey || event.target !== surface) return;
      event.preventDefault(); // an arrow key would also scroll the page
      act();
      if (act !== reset) moved(GLIDE_PACE);
    },
    pointerdown(event) {
      down = event.isPrimary && event.button === 0 ? { x: event.clientX, y: event.clientY, at: event.timeStamp } : null;
    },
    pointerup(event) {
      if (down && event.isPrimary && event.timeStamp - down.at < TAP.milliseconds
        && Math.hypot(event.clientX - down.x, event.clientY - down.y) < TAP.distance) tapped(event);
      down = null;
    },
    pointermove(event) {
      if (event.pointerType !== "mouse") return;
      const { left, top, width, height } = surface.getBoundingClientRect();
      driftGoal.set(-((event.clientX - left) / width * 2 - 1) * DRIFT.across, -((event.clientY - top) / height * 2 - 1) * DRIFT.up);
      view.pointed = dragging ? null : pointAt(event);
      redraw();
    },
    pointerleave() {
      driftGoal.set(0, 0);
      view.pointed = null;
      redraw();
    },
  };
  /** At a zoom limit the wheel scrolls the page again, so the planet never traps it. */
  function releaseWheel(event: WheelEvent) {
    const distance = controls.getDistance();
    const atLimit = event.deltaY > 0 ? distance >= MAX_DISTANCE - 1e-3 : distance <= MIN_DISTANCE + 1e-3;
    if (!atLimit) lastZoom = event.timeStamp;
    else if (event.timeStamp - lastZoom > WHEEL_REST_MS && !event.ctrlKey) event.stopImmediatePropagation();
    else lastZoom = event.timeStamp;
  }
  const started = () => { dragging = true; view.pointed = null; moved(HAND_PACE); };
  const ended = () => { dragging = false; };
  const changed = () => moved(HAND_PACE);

  controls.addEventListener("start", started);
  controls.addEventListener("end", ended);
  controls.addEventListener("change", changed);
  surface.addEventListener("wheel", releaseWheel, { capture: true, passive: true });
  const entries = Object.entries(listeners) as [string, EventListener][];
  entries.forEach(([type, listener]) => surface.addEventListener(type, listener));

  function dispose() {
    entries.forEach(([type, listener]) => surface.removeEventListener(type, listener));
    surface.removeEventListener("wheel", releaseWheel, { capture: true });
    controls.removeEventListener("start", started);
    controls.removeEventListener("end", ended);
    controls.removeEventListener("change", changed);
    controls.dispose();
  }

  advance(0, true);
  return view;
}
