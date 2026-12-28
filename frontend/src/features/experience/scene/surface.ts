import {
  Data3DTexture, DataTexture, LinearFilter, LinearMipmapLinearFilter, Mesh, NearestFilter, OrthographicCamera, PlaneGeometry,
  RepeatWrapping, RGBAFormat, Scene, ShaderMaterial, WebGLRenderTarget, type IUniform, type Texture, type WebGLRenderer,
} from "three";

/**
 * The planet's surface is invented. It is worked out from 3D noise on the visitor's own GPU, so no image is
 * downloaded and nothing in it can be mistaken for data: no map, survey or observation goes in.
 *
 * It is drawn into textures wrapped round the sphere (longitude across, latitude down), when the scene opens and
 * again when the canvas has grown or shrunk enough to need another size (`surfaceWidth`). Working the noise out
 * again for every frame would cost far more than reading it back.
 *
 * Nothing here may stop the page. A graphics driver prepares a shader in one go, and everything on the page
 * waits for it, so `GROUND` is written to be small: every kind of noise goes through one loop and every crater
 * through another. With a call for each, the same surface froze the first visit for almost two seconds.
 */
const VERTEX = /* glsl */ `
void main() { gl_Position = vec4(position.xy, 0.0, 1.0); }
`;

const COMMON = /* glsl */ `
precision highp float;
precision highp int;
uniform vec2 size;
// The same wrapping as Three.js' sphere: the top of the texture is its north pole.
vec2 around(vec2 pixel) { return vec2(pixel.x / size.x * 6.28318530718, (pixel.y / size.y - 0.5) * 3.14159265359); }
vec3 direction(vec2 a) { return vec3(-cos(a.y) * cos(a.x), sin(a.y), cos(a.y) * sin(a.x)); }
`;

const GROUND = COMMON + /* glsl */ `
precision highp sampler3D;
uniform sampler3D random;
// The counts come from outside, so that no compiler can write the loops out in full.
uniform int layerCount;
uniform vec4 layers[8]; // scale, bend, offset, octaves
uniform int bowlCount;
uniform vec3 bowls[3]; // scale, offset, density
layout(location = 1) out highp vec4 outHeight;

const int CELLS = 32;
vec4 pick(ivec3 cell) { return texelFetch(random, cell & (CELLS - 1), 0); }
float corner(ivec3 i, vec3 f, ivec3 o) { return dot(pick(i + o).xyz * 2.0 - 1.0, f - vec3(o)); }
float noise(vec3 p) {
  vec3 low = floor(p), f = p - low, u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
  ivec3 i = ivec3(low);
  return mix(
    mix(mix(corner(i, f, ivec3(0,0,0)), corner(i, f, ivec3(1,0,0)), u.x), mix(corner(i, f, ivec3(0,1,0)), corner(i, f, ivec3(1,1,0)), u.x), u.y),
    mix(mix(corner(i, f, ivec3(0,0,1)), corner(i, f, ivec3(1,0,1)), u.x), mix(corner(i, f, ivec3(0,1,1)), corner(i, f, ivec3(1,1,1)), u.x), u.y), u.z);
}
// Each layer is turned as well as shrunk, so the grid behind the noise never shows.
const mat3 TURN = mat3(0.00, 1.60, 1.20, -1.60, 0.72, -0.96, -1.20, -0.96, 1.28);
void main() {
  vec3 d = direction(around(gl_FragCoord.xy)), bend = vec3(0.0);
  float land = 0.0, peaks = 0.0, rough = 0.0, tone = 0.0, grain = 0.0;
  for (int l = 0; l < layerCount; l++) {
    vec4 layer = layers[l];
    vec3 p = d * layer.x + bend * layer.y + layer.z;
    bool ridges = l == 4;
    float sum = 0.0, size = l < 3 ? 1.0 : 0.5, keep = 1.0;
    for (int i = 0; i < int(layer.w); i++) {
      float n = noise(p);
      if (ridges) {
        float r = 1.0 - min(abs(n) * 2.4, 1.0);
        r *= r; n = r * keep; keep = r;
      }
      sum += size * n; p = TURN * p + (ridges ? 3.7 : 7.1); size *= ridges ? 0.52 : 0.5;
    }
    if (l < 3) bend += sum * vec3(l == 0, l == 1, l == 2);
    else if (l == 3) land = sum;
    else if (l == 4) peaks = sum;
    else if (l == 5) rough = sum;
    else if (l == 6) tone = sum;
    else grain = sum;
  }
  // Craters, large, middling and small: bowls with raised rims, at most one to a cell; many cells stay empty.
  vec3 depth = vec3(0.0), fresh = vec3(0.0);
  for (int i = 0; i < bowlCount * 8; i++) {
    int kind = i >> 3;
    vec3 bowl = bowls[kind], p = d * bowl.x + bowl.y, own = vec3(kind == 0, kind == 1, kind == 2);
    ivec3 cell = ivec3(floor(p - 0.5)) + ivec3(i & 1, (i >> 1) & 1, (i >> 2) & 1);
    vec4 r = pick(cell + 11);
    float radius = mix(0.13, 0.44, r.x * r.x * r.x), away = length(p - vec3(cell) - 0.25 - 0.5 * pick(cell + 5).xyz) / radius;
    if (r.w > bowl.z || away > 1.8) continue;
    float inside = away < 1.0 ? away * away - 1.0 : 0.0, rim = exp(-pow((away - 1.0) * 4.5, 2.0)) * 0.6;
    depth += own * (inside + rim) * radius;
    if (r.w < bowl.z * 0.25) fresh += own * exp(-away * 1.6);
  }
  float high = smoothstep(-0.03, 0.16, land);
  float h = land * 0.9 + peaks * mix(0.03, 0.42, high) + rough * 0.1 + dot(depth, vec3(0.36, 0.13, 0.05));

  // Dark plains, brown uplands, pale heights and rust where the second noise is high. Design choices, not data.
  float level = land * 1.1 + peaks * 0.55 * high + rough * 0.28;
  vec3 c = mix(vec3(0.020, 0.027, 0.040), vec3(0.072, 0.066, 0.068), smoothstep(-0.22, 0.02, level));
  c = mix(c, vec3(0.175, 0.128, 0.098), smoothstep(0.0, 0.13, level));
  c = mix(c, vec3(0.250, 0.112, 0.056), smoothstep(0.02, 0.2, tone) * smoothstep(-0.12, 0.12, level) * 0.75);
  c = mix(c, vec3(0.460, 0.395, 0.330), smoothstep(0.2, 0.46, level - tone * 0.35));
  c *= 1.0 + grain * 1.3 + rough * 0.7;
  c = mix(c, vec3(0.42, 0.38, 0.34), clamp(dot(fresh, vec3(0.35, 0.5, 0.5)), 0.0, 0.6) * 0.55);
  // Square roots keep the dark tones' steps apart in 8 bits; the planet's shader squares them again.
  gl_FragColor = vec4(sqrt(clamp(c, 0.0, 1.0)), 1.0);
  // 24 bits across three channels: not every phone can draw into a floating-point texture.
  float packed = clamp(h * 0.25 + 0.5, 0.0, 0.999999);
  vec3 parts = fract(packed * vec3(1.0, 255.0, 65025.0));
  outHeight = vec4(parts - vec3(parts.yz, 0.0) / 255.0, 1.0);
}
`;

// Three layers that bend the rest, then land, peaks, roughness, tone and grain.
const LAYERS = [
  [1.6, 0, 3.1, 1], [1.6, 0, 11.7, 1], [1.6, 0, 23.9, 1],
  [1.5, 0.9, 5, 7], [3.4, 0.8, 0, 8], [15, 0, 0, 5], [2.2, 1, 13, 6], [60, 0, 0, 3],
];
const BOWLS = [[3.1, 2, 0.34], [8, 40, 0.36], [21, 0, 0.4]];

const NORMAL = COMMON + /* glsl */ `
uniform sampler2D heights;
float height(ivec2 at) {
  ivec2 last = ivec2(size) - 1;
  vec3 parts = texelFetch(heights, ivec2((at.x + last.x + 1) % (last.x + 1), clamp(at.y, 0, last.y)), 0).rgb;
  return (dot(parts, vec3(1.0, 1.0 / 255.0, 1.0 / 65025.0)) - 0.5) * 4.0;
}
void main() {
  ivec2 at = ivec2(gl_FragCoord.xy);
  vec2 a = around(gl_FragCoord.xy);
  vec3 d = direction(a), east = vec3(sin(a.x), 0.0, cos(a.x)), north = cross(d, east);
  float step = 3.14159265359 / size.y;
  // Near the poles neighbouring columns meet, so reach across more of them to compare equal distances.
  int reach = int(clamp(1.0 / max(cos(a.y), 0.02), 1.0, 48.0));
  float across = float(2 * reach) * step * max(cos(a.y), 0.02);
  float slopeEast = (height(at + ivec2(reach, 0)) - height(at - ivec2(reach, 0))) / across;
  float slopeNorth = (height(at + ivec2(0, 1)) - height(at - ivec2(0, 1))) / (2.0 * step);
  gl_FragColor = vec4(normalize(d - (east * slopeEast + north * slopeNorth) * 0.105) * 0.5 + 0.5, 1.0);
}
`;

/** Random numbers for the noise, the same on every visit and every GPU. */
function randomCells() {
  const data = new Uint8Array(32 ** 3 * 4);
  let seed = 0x9e3779b9;
  for (let i = 0; i < data.length; i++) {
    seed ^= seed << 13; seed ^= seed >>> 17; seed ^= seed << 5; // xorshift32
    data[i] = seed >>> 24;
  }
  const texture = new Data3DTexture(data, 32, 32, 32);
  texture.format = RGBAFormat;
  texture.unpackAlignment = 1;
  texture.needsUpdate = true;
  return texture;
}

export interface Surface {
  colour: Texture;
  normal: Texture;
  dispose: () => void;
}

/**
 * How finely to draw the surface: by the canvas's width in device pixels, and coarsely where there is no GPU.
 * Software rendering takes 6.8 s at 4096 and 0.7 s at 1024 (measured on 22 December 2026).
 */
export function surfaceWidth(context: Pick<WebGL2RenderingContext, "getExtension" | "getParameter">, canvasPixels: number) {
  const names = context.getExtension("WEBGL_debug_renderer_info");
  const renderer = String(names ? context.getParameter(names.UNMASKED_RENDERER_WEBGL) : "");
  if (/swiftshader|llvmpipe|softpipe|basic render/i.test(renderer)) return 1024;
  return canvasPixels >= 1200 ? 4096 : 2048;
}

/** How much is drawn in one frame, in pixels: the noise is dear, reading it back is cheap. */
const GROUND_STRIP = 2 ** 18, NORMAL_STRIP = 2 ** 21;
const nextFrame = () => new Promise(resolve => requestAnimationFrame(resolve));

/**
 * Draws the surface, `width` by half that, on the renderer the scene already uses. The browser prepares the
 * shaders beside the page where it can (KHR_parallel_shader_compile), and the drawing is spread over frames, so
 * the page goes on answering. Resolves to null if `signal` ends it first; nothing is then left on the GPU.
 */
export async function drawSurface(renderer: WebGLRenderer, width: number, signal: AbortSignal): Promise<Surface | null> {
  const height = width / 2;
  const smooth = {
    depthBuffer: false, minFilter: LinearMipmapLinearFilter, magFilter: LinearFilter,
    wrapS: RepeatWrapping, anisotropy: Math.min(8, renderer.capabilities.getMaxAnisotropy()),
  } as const;
  const ground = new WebGLRenderTarget(width, height, { ...smooth, count: 2 });
  const normal = new WebGLRenderTarget(width, height, smooth);
  const [colour, heights] = ground.textures as [Texture, Texture];
  heights.minFilter = heights.magFilter = NearestFilter;
  const random = randomCells(), size = { value: { x: width, y: height } };

  const camera = new OrthographicCamera(), plane = new PlaneGeometry(2, 2);
  const step = (target: WebGLRenderTarget, strip: number, fragmentShader: string, uniforms: Record<string, IUniform>) => {
    const material = new ShaderMaterial({ vertexShader: VERTEX, fragmentShader, uniforms, depthTest: false, depthWrite: false, toneMapped: false });
    const quad = new Mesh(plane, material);
    quad.frustumCulled = false;
    return { target, material, rows: Math.min(strip / width, height), scene: new Scene().add(quad) };
  };
  const steps = [
    step(ground, GROUND_STRIP, GROUND, {
      size, random: { value: random }, layerCount: { value: LAYERS.length }, layers: { value: LAYERS.flat() },
      bowlCount: { value: BOWLS.length }, bowls: { value: BOWLS.flat() },
    }),
    step(normal, NORMAL_STRIP, NORMAL, { size, heights: { value: heights } }),
  ];
  // The scene draws its own frames in between, so the target is only ever changed for one call.
  const into = <Result,>(target: WebGLRenderTarget, act: () => Result) => {
    const previous = renderer.getRenderTarget();
    renderer.setRenderTarget(target);
    try { return act(); } finally { renderer.setRenderTarget(previous); }
  };
  let surface: Surface | null = null;
  try {
    for (const { target, rows, scene } of steps) {
      await into(target, () => renderer.compileAsync(scene, camera));
      target.scissorTest = true;
      for (let y = 0; y < height; y += rows) {
        if (signal.aborted) return null;
        target.scissor.set(0, y, width, rows);
        target.texture.generateMipmaps = y + rows >= height; // once, from the whole picture
        into(target, () => renderer.render(scene, camera));
        await nextFrame();
      }
    }
    if (signal.aborted) return null;
    surface = { colour, normal: normal.texture, dispose: () => { ground.dispose(); normal.dispose(); } };
    return surface;
  } finally {
    steps.forEach(({ material }) => material.dispose());
    plane.dispose();
    random.dispose();
    if (!surface) steps.forEach(({ target }) => target.dispose());
  }
}

/** Stands in until the surface is drawn. */
export const BLANK = new DataTexture(new Uint8Array([0, 0, 0, 255]), 1, 1);
