import { Canvas, useFrame, useThree, type CanvasProps } from "@react-three/fiber";
import { useCallback, useEffect, useLayoutEffect, useRef, useState, type ReactNode, type RefObject } from "react";
import { createPortal } from "react-dom";
import type { Group, Mesh, PerspectiveCamera } from "three";
import type { ExperienceSceneProps, Stance } from "../types";
import { Backdrop } from "./Backdrop";
import { PlanetModel } from "./PlanetModel";
import { createView, FIELD_OF_VIEW, OPENING, placePlanet, type View } from "./viewControls";

const CAMERA: CanvasProps["camera"] = { fov: FIELD_OF_VIEW, near: 0.1, far: 100, position: OPENING.toArray() };
// One planet does not need a laptop's discrete GPU (R3F asks for "high-performance" by default).
const GL: CanvasProps["gl"] = { powerPreference: "default" };
// Pixel ratio 1 to 2: sharp on high-density screens without drawing 9× the pixels on a 3× phone.
const DPR: CanvasProps["dpr"] = [1, 2];

/** Inside the Canvas: stands the planet where the poster is, and moves the camera as the visitor asks. */
function ViewRig({ poster, surface, still, viewRef, onStance, onDrawn, children }: {
  poster: HTMLElement;
  surface: HTMLElement;
  still: boolean;
  viewRef: RefObject<View | null>;
  onStance: (stance: Stance) => void;
  onDrawn: () => void;
  children: ReactNode;
}) {
  const camera = useThree(state => state.camera) as PerspectiveCamera;
  const canvas = useThree(state => state.gl.domElement);
  const invalidate = useThree(state => state.invalidate);
  const size = useThree(state => state.size);
  const marker = useRef<Mesh>(null), planet = useRef<Group>(null), drawn = useRef(false);

  useLayoutEffect(() => {
    const stage = canvas.getBoundingClientRect(), disc = poster.getBoundingClientRect();
    placePlanet(camera, {
      width: size.width, height: size.height, radius: disc.width / 2,
      x: disc.left - stage.left + disc.width / 2, y: disc.top - stage.top + disc.height / 2,
    });
    invalidate();
  }, [camera, canvas, poster, size, invalidate]);

  useEffect(() => {
    const view = createView(camera, canvas, surface, { redraw: () => invalidate(), onStance });
    viewRef.current = view;
    invalidate();
    return () => {
      viewRef.current = null;
      view.dispose(); // removes every listener it added
      onStance("home");
    };
  }, [camera, canvas, surface, invalidate, viewRef, onStance]);

  // frameloop="demand" draws only when asked: each frame asks for the next while something still moves.
  useEffect(() => { invalidate(); }, [still, invalidate]);
  useFrame((_, seconds) => {
    const view = viewRef.current;
    if (!view) return;
    if (!drawn.current) {
      drawn.current = true;
      requestAnimationFrame(onDrawn); // this runs just before the first frame is drawn
    }
    if (view.advance(seconds, still)) invalidate();
    if (planet.current) planet.current.rotation.y = view.turned;
    if (!marker.current) return;
    marker.current.visible = view.pointed !== null;
    if (view.pointed) {
      marker.current.position.copy(view.pointed).multiplyScalar(1.004);
      marker.current.lookAt(view.pointed.clone().multiplyScalar(2));
    }
  });

  return <>
    <group ref={planet}>{children}</group>
    {/* Follows the pointer over the planet: the spot a click will bring to the front. */}
    <mesh ref={marker} visible={false}>
      <ringGeometry args={[0.032, 0.035, 48]} />
      <meshBasicMaterial color="#70d6e8" transparent opacity={0.9} depthWrite={false} />
    </mesh>
  </>;
}

/** True while any of the canvas is on screen; nothing is drawn otherwise. */
function useOnScreen(target: HTMLElement) {
  const [onScreen, setOnScreen] = useState(true);
  useEffect(() => {
    if (typeof IntersectionObserver !== "function") return;
    const observer = new IntersectionObserver(entries => setOnScreen(entries.at(-1)!.isIntersecting));
    observer.observe(target);
    return () => observer.disconnect();
  }, [target]);
  return onScreen;
}

/**
 * The lazily loaded scene chunk: the only module that imports Three.js and React Three Fiber, so they stay
 * out of the main bundle. It draws over the whole stage, on a transparent canvas that takes no input itself.
 */
export default function PlanetViewerScene({ poster, surface, controlsSlot, onReady, onStance, onContextLost }: ExperienceSceneProps) {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const view = useRef<View>(null);
  const [paused, setPaused] = useState(false);
  const [away, setAway] = useState(false);
  const [prepared, setPrepared] = useState(false);
  const onScreen = useOnScreen(surface);
  const stood = useCallback((stance: Stance) => {
    setAway(stance !== "home");
    onStance(stance);
  }, [onStance]);
  const prepare = useCallback(() => setPrepared(true), []);
  const drawing = prepared && onScreen; // until the planet is prepared the poster hides the canvas

  // A lost context arrives as a DOM event, outside rendering, so it is reported to the launcher, which
  // goes back to the poster and says so. A layout effect in this parent of <Canvas> is removed before
  // R3F starts its teardown, which forces a context loss of its own when the scene closes.
  useLayoutEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const lost = () => onContextLost();
    canvas.addEventListener("webglcontextlost", lost);
    return () => canvas.removeEventListener("webglcontextlost", lost);
  }, [onContextLost]);

  return <>
    {/* Hidden from assistive technology: `surface`, which takes the focus and the keys, is named and described. */}
    <Canvas ref={canvasRef} aria-hidden="true" style={{ pointerEvents: "none" }}
      frameloop={drawing ? "demand" : "never"} dpr={DPR} camera={CAMERA} gl={GL}>
      <Backdrop />
      <ViewRig poster={poster} surface={surface} still={paused || !drawing} viewRef={view} onStance={stood} onDrawn={onReady}>
        <PlanetModel onPrepared={prepare} />
      </ViewRig>
    </Canvas>
    {controlsSlot && createPortal(<>
      {/* Only once there is something to reset. Focus goes back to the planet, because the button then goes. */}
      {away && <button type="button" className="text-action cursor-pointer" onClick={() => {
        surface.focus({ preventScroll: true });
        view.current?.reset();
      }}>Reset view</button>}
      <button type="button" className="text-action cursor-pointer" onClick={() => setPaused(!paused)}>
        {paused ? "Resume motion" : "Pause motion"}
      </button>
    </>, controlsSlot)}
  </>;
}
