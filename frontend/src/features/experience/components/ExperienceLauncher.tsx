import { Component, lazy, Suspense, useCallback, useEffect, useId, useRef, useState, type ComponentType, type KeyboardEvent as ReactKeyboardEvent, type MouseEvent, type ReactNode, type RefObject } from "react";
import { createPortal } from "react-dom";
import { useLocation, useNavigate, useSearchParams } from "react-router";
import { EvidenceBadge } from "../../../components/science/EvidenceBadge";
import { VisualClassMark } from "../../../components/science/VisualClassMark";
import { playCue } from "../../../components/universe/sound";
import { Words } from "../../../components/universe/Words";
import { prefersReducedMotion, usePrefersReducedMotion } from "../../../lib/reducedMotion";
import posterLarge from "../assets/imagined-world-1600.webp";
import posterSmall from "../assets/imagined-world-900.webp";
import { useExperience } from "../hooks";
import type { SyntheticPlanetSummary } from "../synthetic";
import type { ExperienceSceneProps, Stance } from "../types";
import { hasWebGL2 } from "../webgl";

type SceneComponent = ComponentType<ExperienceSceneProps>;
type SceneModule = { default: SceneComponent };

// The dynamic import makes Vite put the scene, Three.js and R3F in their own chunk,
// fetched only when this function runs: on entering, never on page load.
const importScene = (): Promise<SceneModule> => import("../scene/PlanetViewerScene");

/** The address of an open observatory: ?view=observatory. Refresh keeps it, Back leaves it, and it can be shared. */
const VIEW = "view", OBSERVATORY = "observatory";

const REDUCED_MOTION_MESSAGE = "Your device is set to reduce motion, so the planet stays still.";
const NO_WEBGL_MESSAGE = "This browser can’t move the planet because WebGL 2 isn’t available, so it stays still.";

/** For how long, in milliseconds, a second press of a key belongs to the first: the focus has moved on meanwhile. */
const SAME_PRESS = 400;

/** Catches a failed chunk import or a render error in the scene. Reset by changing its key. */
class SceneBoundary extends Component<{ onFailed: () => void; children: ReactNode }, { failed: boolean }> {
  state = { failed: false };
  static getDerivedStateFromError() {
    return { failed: true };
  }
  componentDidCatch() {
    this.props.onFailed();
  }
  render() {
    return this.state.failed ? null : this.props.children;
  }
}

type SceneState = "loading" | "ready" | "failed" | "lost";

/** What entering starts. Reduced motion is checked first, so nothing is then probed or loaded. */
function beginSession(loadScene: () => Promise<SceneModule>) {
  const blocked = prefersReducedMotion() ? REDUCED_MOTION_MESSAGE : hasWebGL2() ? null : NO_WEBGL_MESSAGE;
  return { blocked, ...(blocked ? { Scene: null } : loadLazily(loadScene)), attempt: 0, state: "loading" as SceneState };
}

function loadLazily(loadScene: () => Promise<SceneModule>) {
  const promise = loadScene();
  // The boundary reports a rejection once the scene renders; until then it must not go unhandled.
  promise.catch(() => {});
  return { Scene: lazy(() => promise) };
}

/**
 * The entered planet. It exists only while the address says so, which is why its scene, request and WebGL
 * probe cannot start any earlier. The poster stays underneath until the scene has drawn the same picture.
 */
function Observatory({ experience, showEvidence, loadScene, poster, closeRef, surfaceRef, onLive, onStance, onClose }: {
  experience: SyntheticPlanetSummary;
  showEvidence: boolean;
  loadScene: () => Promise<SceneModule>;
  poster: HTMLElement | null;
  closeRef: React.RefObject<HTMLButtonElement | null>;
  surfaceRef: React.RefObject<HTMLDivElement | null>;
  onLive: (live: boolean) => void;
  onStance: (stance: Stance) => void;
  onClose: (event: MouseEvent) => void;
}) {
  const legendId = useId(), descriptionId = useId();
  const reducedMotion = usePrefersReducedMotion();
  const [session, setSession] = useState(() => beginSession(loadScene));
  const [surface, setSurface] = useState<HTMLDivElement | null>(null);
  const [controlsSlot, setControlsSlot] = useState<HTMLElement | null>(null);
  // Also when reduced motion is turned on while the planet is live: the scene unmounts and frees the GPU.
  const blocked = session.blocked ?? (reducedMotion ? REDUCED_MOTION_MESSAGE : null);
  const { query, notFound } = useExperience(experience.slug, session.blocked === null);
  const { state, attempt, Scene } = session;
  const broken = state === "failed" || state === "lost";
  const showScene = !blocked && !broken && Scene !== null && !query.isError;
  const live = showScene && state === "ready";

  useEffect(() => {
    onLive(live);
    return () => onLive(false);
  }, [live, onLive]);

  const setState = useCallback((next: SceneState) => setSession(current => ({ ...current, state: next })), []);
  const ready = useCallback(() => setState("ready"), [setState]);
  const lost = useCallback(() => setState("lost"), [setState]);
  const failed = useCallback(() => setState("failed"), [setState]);
  const attachSurface = useCallback((element: HTMLDivElement | null) => {
    surfaceRef.current = element;
    setSurface(element);
  }, [surfaceRef]);

  function retry() {
    if (broken) setSession(current => ({ ...current, ...loadLazily(loadScene), attempt: current.attempt + 1, state: "loading" }));
    if (query.isError) void query.refetch();
    closeRef.current?.focus(); // the button pressed is about to go
  }

  const problem = broken ? state === "lost" ? "The interactive view stopped working." : "The interactive view couldn’t be loaded."
    : query.isError ? notFound ? "This visualization is no longer available." : "The visualization couldn’t be loaded." : null;

  return <>
    {showScene && <>
      <div aria-hidden="true" className={`pointer-events-none absolute inset-0 z-0 transition-opacity duration-500 ${live ? "opacity-100" : "opacity-0"}`}>
        {surface && poster && <SceneBoundary key={attempt} onFailed={failed}>
          <Suspense fallback={null}>
            <Scene poster={poster} surface={surface} controlsSlot={controlsSlot} onReady={ready} onStance={onStance} onContextLost={lost} />
          </Suspense>
        </SceneBoundary>}
      </div>
      <div aria-hidden="true" className="world-shade" />
      {/* The planet's own place, not the page's: outside it, scrolling and touches stay with the page. */}
      {poster && createPortal(<div ref={attachSurface} role="application" tabIndex={0} aria-label={`3D view of ${experience.title}`}
        aria-describedby={query.data?.description ? `${descriptionId} ${legendId}` : legendId}
        className="world-surface" />, poster)}
    </>}

    <div className="glass comes-forward z-10 mt-4 px-5 pt-4 pb-5 max-plate:min-h-[10.5rem]">
      {showEvidence && query.data && !problem && <p className="flex"><span className="chip min-h-8">
        <span className="sr-only">Evidence for this view: </span><EvidenceBadge evidence={query.data.evidenceLabel} />
      </span></p>}
      {query.data?.description && !problem && <p id={descriptionId} className="mt-3 max-w-[30rem] leading-relaxed text-mist">{query.data.description}</p>}
      {blocked ? <p role="status" className="mt-3 max-w-[30rem]">{blocked}</p>
        : problem ? <p role="alert" className="mt-3 max-w-[30rem]">{problem}</p>
          : <p role="status" className={live ? "sr-only" : "caption mt-3 text-mist"}>{live ? "The planet is ready to explore." : "Loading visualization…"}</p>}
      <div className="mt-4 flex flex-wrap items-center gap-x-5">
        <button ref={closeRef} type="button" onClick={onClose} data-lean className="glass glass-button min-h-11">Close</button>
        {problem && !notFound && <button type="button" className="text-action cursor-pointer" onClick={retry}>Try again</button>}
      </div>
    </div>

    {showScene && <div className="world-legend glass">
      <p id={legendId} className="text-[13px] leading-snug text-mist">
        <span className="pointer-coarse:hidden">Drag to turn, scroll to zoom, click a place to bring it round.</span>
        <span className="hidden pointer-coarse:inline">Drag to turn, pinch to zoom, tap a place to bring it round.</span>
        {" "}<span className="pointer-coarse:hidden">Keys: arrows turn, + and − zoom, R resets, Esc leaves.</span>
      </p>
      <div ref={setControlsSlot} data-testid="experience-controls" className="flex min-h-11 gap-5 text-sm" />
    </div>}
  </>;
}

/**
 * In one column the planet stands below the words, so it changes place when they do: on entering, when the
 * description arrives, on leaving. Its box, which the scene measures, moves at once; the picture in it glides
 * after, from wherever it is at that moment. Before entering nothing glides, so a page that loads does not sway.
 */
function useGlidingPoster(stageRef: RefObject<HTMLDivElement | null>, poster: HTMLElement | null) {
  useEffect(() => {
    const stage = stageRef.current, picture = poster?.querySelector("img");
    if (!stage || !poster || !picture || typeof ResizeObserver !== "function") return;
    const middle = (box: DOMRect) => box.top + box.height / 2;
    let last: { open: boolean; middle: number; size: number; stageWidth: number } | null = null;
    const observer = new ResizeObserver(() => {
      const around = stage.getBoundingClientRect(), disc = poster.getBoundingClientRect(), shown = picture.getBoundingClientRect();
      const now = { open: stage.hasAttribute("data-open"), middle: middle(disc) - around.top, size: disc.width, stageWidth: around.width };
      const before = last;
      last = now;
      if (!before || !(now.open || before.open) || before.stageWidth !== now.stageWidth || stage.hasAttribute("data-live") || prefersReducedMotion()) return;
      const away = before.middle + (middle(shown) - middle(disc)) - now.middle;
      if (Math.abs(away) < 1 && Math.abs(before.size - now.size) < 1) return;
      picture.getAnimations().forEach(glide => glide.cancel());
      picture.animate([{ translate: `0 ${away}px`, scale: before.size / now.size }, { translate: "0 0", scale: 1 }],
        { duration: 600, easing: "cubic-bezier(0.16, 1, 0.3, 1)" });
    });
    observer.observe(stage); // told before the new layout is painted, so the picture never shows in the new place first
    return () => observer.disconnect();
  }, [stageRef, poster]);
}

/**
 * The opening stage of a page that has a planet: the planet is the page's background, and the page's own title
 * and values stand around it. There is no viewer to open. Entering brings the same planet to life where it
 * already is.
 *
 * Until then nothing is fetched, imported or probed: what shows is a small picture taken from the scene itself.
 */
export function ExperienceLauncher({ experience, showEvidence = true, loadScene = importScene, facts, companion, children }: {
  /** Synthetic only: everything drawn here is invented, and a real world must never be shown with it (VIS-C12). */
  experience: SyntheticPlanetSummary;
  /** Topic experiences always show their evidence label. Only the local demo, whose data makes no scientific claim, hides it. */
  showEvidence?: boolean;
  /** Replaceable in tests only; jsdom cannot run the real scene. */
  loadScene?: () => Promise<SceneModule>;
  /** Values to set out beside the planet. */
  facts?: ReactNode;
  /** The companion, beside the planet until the visitor enters. It then goes ahead and leaves the planet to them. */
  companion?: ReactNode;
  /** The page's title and introduction. */
  children: ReactNode;
}) {
  const headingId = useId();
  const [search] = useSearchParams();
  const { state: entry, pathname, key } = useLocation() as { state: { entered?: boolean } | null; pathname: string; key: string };
  const navigate = useNavigate();
  const open = search.get(VIEW) === OBSERVATORY;
  const [poster, setPoster] = useState<HTMLElement | null>(null);
  const [live, setLive] = useState(false);
  const [stance, setStance] = useState<Stance>("home");
  const stageRef = useRef<HTMLDivElement>(null);
  const enterRef = useRef<HTMLButtonElement>(null);
  const closeRef = useRef<HTMLButtonElement>(null);
  const surfaceRef = useRef<HTMLDivElement>(null);
  const wasOpen = useRef(open);
  useGlidingPoster(stageRef, poster);

  // The address answers a moment after it is asked to change. Another step meanwhile would be one too many: a second
  // step in, or a step back out of the page itself.
  const stepping = useRef(false), steppedAt = useRef(-Infinity);
  useEffect(() => { stepping.current = false; }, [key]);

  // Entering, leaving and the browser's Back all arrive here as a change of address.
  useEffect(() => {
    if (open === wasOpen.current) return;
    wasOpen.current = open;
    steppedAt.current = performance.now();
    playCue(open ? "enter" : "leave");
    const target = open ? surfaceRef.current ?? closeRef.current : enterRef.current;
    target?.focus({ preventScroll: true });
    if (open) poster?.scrollIntoView?.({ block: "nearest", behavior: prefersReducedMotion() ? "instant" : "smooth" });
  }, [open, poster]);

  function go(view: string | null, options: { replace?: boolean; state?: { entered: boolean } }) {
    stepping.current = true;
    const next = new URLSearchParams(search);
    if (view) next.set(VIEW, view);
    else next.delete(VIEW);
    void navigate({ pathname, search: next.toString() }, { preventScrollReset: true, ...options });
  }
  const enter = () => go(OBSERVATORY, { state: { entered: true } });
  const close = useCallback(() => {
    if (stepping.current) return;
    if (entry?.entered) {
      stepping.current = true;
      void navigate(-1); // the page this one was entered from
    } else go(null, { replace: true }); // opened from a link: there is nothing to go back to
  // eslint-disable-next-line react-hooks/exhaustive-deps -- `go` is made of the values listed
  }, [entry, navigate, pathname, search]);

  /** Enter observatory and Close stand in for each other, so the second half of a double press must not undo the first. */
  function isSamePress({ detail: clicks }: MouseEvent) { // no clicks: it was pressed with a key
    return stepping.current || clicks > 1 || (clicks === 0 && performance.now() - steppedAt.current < SAME_PRESS);
  }
  /** A button is pressed again for every repeat of a held Enter, and by then it is another button. */
  function ignoreHeldEnter(event: ReactKeyboardEvent) {
    if (event.key === "Enter" && event.repeat) event.preventDefault();
  }

  // The only listener outside the stage. Escape in the site's search box, above the page, is not for the planet.
  useEffect(() => {
    if (!open) return;
    const onKeyDown = (event: KeyboardEvent) => {
      const page = stageRef.current?.closest("main") ?? document.body;
      if (event.key === "Escape" && !event.repeat && !event.defaultPrevented && event.target instanceof Node
        && (event.target === document.body || page.contains(event.target))) close();
    };
    document.addEventListener("keydown", onKeyDown);
    return () => document.removeEventListener("keydown", onKeyDown);
  }, [open, close]);

  return <div ref={stageRef} onKeyDown={ignoreHeldEnter} data-open={open || undefined} data-live={live || undefined} data-stance={stance} className="world-stage">
    <div className="world-copy">
      {children}
      <section aria-labelledby={headingId} className="mt-7 max-w-[30rem]">
        <h2 id={headingId} className="relative z-10 text-lg"><Words>{experience.title}</Words></h2>
        {open
          ? <Observatory experience={experience} showEvidence={showEvidence} loadScene={loadScene} poster={poster}
            closeRef={closeRef} surfaceRef={surfaceRef} onLive={setLive} onStance={setStance} onClose={event => { if (!isSamePress(event)) close(); }} />
          : <div className="relative z-10 mt-4 flex flex-wrap items-center gap-x-5 gap-y-2">
            <button ref={enterRef} type="button" onClick={event => { if (!isSamePress(event)) enter(); }} data-lean className="glass glass-button glass-button-lit">Enter observatory</button>
            <p className="text-sm text-mist">Turn the planet and move closer. The 3D view loads when you enter.</p>
          </div>}
      </section>
    </div>

    <svg aria-hidden="true" viewBox="-2.6 -1.3 5.2 2.6" className="world-orbit" fill="none" stroke="currentColor">
      <path d="M-2.6 1.9 C-1.75 0.78 -0.6 -0.02 1.1 -0.17 S2.2 -0.2 2.6 -0.2" vectorEffect="non-scaling-stroke" strokeWidth="1" />
    </svg>
    <div ref={setPoster} className="world-disc">
      <img src={posterLarge} srcSet={`${posterSmall} 900w, ${posterLarge} 1600w`} sizes="(min-width: 56.25rem) min(100vw, 170svh), 200vw"
        width={1600} height={1600} fetchPriority="high" className="world-poster"
        alt="An imagined rocky world, half in shadow, with cratered highlands along its lit side" />
      {companion}
    </div>
    {facts}
    <p className="world-caption"><VisualClassMark of="artist" /><span><span className="text-starlight">Artist’s impression.</span> The
      surface is invented, and so are its light{companion ? ", its slow turn and the astronaut" : " and slow turn"}. It is not an observation, and it does not show this world’s real
      surface, colour, atmosphere or rotation.</span></p>
  </div>;
}
