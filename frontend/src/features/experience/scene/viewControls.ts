import { MathUtils, Vector3, type Camera, type Vector3Tuple } from "three";
import { OrbitControls } from "three/addons/controls/OrbitControls.js";

// The sphere has radius 1 and sits at the origin. Distances are in the same units.
export const FIELD_OF_VIEW = 35;
export const MIN_DISTANCE = 2.5;
export const MAX_DISTANCE = 10;
// Stop 10° short of each pole so the camera never flips over the top or bottom.
export const MIN_POLAR_ANGLE = MathUtils.degToRad(10);
export const MAX_POLAR_ANGLE = MathUtils.degToRad(170);
/** One button press: one graticule interval. */
export const ROTATE_STEP = MathUtils.degToRad(15);
/** One button press multiplies the distance by this (Zoom in) or divides by it (Zoom out). */
export const ZOOM_FACTOR = 0.8;

/** The starting view: 5 units out, 15° above the equator. */
export const INITIAL_POSITION: Vector3Tuple =
  new Vector3().setFromSphericalCoords(5, MathUtils.degToRad(75), 0).toArray();

/**
 * Creates OrbitControls for the scene's camera, listening to pointer and wheel input on `element`.
 * Pan is off, so the sphere stays centred. Damping (inertia) is off: every input moves the camera
 * once and nothing keeps moving afterwards. The caller must call dispose() to remove its listeners.
 */
export function createViewControls(camera: Camera, element: HTMLElement): OrbitControls {
  camera.position.set(...INITIAL_POSITION);
  const controls = new OrbitControls(camera, element);
  controls.enablePan = false;
  controls.enableDamping = false;
  controls.autoRotate = false;
  controls.minDistance = MIN_DISTANCE;
  controls.maxDistance = MAX_DISTANCE;
  controls.minPolarAngle = MIN_POLAR_ANGLE;
  controls.maxPolarAngle = MAX_POLAR_ANGLE;
  controls.update();
  controls.saveState(); // what Reset view returns to
  return controls;
}

export interface ViewAction {
  label: string;
  /** Decorative; the label is the accessible name. */
  symbol: string;
  run: (controls: OrbitControls) => void;
}

// The buttons call OrbitControls' own methods, so the distance and angle limits apply to them exactly
// as they do to the pointer. Each rotate button turns the sphere the way a drag in that direction does:
// OrbitControls turns a leftward drag into rotateLeft(negative angle), an upward one into rotateUp(negative).
export const ROTATE_ACTIONS: readonly ViewAction[] = [
  { label: "Rotate left", symbol: "←", run: controls => controls.rotateLeft(-ROTATE_STEP) },
  { label: "Rotate right", symbol: "→", run: controls => controls.rotateLeft(ROTATE_STEP) },
  { label: "Rotate up", symbol: "↑", run: controls => controls.rotateUp(-ROTATE_STEP) },
  { label: "Rotate down", symbol: "↓", run: controls => controls.rotateUp(ROTATE_STEP) },
];

// dollyIn with a factor below 1 moves the camera closer, as scrolling the wheel up does.
export const ZOOM_ACTIONS: readonly ViewAction[] = [
  { label: "Zoom in", symbol: "+", run: controls => controls.dollyIn(ZOOM_FACTOR) },
  { label: "Zoom out", symbol: "−", run: controls => controls.dollyOut(ZOOM_FACTOR) },
  { label: "Reset view", symbol: "↺", run: controls => controls.reset() },
];
