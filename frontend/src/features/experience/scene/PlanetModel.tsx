import { useThree } from "@react-three/fiber";
import { useEffect, useLayoutEffect, useRef, useState } from "react";
import { AdditiveBlending, BackSide, Color, type ShaderMaterial, type ShaderMaterialParameters } from "three";
import { LIGHT } from "./light";
import { BLANK, drawSurface, surfaceWidth, type Surface } from "./surface";

const VERTEX = /* glsl */ `
varying vec2 vUv;
varying vec3 vNormalW;
varying vec3 vToCamera;
void main() {
  vUv = uv;
  vec4 world = modelMatrix * vec4(position, 1.0);
  vNormalW = mat3(modelMatrix) * normal;
  vToCamera = cameraPosition - world.xyz;
  gl_Position = projectionMatrix * viewMatrix * world;
}
`;

// Daylight with a soft edge, a dark night side, and light caught along the lit limb.
const GROUND = /* glsl */ `
uniform sampler2D colourMap;
uniform sampler2D normalMap;
uniform vec3 light;
uniform vec3 limb;
uniform mat4 modelMatrix;
varying vec2 vUv;
varying vec3 vNormalW;
varying vec3 vToCamera;
void main() {
  vec3 round = normalize(vNormalW), toCamera = normalize(vToCamera);
  vec3 rough = normalize(mat3(modelMatrix) * (texture2D(normalMap, vUv).rgb * 2.0 - 1.0));
  vec3 ground = texture2D(colourMap, vUv).rgb;
  ground *= ground;
  float sun = dot(round, light);
  float day = max(dot(rough, light), 0.0) * smoothstep(-0.06, 0.22, sun);
  float edge = 1.0 - max(dot(round, toCamera), 0.0);
  vec3 colour = ground * (day * vec3(5.6, 5.2, 4.8) + vec3(0.05, 0.075, 0.115));
  colour += limb * pow(edge, 4.0) * smoothstep(-0.2, 0.8, sun) * 0.8;
  colour += limb * pow(edge, 3.0) * 0.018;
  gl_FragColor = vec4(colour, 1.0);
  #include <tonemapping_fragment>
  #include <colorspace_fragment>
}
`;

// The same light, just outside the limb: drawn on the inside of a slightly larger sphere.
const HALO = /* glsl */ `
uniform vec3 light;
uniform vec3 limb;
varying vec3 vNormalW;
varying vec3 vToCamera;
void main() {
  vec3 round = normalize(vNormalW);
  float depth = max(-dot(round, normalize(vToCamera)), 0.0);
  float glow = pow(depth * 2.1, 3.2) * smoothstep(-0.3, 0.8, dot(round, light));
  gl_FragColor = vec4(limb * min(glow, 1.0) * 0.62, min(glow, 1.0));
  #include <tonemapping_fragment>
  #include <colorspace_fragment>
}
`;

/**
 * An imagined rocky world: an artist's impression, never a picture of the topic. Its surface, colours and
 * light are design choices, and nothing here comes from data about the planet.
 *
 * What is declared in JSX belongs to React Three Fiber, which disposes of it when the scene unmounts. The drawn
 * surface does not, so it is freed here: when the next one has taken its place, or when the scene closes.
 */
export function PlanetModel({ onPrepared }: { onPrepared: () => void }) {
  const gl = useThree(state => state.gl);
  const scene = useThree(state => state.scene), camera = useThree(state => state.camera);
  const width = useThree(state => surfaceWidth(state.gl.getContext() as WebGL2RenderingContext, state.size.width * state.viewport.dpr));
  const canvasSize = useThree(state => `${state.size.width} ${state.size.height} ${state.viewport.dpr}`);
  const invalidate = useThree(state => state.invalidate);
  const ground = useRef<ShaderMaterial>(null);
  const worn = useRef<{ surface: Surface; width: number }>(null);
  // Made once: R3F builds a material again, and its shader with it, whenever `args` holds a new object.
  const [materials] = useState(() => {
    const colours = { light: { value: LIGHT }, limb: { value: new Color("#70d6e8") } };
    return {
      ground: [{ uniforms: { ...colours, colourMap: { value: BLANK }, normalMap: { value: BLANK } }, vertexShader: VERTEX, fragmentShader: GROUND }],
      halo: [{ uniforms: colours, vertexShader: VERTEX, fragmentShader: HALO }],
    } satisfies Record<string, [ShaderMaterialParameters]>;
  });

  const [failure, setFailure] = useState<Error | null>(null);
  if (failure) throw failure; // to the launcher, which says so and offers to try again

  useEffect(() => {
    if (worn.current?.width === width) return; // back to the size it was made for, before another was ready
    const leaving = new AbortController();
    // The scene's own shaders are prepared beside the page as well, before anything is drawn with them.
    Promise.all([drawSurface(gl, width, leaving.signal), gl.compileAsync(scene, camera)]).then(([drawn]) => {
      if (leaving.signal.aborted) return drawn?.dispose();
      const before = worn.current, surface = drawn!;
      const { colourMap, normalMap } = ground.current!.uniforms;
      colourMap!.value = surface.colour;
      normalMap!.value = surface.normal;
      worn.current = { surface, width };
      before?.surface.dispose(); // never sooner: a surface that has been freed is drawn black
      onPrepared();
      invalidate(); // with the motion paused, nothing else would ask for a frame
    }).catch((error: Error) => { if (!leaving.signal.aborted && !worn.current) setFailure(error); });
    return () => leaving.abort();
  }, [gl, scene, camera, width, onPrepared, invalidate]);
  useEffect(() => () => {
    worn.current?.surface.dispose();
    worn.current = null;
  }, []);

  // A canvas that changes size is cleared. Waiting for the next frame would show it empty for one, so the planet is
  // drawn back at once: in a microtask, when the camera has been moved for the new size as well.
  useLayoutEffect(() => queueMicrotask(() => { if (worn.current) gl.render(scene, camera); }), [gl, scene, camera, canvasSize]);

  return <>
    <mesh>
      <sphereGeometry args={[1, 128, 64]} />
      <shaderMaterial ref={ground} args={materials.ground} />
    </mesh>
    <mesh scale={1.09}>
      <sphereGeometry args={[1, 96, 48]} />
      <shaderMaterial args={materials.halo}
        side={BackSide} blending={AdditiveBlending} transparent depthWrite={false} />
    </mesh>
  </>;
}
