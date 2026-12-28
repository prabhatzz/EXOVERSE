import { useThree } from "@react-three/fiber";
import { useMemo, useState } from "react";
import { AdditiveBlending, BufferAttribute, BufferGeometry, Vector3, type ShaderMaterialParameters } from "three";
import { LIGHT } from "./light";

const STARS = 16000;
const FAR = 40;

/** The same scatter on every visit: decoration, not a star chart. */
function scatterStars() {
  let seed = 20261222;
  const random = () => {
    seed = (Math.imul(seed ^ (seed >>> 15), 0x2c1b3c6d) + 0x6d2b79f5) | 0;
    return ((seed ^ (seed >>> 13)) >>> 0) / 2 ** 32;
  };
  const position = new Float32Array(STARS * 3), brightness = new Float32Array(STARS);
  const star = new Vector3();
  for (let i = 0; i < STARS; i++) {
    const y = random() * 2 - 1, around = random() * Math.PI * 2, ring = Math.sqrt(1 - y * y);
    star.set(ring * Math.cos(around), y, ring * Math.sin(around)).multiplyScalar(FAR).toArray(position, i * 3);
    brightness[i] = 0.28 + 0.72 * random() ** 6; // most are faint, a few are bright
  }
  return new BufferGeometry()
    .setAttribute("position", new BufferAttribute(position, 3))
    .setAttribute("brightness", new BufferAttribute(brightness, 1));
}

const STAR_VERTEX = /* glsl */ `
attribute float brightness;
varying float vBrightness;
uniform float pixels;
void main() {
  vBrightness = brightness;
  gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.0);
  gl_PointSize = (1.3 + 1.9 * brightness) * pixels;
}
`;
const STAR_FRAGMENT = /* glsl */ `
varying float vBrightness;
void main() {
  float light = smoothstep(0.5, 0.1, length(gl_PointCoord - 0.5)) * vBrightness;
  gl_FragColor = vec4(vec3(0.86, 0.92, 1.0) * light, light);
}
`;

const SUN_VERTEX = /* glsl */ `
varying vec2 vUv;
void main() { vUv = uv; vec4 centre = modelViewMatrix * vec4(0.0, 0.0, 0.0, 1.0); centre.xy += position.xy; gl_Position = projectionMatrix * centre; }
`;
const SUN_FRAGMENT = /* glsl */ `
varying vec2 vUv;
void main() {
  float d = length(vUv - 0.5) * 2.0;
  float light = exp(-d * d * 420.0) * 1.6 + 0.10 * exp(-d * 7.0) * smoothstep(1.0, 0.4, d);
  gl_FragColor = vec4(vec3(1.0, 0.95, 0.88) * light, min(light, 1.0));
}
`;

const SUN: [ShaderMaterialParameters] = [{ vertexShader: SUN_VERTEX, fragmentShader: SUN_FRAGMENT }];

/** Stars behind the planet, and the star that lights it, which comes into view from the night side. */
export function Backdrop() {
  const pixelRatio = useThree(state => state.viewport.dpr);
  const [stars] = useState(scatterStars);
  // Kept between renders: R3F builds a material again whenever `args` holds a new object.
  const starArgs = useMemo<[ShaderMaterialParameters]>(() =>
    [{ uniforms: { pixels: { value: pixelRatio } }, vertexShader: STAR_VERTEX, fragmentShader: STAR_FRAGMENT }], [pixelRatio]);
  return <>
    <points geometry={stars} renderOrder={-2}>
      <shaderMaterial args={starArgs}
        blending={AdditiveBlending} transparent depthWrite={false} />
    </points>
    <mesh position={LIGHT.clone().multiplyScalar(FAR - 2)} renderOrder={-1}>
      <planeGeometry args={[30, 30]} />
      <shaderMaterial args={SUN}
        blending={AdditiveBlending} transparent depthWrite={false} />
    </mesh>
  </>;
}
