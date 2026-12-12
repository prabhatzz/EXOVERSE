import { graticulePositions } from "./graticule";

// Just above the surface so the grid never flickers through the sphere (z-fighting).
const GRID = graticulePositions(1.004);

/**
 * The illustrative sphere: a matte, neutral body with a latitude/longitude grid. Its colour, finish
 * and lighting are a design choice, not a measurement; nothing here comes from data about the planet.
 *
 * Everything is declared in JSX, so React Three Fiber owns it and disposes of every geometry and
 * material when the scene unmounts. Nothing here may be disposed of by hand (that would free it twice).
 */
export function PlanetModel() {
  return <>
    {/* A neutral white key light fixed in the scene: orbiting round shows the unlit side. The faint
        ambient keeps that side readable. Neither is tinted to suggest the real star's colour. */}
    <directionalLight position={[-3, 2, 4]} intensity={2.2} />
    <ambientLight intensity={0.16} />
    <mesh>
      <sphereGeometry args={[1, 64, 32]} />
      <meshStandardMaterial color="#5d6b80" roughness={0.9} metalness={0} />
    </mesh>
    <lineSegments>
      <bufferGeometry>
        <bufferAttribute attach="attributes-position" args={[GRID, 3]} />
      </bufferGeometry>
      <lineBasicMaterial color="#70d6e8" transparent opacity={0.4} />
    </lineSegments>
  </>;
}
