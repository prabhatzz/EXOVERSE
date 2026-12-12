import { Component, lazy, Suspense, useEffect, useId, useRef, useState, type ComponentType, type LazyExoticComponent, type ReactNode } from "react";
import { EvidenceBadge } from "../../topic/components/TopicHero";
// ?no-inline: emitted as its own file (not a data URI in the JS bundle), fetched only when the fallback renders.
import fallbackImage from "../assets/planet-viewer-fallback.svg?no-inline";
import { useExperience } from "../hooks";
import type { ExperienceDetail, ExperienceSummary } from "../types";
import { hasWebGL2 } from "../webgl";

type SceneComponent = ComponentType<{ experience: ExperienceDetail }>;
type SceneModule = { default: SceneComponent };

// The dynamic import makes Vite put the scene (and, from Slice 5, Three.js and R3F) in its own chunk,
// fetched only when this function runs: on Launch, never on page load.
const importScene = (): Promise<SceneModule> => import("../scene/PlanetViewerScene");

const CAPTION = "Illustrative visualization. Shape only; it does not show this world’s real surface, colour or atmosphere.";

/** Catches a failed chunk import (or, from Slice 5, a render error). Reset by changing its key. */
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
  return <figure className="flex h-full flex-col items-center justify-center gap-2 p-4 text-center">
    <img src={fallbackImage} width={640} height={360} className="min-h-0 w-full flex-1 object-contain"
      alt="Illustrative outline of a generic sphere with a latitude and longitude grid" />
    {/* Image class (Visual Guide §14.3): the mark is decorative, the words carry the meaning. */}
    <figcaption className="text-sm text-mist">
      <span className="font-mono text-starlight"><span aria-hidden="true">◐ </span>Scientific visualization</span>
      {" · "}{CAPTION}
    </figcaption>
    <p role={alert ? "alert" : "status"}>{message}</p>
    {onRetry && <button type="button" className="min-h-11 text-ice underline" onClick={onRetry}>Try again</button>}
  </figure>;
}

const Loading = () => <div role="status" className="flex h-full items-center justify-center">
  <p className="font-mono text-sm text-mist">Loading visualization…</p>
</div>;

type Phase = "idle" | "no-webgl" | "open";

/**
 * Offers the topic's experience behind an explicit Launch. Nothing is fetched, imported or probed
 * until then. Every state renders inside one fixed-proportion frame, so nothing shifts.
 */
export function ExperienceLauncher({ experience, loadScene = importScene }: {
  experience: ExperienceSummary;
  /** Replaceable in tests only; jsdom cannot run the real scene. */
  loadScene?: () => Promise<SceneModule>;
}) {
  const headingId = useId();
  const [phase, setPhase] = useState<Phase>("idle");
  const [scene, setScene] = useState<{ Scene: LazyExoticComponent<SceneComponent>; attempt: number } | null>(null);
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
    setScene(current => ({ Scene: lazy(() => promise), attempt: (current?.attempt ?? 0) + 1 }));
  }

  function launch() {
    focusNext.current = "close";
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
  } else if (query.data && scene) {
    const { Scene } = scene;
    content = <SceneBoundary key={scene.attempt} fallback={
      <Fallback alert message="The interactive view couldn’t be loaded." onRetry={() => retry(startScene)} />}>
      <Suspense fallback={<Loading />}>
        <figure className="relative h-full">
          <Scene experience={query.data} />
          <p className="absolute left-3 top-3 rounded bg-void/80 px-2 py-1 text-sm">
            <span className="sr-only">Evidence: </span><EvidenceBadge evidence={query.data.evidenceLabel} />
          </p>
          <figcaption className="absolute inset-x-0 bottom-0 bg-void/80 p-2 text-sm text-mist">{CAPTION}</figcaption>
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
  </section>;
}
