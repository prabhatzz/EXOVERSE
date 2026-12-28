import type { Mesh, Scene, ShaderMaterial, WebGLRenderer, WebGLRenderTarget } from "three";
import { afterEach, expect, it, vi } from "vitest";
import { drawSurface, surfaceWidth } from "./surface";

afterEach(() => vi.unstubAllGlobals());

const context = (renderer: string | null) => ({
  getExtension: () => renderer === null ? null : { UNMASKED_RENDERER_WEBGL: 1 },
  getParameter: () => renderer,
}) as unknown as Parameters<typeof surfaceWidth>[0];

it.each([
  ["ANGLE (Intel, Intel(R) Iris(R) Xe Graphics Direct3D11)", 1440, 4096],
  ["ANGLE (Intel, Intel(R) Iris(R) Xe Graphics Direct3D11)", 780, 2048],
  ["ANGLE (Google, Vulkan 1.3.0 (SwiftShader Device (Subzero)), SwiftShader driver)", 2880, 1024],
  ["llvmpipe (LLVM 17.0.6, 256 bits)", 1440, 1024],
  ["ANGLE (Microsoft, Microsoft Basic Render Driver Direct3D11)", 1440, 1024],
  [null, 1440, 4096], // a browser that does not name its renderer
])("draws for %s at %d device pixels in %d", (renderer, pixels, width) => {
  expect(surfaceWidth(context(renderer), pixels)).toBe(width);
});

/** Stands in for the renderer: notes what it is asked to compile and draw, and into what. No GPU is involved. */
function fakeRenderer() {
  const screen = null, log: string[] = [], targets = new Set<WebGLRenderTarget>(), freed = new Set<WebGLRenderTarget>();
  const drawn: { target: WebGLRenderTarget; pixels: number; mipmaps: boolean; frame: number }[] = [];
  let target: WebGLRenderTarget | null = screen, frame = 0, compiled = () => {};
  vi.stubGlobal("requestAnimationFrame", (callback: () => void) => setTimeout(() => { frame++; callback(); }, 0));
  const shader = (scene: Scene) => ((scene.children[0] as Mesh).material as ShaderMaterial).fragmentShader;
  const renderer = {
    capabilities: { getMaxAnisotropy: () => 16 },
    getRenderTarget: () => target,
    setRenderTarget: (next: WebGLRenderTarget | null) => {
      target = next;
      if (next && !targets.has(next)) { targets.add(next); next.addEventListener("dispose", () => freed.add(next)); }
    },
    compileAsync: (scene: Scene) => {
      log.push(`compile ${shader(scene).length}`);
      return new Promise<void>(resolve => { compiled = () => { log.push(`compiled ${shader(scene).length}`); resolve(); }; setTimeout(compiled, 5); });
    },
    render: (scene: Scene) => {
      log.push(`draw ${shader(scene).length}`);
      drawn.push({ target: target!, pixels: target!.scissor.z * target!.scissor.w, mipmaps: target!.texture.generateMipmaps, frame });
    },
  };
  return { renderer: renderer as unknown as WebGLRenderer, log, drawn, targets, freed, current: () => target, shader };
}

it("never waits for a shader: each is compiled beside the page, and drawn with only once it is ready", async () => {
  const { renderer, log, current } = fakeRenderer();
  const drawing = drawSurface(renderer, 2048, new AbortController().signal);
  expect(current()).toBeNull(); // the scene's own frames in between go to the screen
  expect(await drawing).not.toBeNull();
  const order = [...new Set(log)];
  expect(order.map(entry => entry.split(" ")[0])).toEqual(["compile", "compiled", "draw", "compile", "compiled", "draw"]);
  expect(current()).toBeNull();
});

it("draws the whole surface a little in each frame, and makes the mipmaps once", async () => {
  const { renderer, drawn, targets } = fakeRenderer();
  await drawSurface(renderer, 4096, new AbortController().signal);
  expect(targets.size).toBe(2);
  const [ground, normal] = [...targets].map(target => drawn.filter(strip => strip.target === target));
  for (const strips of [ground!, normal!]) {
    expect(strips.reduce((sum, strip) => sum + strip.pixels, 0)).toBe(4096 * 2048);
    expect(new Set(strips.map(strip => strip.frame)).size).toBe(strips.length); // one strip a frame
    expect(strips.filter(strip => strip.mipmaps)).toEqual([strips.at(-1)]);
  }
  expect(Math.max(...ground!.map(strip => strip.pixels))).toBeLessThanOrEqual(2 ** 18);
});

it("stops when the visitor leaves before it is done, and keeps nothing on the GPU", async () => {
  const { renderer, drawn, targets, freed } = fakeRenderer(), leaving = new AbortController();
  // Leaves as the third strip is drawn, not when a timer next looks: the whole surface may be done by then.
  const render = renderer.render.bind(renderer);
  renderer.render = (scene, camera) => { render(scene, camera); if (drawn.length === 3) leaving.abort(); };
  expect(await drawSurface(renderer, 4096, leaving.signal)).toBeNull();
  expect(drawn).toHaveLength(3);
  expect(freed).toEqual(targets);
});

// The reason for all this: a driver prepares a shader in one go, and with a call for every use of the noise (eleven
// of them) that alone stopped the first visit for almost two seconds.
it("keeps the ground's shader small: one call for all its noise, one for all its craters", async () => {
  const { renderer } = fakeRenderer(), sources: string[] = [];
  const compile = renderer.compileAsync.bind(renderer);
  renderer.compileAsync = (scene, camera) => { sources.push(((scene.children[0] as Mesh).material as ShaderMaterial).fragmentShader); return compile(scene, camera); };
  await drawSurface(renderer, 1024, new AbortController().signal);
  const ground = sources[0]!;
  expect(ground.match(/\bnoise\(/g)).toHaveLength(2); // its definition and one call
  expect(ground.match(/pick\(cell/g)).toHaveLength(2); // whether there is a crater, and where
  expect(ground).toMatch(/l < layerCount/);
  expect(ground).toMatch(/i < bowlCount \* 8/);
});
