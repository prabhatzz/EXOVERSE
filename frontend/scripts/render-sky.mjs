// Renders the sky that lies behind every page: one still picture (gas, dust, faint stars, a few far galaxies),
// so that no page needs WebGL for its background. Everything in it is invented; it is not a map of any real sky.
//
//   node scripts/render-sky.mjs
//
// It writes src/components/universe/assets/sky-{2560,1280}.webp and prints their size and how bright the gas is:
// text stands directly on it, so the shader keeps the gas dark enough for the site's grey text (4.5:1).
import { writeFile } from "node:fs/promises";
import { chromium } from "@playwright/test";

const assets = new URL("../src/components/universe/assets/", import.meta.url);
const WIDTH = 2560, HEIGHT = 1600;

const FRAGMENT = /* glsl */ `#version 300 es
precision highp float;
precision highp int;
out vec4 colour;

uint mixBits(uvec3 v) {
  v = v * 1664525u + 1013904223u;
  v.x += v.y * v.z; v.y += v.z * v.x; v.z += v.x * v.y;
  v ^= v >> 16u;
  v.x += v.y * v.z; v.y += v.z * v.x; v.z += v.x * v.y;
  return v.x ^ v.z;
}
float random(ivec2 cell, int salt) { return float(mixBits(uvec3(ivec3(cell, salt) + 100000)) >> 8u) / 16777216.0; }
float noise(vec2 p, int salt) {
  ivec2 i = ivec2(floor(p)); vec2 f = fract(p); f = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
  return mix(mix(random(i, salt), random(i + ivec2(1, 0), salt), f.x),
             mix(random(i + ivec2(0, 1), salt), random(i + ivec2(1, 1), salt), f.x), f.y);
}
float clouds(vec2 p, int salt) {
  float sum = 0.0, size = 0.5;
  for (int i = 0; i < 8; i++) { sum += size * noise(p, salt + i); p = mat2(1.62, 1.18, -1.18, 1.62) * p; size *= 0.5; }
  return sum;
}
/** Thin bright sheets, as where two clouds of gas meet. */
float ridges(vec2 p, int salt) {
  float sum = 0.0, size = 0.5, last = 1.0;
  for (int i = 0; i < 7; i++) {
    float r = 1.0 - abs(noise(p, salt + i) * 2.0 - 1.0); r *= r;
    sum += r * size * last; last = r; size *= 0.55; p = mat2(1.7, 1.1, -1.1, 1.7) * p;
  }
  return sum;
}
/** One layer of round stars on a grid of cells; few are bright. */
vec3 stars(vec2 pixel, float cell, float amount, float radius, int salt) {
  vec3 light = vec3(0.0);
  ivec2 home = ivec2(floor(pixel / cell));
  for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) {
    ivec2 c = home + ivec2(x, y);
    if (random(c, salt) > amount) continue;
    vec2 at = (vec2(c) + vec2(random(c, salt + 1), random(c, salt + 2))) * cell;
    float power = pow(random(c, salt + 3), 7.0), warm = random(c, salt + 4);
    float d = length(pixel - at) / (radius * (0.75 + 0.9 * power));
    vec3 tint = mix(vec3(0.72, 0.84, 1.0), vec3(1.0, 0.86, 0.70), smoothstep(0.55, 1.0, warm));
    light += tint * exp(-d * d * 1.6) * (0.16 + 0.84 * power);
  }
  return light;
}
/** A far galaxy: a bright core, a disc seen at an angle and, for some, two winding arms. */
vec3 galaxy(vec2 pixel, vec2 at, float size, float angle, float tilt, float arms, vec3 core, vec3 disc) {
  vec2 d = pixel - at * vec2(${WIDTH}.0, ${HEIGHT}.0);
  d = mat2(cos(angle), -sin(angle), sin(angle), cos(angle)) * d; d.y /= tilt;
  float r = length(d) / size;
  if (r > 5.0) return vec3(0.0);
  float wind = 0.5 + 0.5 * cos(2.0 * atan(d.y, d.x) - 5.2 * log(r + 0.08));
  float grain = 0.75 + 0.5 * noise(d * 0.35, 900);
  return core * exp(-r * 5.0) * 0.9 + disc * exp(-r * 1.55) * mix(1.0, wind * wind * 1.7, arms * smoothstep(0.15, 0.6, r)) * grain * 0.34;
}

void main() {
  vec2 pixel = vec2(gl_FragCoord.x, ${HEIGHT}.0 - gl_FragCoord.y);
  vec2 p = pixel / ${HEIGHT}.0;                       // 0..1.6 across, 0..1 down
  vec2 bend = vec2(clouds(p * 2.1, 10), clouds(p * 2.1 + 7.3, 30)) - 0.5;
  vec2 q = p + bend * 0.55;

  // A river of gas from the lower left to the upper right, torn open along its middle by dust.
  float across = dot(q - vec2(0.8, 0.5), normalize(vec2(0.52, 1.0)));
  float river = exp(-across * across * 9.0);
  float gas = clouds(q * 3.1 + bend * 1.4, 50), sheets = ridges(q * 2.3 + bend * 1.8, 70);
  float dust = smoothstep(0.40, 0.66, clouds(q * 4.3 + bend * 2.2 + 3.7, 90)) * exp(-pow(across + 0.03, 2.0) * 22.0);

  float right = smoothstep(0.55, 1.5, p.x - 0.35 * p.y), low = smoothstep(0.35, 1.0, p.y) * smoothstep(1.1, 0.2, p.x);
  float fine = clouds(q * 11.0 + bend * 3.0, 150), threads = ridges(q * 6.5 + bend * 3.2, 170);
  float body = smoothstep(0.33, 0.72, gas * 0.70 + fine * 0.30), veil = smoothstep(0.30, 0.95, sheets * 0.75 + threads * 0.35);
  vec3 rust = vec3(1.0, 0.24, 0.07), steel = vec3(0.05, 0.34, 0.60), rose = vec3(0.62, 0.10, 0.30), ember = vec3(1.0, 0.56, 0.26);
  vec3 light = vec3(0.0);
  light += steel * body * body * river * mix(0.75, 1.1, right);
  light += rust * veil * body * river * right * 1.9;
  light += ember * pow(veil, 3.0) * body * river * right * 1.5;
  light += rose * veil * body * low * river * 2.0;
  light += steel * pow(veil, 2.2) * right * 0.35;
  light *= mix(1.0, 0.05, dust) * (0.65 + 0.7 * fine);
  light *= 0.135;
  light += vec3(0.0010, 0.0016, 0.0036) * (0.5 + clouds(p * 1.3, 130)); // the dark between is not quite black

  // Never brighter than grey text can stand on.
  float level = dot(light, vec3(0.2126, 0.7152, 0.0722));
  light *= 0.055 / (0.055 + level);

  float crowd = (0.25 + 0.75 * river) * mix(1.0, 0.25, dust);
  light += stars(pixel, 9.0, 0.17 * crowd, 0.85, 200) * 0.30;
  light += stars(pixel, 26.0, 0.30 * crowd + 0.05, 1.05, 300) * 0.55;
  light += stars(pixel, 120.0, 0.24, 1.5, 400) * 0.95;

  vec3 gold = vec3(1.0, 0.82, 0.60), blue = vec3(0.50, 0.68, 0.95), pale = vec3(0.86, 0.84, 0.86);
  light += galaxy(pixel, vec2(0.842, 0.205), 30.0, 0.62, 0.42, 1.0, gold, blue);
  light += galaxy(pixel, vec2(0.318, 0.742), 17.0, -0.90, 0.24, 0.3, gold, pale) * 0.9;
  light += galaxy(pixel, vec2(0.655, 0.880), 14.0, 0.20, 0.60, 1.0, gold, blue) * 0.8;
  light += galaxy(pixel, vec2(0.118, 0.300), 12.0, 1.10, 0.85, 0.0, gold, gold) * 0.6;
  light += galaxy(pixel, vec2(0.485, 0.118), 11.0, -0.35, 0.18, 0.0, pale, pale) * 0.7;
  light += galaxy(pixel, vec2(0.930, 0.660), 13.0, -1.20, 0.35, 1.0, gold, blue) * 0.7;
  for (int i = 0; i < 46; i++) {                    // the rest are smudges
    ivec2 c = ivec2(i, 77);
    light += galaxy(pixel, vec2(random(c, 1), random(c, 2)), 2.2 + 3.4 * random(c, 3), 6.3 * random(c, 4), 0.25 + 0.7 * random(c, 5), 0.0,
      mix(gold, blue, random(c, 6)), pale) * (0.25 + 0.4 * random(c, 7));
  }

  vec3 shown = pow(clamp(light, 0.0, 1.0), vec3(1.0 / 2.2));
  shown += (random(ivec2(pixel), 500) - 0.5) * 2.4 / 255.0; // hides the steps between neighbouring darks
  colour = vec4(shown, 1.0);
}`;

const browser = await chromium.launch();
try {
  const page = await browser.newPage();
  const { files, gas } = await page.evaluate(({ FRAGMENT, WIDTH, HEIGHT }) => {
    const canvas = Object.assign(document.createElement("canvas"), { width: WIDTH, height: HEIGHT });
    const gl = canvas.getContext("webgl2", { preserveDrawingBuffer: true });
    const program = gl.createProgram();
    for (const [type, source] of [[gl.VERTEX_SHADER, `#version 300 es
      void main() { gl_Position = vec4(vec2(gl_VertexID & 1, gl_VertexID >> 1) * 4.0 - 1.0, 0.0, 1.0); }`], [gl.FRAGMENT_SHADER, FRAGMENT]]) {
      const shader = gl.createShader(type);
      gl.shaderSource(shader, source); gl.compileShader(shader);
      if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) throw new Error(gl.getShaderInfoLog(shader));
      gl.attachShader(program, shader);
    }
    gl.linkProgram(program); gl.useProgram(program);
    gl.enable(gl.SCISSOR_TEST); // in strips: a software renderer gives up on one very long draw
    for (let y = 0; y < HEIGHT; y += 100) { gl.scissor(0, y, WIDTH, 100); gl.drawArrays(gl.TRIANGLES, 0, 3); gl.finish(); }

    const shrink = (width) => {
      const small = Object.assign(document.createElement("canvas"), { width, height: width * HEIGHT / WIDTH });
      const context = small.getContext("2d");
      context.imageSmoothingQuality = "high";
      context.drawImage(canvas, 0, 0, small.width, small.height);
      return { small, context };
    };
    // The gas alone: averaged over 32-pixel squares, in which a star hardly counts, without the few
    // squares a galaxy fills.
    const { small, context } = shrink(80);
    const levels = [], data = context.getImageData(0, 0, small.width, small.height).data;
    const linear = value => ((value / 255 + 0.055) / 1.055) ** 2.4;
    for (let i = 0; i < data.length; i += 4) levels.push(0.2126 * linear(data[i]) + 0.7152 * linear(data[i + 1]) + 0.0722 * linear(data[i + 2]));
    return {
      gas: levels.sort((a, b) => a - b)[Math.floor(levels.length * 0.995)],
      files: [[WIDTH, 0.91], [1280, 0.9]].map(([width, quality]) => [width, shrink(width).small.toDataURL("image/webp", quality).split(",")[1]]),
    };
  }, { FRAGMENT, WIDTH, HEIGHT });
  for (const [width, webp] of files) {
    await writeFile(new URL(`sky-${width}.webp`, assets), Buffer.from(webp, "base64"));
    console.log(`sky-${width}.webp: ${Math.round(webp.length * 0.75 / 1024)} kB`);
  }
  const mist = 0.451; // relative luminance of --color-mist
  console.log(`brightest gas ${gas.toFixed(4)}: grey text on it has a contrast of ${((mist + 0.05) / (gas + 0.05)).toFixed(1)}:1`);
} finally {
  await browser.close();
}
