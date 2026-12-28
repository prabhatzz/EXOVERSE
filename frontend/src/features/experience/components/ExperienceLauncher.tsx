import { Component, lazy, Suspense, useCallback, useEffect, useId, useRef, useState, type ComponentType, type LazyExoticComponent, type ReactNode } from "react";
import { EvidenceBadge } from "../../../components/science/EvidenceBadge";
// ?no-inline: emitted as its own file (not a data URI in the JS bundle), fetched only when the fallback renders.
import fallbackImage from "../assets/planet-viewer-fallback.svg?no-inline";
import { useExperience } from "../hooks";
import { prefersReducedMotion, usePrefersReducedMotion } from "../reducedMotion";
import type { ExperienceSceneProps, ExperienceSummary } from "../types";
import { hasWebGL2 } from "../webgl";

type SceneComponent = ComponentType<ExperienceSceneProps>;
type SceneModule = { default: SceneComponent };

// The dynamic import makes Vite put the scene, Three.js and R3F in their own chunk,
// fetched only when this function runs: on Launch, never on page load.
const importScene = (): Promise<SceneModule> => import("../scene/PlanetViewerScene");

const CAPTION = "Illustrative visualization. Shape only; it does not show this world’s real surface, colour or atmosphere.";

/** Image class (Visual Guide §14.3), then the disclaimer. The mark is decorative, the words carry the meaning. */
const CaptionText = () => <>
  <span className="font-mono text-starlight"><span aria-hidden="true">◐ </span>Scientific visualization</span>
  {" · "}{CAPTION}
</>;

/** Catches a failed chunk import or a render error in the scene. Reset by changing its key. */
class SceneBoundary extends Component<{ fallback: ReactNode; children: ReactNode }, { failed: boolean }> {
  state = { failed: false };
  static getDerivedStateFromError() {
    return { failed: true };
  }
  render() {
    return this.state.failed ? this.props.fallback : this.props.children;
  }
}

function Fallback({ message, alert = false, onRetry }: { message: string; alert?: boolean; onRetry?: () => void }) {
  // Below sm the frame is only 160 to 360 px tall, so the text and spacing tighten and the illustration takes
  // what is left. "safe" centring starts at the top instead of cutting off both ends if it still overflows,
  // for example with enlarged text, and the frame then scrolls rather than hiding the message or Try again.
  return <figure className="flex h-full flex-col items-center justify-center-safe gap-2 overflow-y-auto p-4 text-center max-sm:gap-1 max-sm:p-2">
    <img src={fallbackImage} width={640} height={360} className="min-h-0 w-full flex-1 object-contain"
      alt="Illustrative outline of a generic sphere with a latitude and longitude grid" />
    <figcaption className="text-sm text-mist max-sm:text-xs"><CaptionText /></figcaption>
    <p role={alert ? "alert" : "status"} className="max-sm:text-sm">{message}</p>
    {onRetry && <button type="button" className="min-h-11 text-ice underline" onClick={onRetry}>Try again</button>}
  </figure>;
}

const Loading = () => <div role="status" className="flex h-full items-center justify-center">
  <p className="font-mono text-sm text-mist">Loading visualization…</p>
</div>;

type Phase = "idle" | "no-webgl" | "reduced-motion" | "open";

const REDUCED_MOTION_MESSAGE = "Your device is set to reduce motion, so a static illustration is shown instead of the interactive view.";

/**
 * Offers the topic's experience behind an explicit Launch. Nothing is fetched, imported or probed
 * until then. Every state renders inside one fixed-proportion frame, so nothing shifts.
 */
export function ExperienceLauncher({ experience, showEvidence = true, loadScene = importScene }: {
  experience: ExperienceSummary;
  /** Topic experiences always show their evidence label. Only the local demo, whose data makes no scientific claim, hides it. */
  showEvidence?: boolean;
  /** Replaceable in tests only; jsdom cannot run the real scene. */
  loadScene?: () => Promise<SceneModule>;
}) {
  const headingId = useId();
  const reducedMotion = usePrefersReducedMotion();
  const [phase, setPhase] = useState<Phase>("idle");
  const [scene, setScene] = useState<{ Scene: LazyExoticComponent<SceneComponent>; attempt: number; lost: boolean } | null>(null);
  const [controlsSlot, setControlsSlot] = useState<HTMLDivElement | null>(null);
  const { query, notFound } = useExperience(experience.slug, phase === "open");
  const launchRef = useRef<HTMLButtonElement>(null);
  const closeRef = useRef<HTMLButtonElement>(null);
  const focusNext = useRef<"launch" | "close" | null>(null);

  // Runs after every render, so focus moves once the target button exists.
  useEffect(() => {
    const target = focusNext.current;
    focusNext.current = null;
    if (target === "launch") launchRef.current?.focus();
    if (target === "close") closeRef.current?.focus();
  });

  function startScene() {
    const promise = loadScene();
    // The boundary reports a rejection once the scene renders; until then it must not go unhandled.
    promise.catch(() => {});
    setScene(current => ({ Scene: lazy(() => promise), attempt: (current?.attempt ?? 0) + 1, lost: false }));
  }

  // Stable, so the scene subscribes to context loss once. After Close there is no scene left to mark.
  const markContextLost = useCallback(() => setScene(current => current && { ...current, lost: true }), []);

  function launch() {
    focusNext.current = "close";
    // Blueprint v0.3: reduced motion gets the static illustration. Read now rather than from the last render,
    // so a setting changed just before the click counts; checked first, so nothing is probed or loaded.
    if (prefersReducedMotion()) {
      setPhase("reduced-motion");
      return;
    }
    if (!hasWebGL2()) {
      setPhase("no-webgl");
      return;
    }
    startScene(); // the chunk loads in parallel with the experience request enabled below
    setPhase("open");
  }

  function close() {
    focusNext.current = "launch";
    setPhase("idle");
    setScene(null);
  }

  function retry(action: () => void) {
    focusNext.current = "close";
    action();
  }

  let content: ReactNode;
  if (phase === "idle") {
    content = <div className="flex h-full flex-col items-center justify-center gap-4 p-6 text-center">
      <p className="max-w-prose text-mist">An interactive 3D view. It loads only when you launch it.</p>
      <button ref={launchRef} type="button" onClick={launch}
        className="min-h-11 rounded border border-ice px-6 text-ice">Launch experience</button>
    </div>;
  } else if (phase === "no-webgl") {
    content = <Fallback message="This browser can’t run the interactive view because WebGL 2 isn’t available. A static illustration is shown instead." />;
  } else if (phase === "reduced-motion" || reducedMotion) {
    // Also when reduced motion is turned on while the viewer is open: the scene unmounts and frees the GPU.
    content = <Fallback message={REDUCED_MOTION_MESSAGE} />;
  } else if (scene?.lost) {
    content = <Fallback alert message="The interactive view stopped working." onRetry={() => retry(startScene)} />;
  } else if (query.data && scene) {
    const { Scene } = scene;
    content = <SceneBoundary key={scene.attempt} fallback={
      <Fallback alert message="The interactive view couldn’t be loaded." onRetry={() => retry(startScene)} />}>
      <Suspense fallback={<Loading />}>
        {/* Below sm the caption gets its own row under the canvas, and the canvas takes the rest of the frame:
            laid over a phone-width frame it would hide a third to two thirds of the sphere. From sm it fits
            under the sphere, so it lies over the foot of the frame. */}
        <figure className="relative grid h-full grid-cols-1 grid-rows-[minmax(0,1fr)_auto] sm:block">
          <Scene experience={query.data} controlsSlot={controlsSlot} onContextLost={markContextLost} />
          {showEvidence && <p className="absolute left-3 top-3 rounded bg-void/80 px-2 py-1 text-sm">
            <span className="sr-only">Evidence: </span><EvidenceBadge evidence={query.data.evidenceLabel} />
          </p>}
          <figcaption className="bg-void/80 px-2 py-1 text-xs text-mist sm:absolute sm:inset-x-0 sm:bottom-0 sm:p-2 sm:text-sm">
            <CaptionText />
          </figcaption>
        </figure>
      </Suspense>
    </SceneBoundary>;
  } else if (query.isError) {
    content = notFound
      ? <Fallback alert message="This visualization is no longer available." />
      : <Fallback alert message="The visualization couldn’t be loaded." onRetry={() => retry(() => void query.refetch())} />;
  } else {
    content = <Loading />;
  }

  return <section aria-labelledby={headingId} className="space-y-3">
    <div className="flex min-h-11 flex-wrap items-end justify-between gap-3">
      <div>
        <p className="font-mono text-sm uppercase tracking-widest text-ice">Visualization</p>
        <h2 id={headingId}>{experience.title}</h2>
      </div>
      {phase !== "idle" && <button ref={closeRef} type="button" onClick={close}
        className="min-h-11 rounded border border-dim/60 px-4">Close</button>}
    </div>
    <div data-testid="experience-frame"
      className="relative aspect-video max-h-[70svh] w-full overflow-hidden rounded border border-dim/40 bg-surface">
      {content}
    </div>
    {/* Reserved from Launch, before the scene arrives, so its controls appear without moving the page.
        The heights match the scene's control row: hint above one row of 44px buttons (72px); two rows of
        buttons on viewports under 358px, where seven buttons and the page padding no longer fit (124px);
        hint and buttons side by side from md (44px). */}
    {phase === "open" && <div ref={setControlsSlot} data-testid="experience-controls"
      className="min-h-[4.5rem] max-[358px]:min-h-[7.75rem] md:min-h-11" />}
  </section>;
}
