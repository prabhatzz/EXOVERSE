import { expect, it } from "vitest";
import { graticulePositions } from "./graticule";

it("puts every grid point on the sphere, as line-segment pairs: 11 parallels and 24 meridians at 15°", () => {
  const positions = graticulePositions(2, 15, 96);
  const points = positions.length / 3;

  expect(points).toBe((11 * 96 + 24 * 48) * 2); // parallels are full circles, meridians run pole to pole
  for (let i = 0; i < positions.length; i += 3) {
    expect(Math.hypot(positions[i]!, positions[i + 1]!, positions[i + 2]!)).toBeCloseTo(2, 5);
  }
});
