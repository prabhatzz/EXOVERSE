const DEG = Math.PI / 180;

/**
 * Vertex positions for a latitude/longitude grid on a sphere, as pairs of points for THREE.LineSegments:
 * parallels every `stepDegrees` between the poles (the poles themselves are points, so they are skipped)
 * and meridians every `stepDegrees` around. It is a coordinate grid only; it depicts no surface feature.
 */
export function graticulePositions(radius: number, stepDegrees = 15, segmentsPerCircle = 96): Float32Array {
  const points: number[] = [];
  const point = (latitude: number, longitude: number) => points.push(
    radius * Math.cos(latitude) * Math.sin(longitude),
    radius * Math.sin(latitude),
    radius * Math.cos(latitude) * Math.cos(longitude),
  );
  const segment = (from: [number, number], to: [number, number]) => {
    point(...from);
    point(...to);
  };
  const step = (2 * Math.PI) / segmentsPerCircle;

  for (let latitude = -90 + stepDegrees; latitude < 90; latitude += stepDegrees) {
    for (let i = 0; i < segmentsPerCircle; i++) {
      segment([latitude * DEG, i * step], [latitude * DEG, (i + 1) * step]);
    }
  }
  // Each meridian runs pole to pole: half a circle.
  for (let longitude = 0; longitude < 360; longitude += stepDegrees) {
    for (let i = 0; i < segmentsPerCircle / 2; i++) {
      segment([-Math.PI / 2 + i * step, longitude * DEG], [-Math.PI / 2 + (i + 1) * step, longitude * DEG]);
    }
  }
  return new Float32Array(points);
}
