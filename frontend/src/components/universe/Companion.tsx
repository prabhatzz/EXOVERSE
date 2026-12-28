import { Astronaut, type Pose } from "../art/Astronaut";

/**
 * The companion in a place of its own. Three things are kept apart, so that each can change without the others:
 *
 * - `place`: where it stands. A place is a set of marks in universe.css (a position and a size for each state of
 *   the scene). It travels between marks along a curve, because the two directions are eased differently.
 * - depth: it moves with the near stars, so it never adds a third moving layer.
 * - `pose` and the figure itself: `Astronaut` today, the final artwork later (COMPANION.md).
 */
export function Companion({ place, pose, mirrored }: { place: "world" | "onward"; pose: Pose; mirrored?: boolean }) {
  return <div aria-hidden="true" data-place={place} className="companion">
    <div className="companion-rise">
      <div data-depth="near" className="companion-depth"><Astronaut pose={pose} mirrored={mirrored} className="block w-full" /></div>
    </div>
  </div>;
}
