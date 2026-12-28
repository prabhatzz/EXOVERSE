import { createRoot, extend, type ReconcilerRoot, type RootStore } from "@react-three/fiber";
import { act } from "@testing-library/react";
import { Mesh, ShaderMaterial, SphereGeometry, Texture, type WebGLRenderer } from "three";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { PlanetModel } from "./PlanetModel";
import type { Surface } from "./surface";

// The scene is React Three Fiber's own, on a renderer that draws nothing and notes what it is asked to draw. How a
// surface is made is surface.test.ts's; here each one is finished, or fails, when the test says so.
interface Drawing { width: number; signal: AbortSignal; surface: Surface; finish: () => Promise<void>; fail: () => Promise<void> }
const made = vi.hoisted(() => ({ drawings: [] as Drawing[], freed: new Set<unknown>(), shaders: Promise.resolve() }));
vi.mock("./surface", async (original) => ({
  ...await original<typeof import("./surface")>(),
  drawSurface: (_: unknown, width: number, signal: AbortSignal) => new Promise((resolve, reject) => {
    const surface = { colour: new Texture(), normal: new Texture(), dispose: () => made.freed.add(surface) };
    // As the real one does: ended early, it frees what it had and resolves to null.
    const finish = () => act(async () => { if (signal.aborted) { surface.dispose(); resolve(null); } else resolve(surface); });
    made.drawings.push({ width, signal, surface, finish, fail: () => act(async () => reject(new Error("no memory"))) });
  }),
}));

extend({ Mesh, ShaderMaterial, SphereGeometry }); // <Canvas> does this itself, for all of Three.js

let root: ReconcilerRoot<HTMLCanvasElement>, store: RootStore;
/** A canvas that changes size loses what was drawn on it. */
let cleared = false;
/** Every frame that was drawn: which surface the planet wore, and whether that was still on the GPU. */
let frames: { worn: Surface | null; alive: boolean }[] = [];
const uniforms = () => ((store.getState().scene.children[0] as Mesh).material as ShaderMaterial).uniforms;
const worn = () => made.drawings.find(({ surface }) => surface.colour === uniforms().colourMap!.value && surface.normal === uniforms().normalMap!.value)?.surface ?? null;
const renderer = () => ({
  domElement: document.createElement("canvas"), xr: { addEventListener: () => {}, removeEventListener: () => {} }, shadowMap: {},
  getContext: () => ({ getExtension: () => null }), // a browser that does not name its graphics card
  setPixelRatio: () => {}, setSize: () => { cleared = true; }, compileAsync: () => made.shaders,
  render: () => { cleared = false; const surface = worn(); frames.push({ worn: surface, alive: surface !== null && !made.freed.has(surface) }); },
}) as unknown as WebGLRenderer;

async function open(width: number, height: number, dpr = 1) {
  root = createRoot(document.createElement("canvas"));
  await act(async () => {
    await root.configure({ gl: renderer(), size: { width, height, top: 0, left: 0 }, dpr, frameloop: "demand" });
    store = root.render(<PlanetModel onPrepared={() => {}} />);
  });
}
/** The window changes, and the scene draws a frame at its new size, as it does in the browser. */
const resize = (width: number, height: number) => act(async () => {
  store.getState().setSize(width, height);
  store.getState().advance(0);
});
const frame = () => act(async () => store.getState().advance(0));
const latest = () => made.drawings.at(-1)!;

beforeEach(() => {
  made.drawings = [];
  made.freed.clear();
  made.shaders = Promise.resolve();
  vi.spyOn(console, "warn").mockImplementation(() => {}); // R3F's clock is one that Three.js has replaced
});
afterEach(async () => {
  await act(async () => root.unmount());
  vi.restoreAllMocks();
});

/** Opens the planet and waits for its first surface; frames count from there. */
async function opened(width: number, height: number, dpr?: number) {
  await open(width, height, dpr);
  await latest().finish();
  frames = [];
  return latest().surface;
}

it.each([
  ["a window that widens", [1100, 800], [1300, 800], 1, 4096],
  ["a window that narrows", [1300, 800], [1100, 800], 1, 2048],
  ["a phone turned on its side", [390, 844], [844, 390], 2, 4096],
  ["a phone turned upright again", [844, 390], [390, 844], 2, 2048],
] as const)("keeps the planet's surface through %s, until the next one is drawn", async (_, from, to, dpr, width) => {
  const first = await opened(from[0], from[1], dpr);
  await resize(to[0], to[1]);
  await frame();
  expect(latest().width).toBe(width); // the change does ask for another surface, or this proves nothing
  expect(worn()).toBe(first);
  expect(made.freed).toEqual(new Set());

  await latest().finish();
  expect(worn()).toBe(latest().surface);
  expect(made.freed).toEqual(new Set([first])); // and only now
  await frame();
  expect(frames.length).toBeGreaterThan(2);
  expect(frames.every(({ alive }) => alive)).toBe(true);
});

it("survives many quick changes: only the last surface is kept, every other one is freed", async () => {
  const first = await opened(1100, 800);
  for (const width of [1300, 1100, 1400, 1000, 1500]) await resize(width, 800);
  // Those that were begun and left finish in any order; none of them may be put on.
  const begun = made.drawings.slice(1), last = begun.pop()!;
  expect(begun.length).toBeGreaterThan(1);
  expect(begun.every(({ signal }) => signal.aborted)).toBe(true);
  for (const { finish } of [...begun].reverse()) await finish();
  expect(worn()).toBe(first);

  await last.finish();
  await frame();
  expect(worn()).toBe(last.surface);
  expect(made.freed).toEqual(new Set([first, ...begun.map(({ surface }) => surface)]));
  expect(frames.every(({ alive }) => alive)).toBe(true);
});

it("never puts on a surface that was drawn in time but is outdated when the scene's shaders are ready", async () => {
  const first = await opened(1100, 800);
  let shadersReady = () => {};
  made.shaders = new Promise((resolve) => { shadersReady = resolve; });
  await resize(1300, 800);
  const outdated = latest();
  await outdated.finish(); // drawn in full, before anything has ended it: only the shaders are still awaited
  await resize(1100, 800);
  await resize(1400, 800);
  const last = latest();
  expect(outdated.signal.aborted).toBe(true);
  expect(last).not.toBe(outdated);
  expect(made.freed).toEqual(new Set()); // it is still held, so what becomes of it is decided below

  await act(async () => shadersReady());
  await frame();
  expect(worn()).toBe(first);
  expect(made.freed).toEqual(new Set([outdated.surface]));

  await last.finish();
  await frame();
  expect(worn()).toBe(last.surface);
  expect(made.freed).toEqual(new Set([outdated.surface, first]));
  expect(frames.some(({ worn }) => worn === outdated.surface)).toBe(false);
  expect(frames.every(({ alive }) => alive)).toBe(true);
});

it("is on the canvas again as soon as the canvas has changed size, not a frame later", async () => {
  await opened(1300, 800);
  await act(async () => store.getState().setSize(1400, 800)); // no frame has come round yet
  expect(frames.length).toBe(1);
  expect(cleared).toBe(false);
});

it("draws nothing again when the window comes back to the size its surface was made for", async () => {
  const first = await opened(1100, 800);
  await resize(1300, 800);
  const left = latest();
  await resize(1100, 800);
  expect(made.drawings).toHaveLength(2);
  expect(left.signal.aborted).toBe(true);
  await left.finish();
  expect(worn()).toBe(first);
  expect(made.freed).toEqual(new Set([left.surface]));
});

it("asks for a frame when a new surface is on, for a visitor who has paused the motion", async () => {
  await opened(1100, 800);
  await resize(1300, 800);
  const asked = vi.fn();
  act(() => store.setState({ invalidate: asked }));
  await latest().finish();
  expect(asked).toHaveBeenCalled();
});

it("keeps the planet as it is when a replacement cannot be drawn", async () => {
  const first = await opened(1100, 800);
  await resize(1300, 800);
  await latest().fail();
  await frame();
  expect(worn()).toBe(first);
  expect(frames.every(({ alive }) => alive)).toBe(true);
});

it("frees the surface when the scene closes, and one that was still being drawn", async () => {
  const first = await opened(1100, 800);
  await resize(1300, 800);
  const pending = latest();
  await act(async () => root.unmount());
  expect(made.freed).toEqual(new Set([first]));
  expect(pending.signal.aborted).toBe(true);
  await pending.finish();
  expect(made.freed).toEqual(new Set([first, pending.surface]));
});
