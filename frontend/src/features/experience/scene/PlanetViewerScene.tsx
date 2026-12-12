import { Canvas, useThree, type CanvasProps } from "@react-three/fiber";
import { useEffect, useId, useLayoutEffect, useRef, useState } from "react";
import { createPortal } from "react-dom";
import type { OrbitControls } from "three/addons/controls/OrbitControls.js";
import type { ExperienceSceneProps } from "../types";
import { PlanetModel } from "./PlanetModel";
import { createViewControls, FIELD_OF_VIEW, INITIAL_POSITION, ROTATE_ACTIONS, ZOOM_ACTIONS, type ViewAction } from "./viewControls";

const CAMERA: CanvasProps["camera"] = { fov: FIELD_OF_VIEW, near: 0.1, far: 50, position: INITIAL_POSITION };
// A single sphere does not need a laptop's discrete GPU (R3F asks for "high-performance" by default).
const GL: CanvasProps["gl"] = { powerPreference: "default" };
// Pixel ratio 1 to 2: sharp on high-density screens without drawing 9× the pixels on a 3× phone.
const DPR: CanvasProps["dpr"] = [1, 2];

/** Inside the Canvas: creates the camera controls, redraws when they move the camera, disposes of them on unmount. */
function ViewRig({ onReady }: { onReady: (controls: OrbitControls | null) => void }) {
  const camera = useThree(state => state.camera);
  const element = useThree(state => state.gl.domElement);
  const invalidate = useThree(state => state.invalidate);

  useEffect(() => {
    const controls = createViewControls(camera, element);
    // frameloop="demand" draws only when asked; each camera change asks for exactly one frame.
    const redraw = () => invalidate();
    controls.addEventListener("change", redraw);
    redraw();
    onReady(controls);
    return () => {
      onReady(null);
      controls.removeEventListener("change", redraw);
      controls.dispose(); // removes its pointer and wheel listeners and its document key listener
    };
  }, [camera, element, invalidate, onReady]);
  return null;
}

function ViewControls({ controls }: { controls: OrbitControls }) {
  const hintId = useId();
  const button = ({ label, symbol, run }: ViewAction) =>
    <button key={label} type="button" title={label} onClick={() => run(controls)}
      className="grid size-11 place-items-center rounded border border-dim/60 text-lg leading-none hover:border-ice hover:text-ice">
      <span aria-hidden="true">{symbol}</span><span className="sr-only">{label}</span>
    </button>;

  return <div className="flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
    <p id={hintId} className="text-sm text-mist">Drag to rotate · scroll or pinch to zoom</p>
    {/* 326px wide in one row; below that (viewports under 358px) the zoom group wraps to a second row. */}
    <div role="group" aria-label="View controls" aria-describedby={hintId} className="flex flex-wrap gap-2">
      <div className="flex gap-0.5">{ROTATE_ACTIONS.map(button)}</div>
      <div className="flex gap-0.5">{ZOOM_ACTIONS.map(button)}</div>
    </div>
  </div>;
}

/**
 * The lazily loaded scene chunk: the only module that imports Three.js and React Three Fiber, so they
 * stay out of the main bundle. An illustrative sphere the visitor turns and zooms with the pointer or
 * with seven buttons rendered into the launcher's reserved row below the frame.
 */
export default function PlanetViewerScene({ experience, controlsSlot, onContextLost }: ExperienceSceneProps) {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const [controls, setControls] = useState<OrbitControls | null>(null);
  const descriptionId = useId();

  // A lost context arrives as a DOM event, outside rendering, so it is reported to the launcher, which
  // switches to an explicit fallback state. A layout effect in this parent of <Canvas> is removed before
  // R3F starts its teardown, which forces a context loss of its own when the scene closes.
  useLayoutEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const lost = () => onContextLost();
    canvas.addEventListener("webglcontextlost", lost);
    return () => canvas.removeEventListener("webglcontextlost", lost);
  }, [onContextLost]);

  return <>
    <div className="h-full bg-[radial-gradient(circle_at_50%_45%,var(--color-surface-raised),var(--color-void)_75%)]">
      {/* R3F sizes the canvas to this box and updates the camera's aspect ratio when it resizes. */}
      <Canvas ref={canvasRef} role="img"
        aria-label={`Interactive 3D view for ${experience.title}: a plain sphere with a latitude and longitude grid. Turn and zoom it with the view controls below the frame.`}
        aria-describedby={experience.description ? descriptionId : undefined}
        frameloop="demand" dpr={DPR} flat camera={CAMERA} gl={GL}>
        <ViewRig onReady={setControls} />
        <PlanetModel />
      </Canvas>
      {experience.description && <p id={descriptionId} className="sr-only">{experience.description}</p>}
    </div>
    {controlsSlot && controls && createPortal(<ViewControls controls={controls} />, controlsSlot)}
  </>;
}
