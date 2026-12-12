import type { ExperienceDetail } from "../types";

/**
 * The lazily loaded scene chunk. For now it is a lightweight placeholder with no Three.js or
 * React Three Fiber code: the sphere, OrbitControls, keyboard controls and context-loss handling
 * arrive in F3.6 Slice 5, which replaces this body and keeps the default export and props.
 */
export default function PlanetViewerScene({ experience }: { experience: ExperienceDetail }) {
  return <div className="flex h-full flex-col items-center justify-center gap-2 p-6 text-center">
    <p className="font-mono text-sm text-mist">Interactive scene placeholder</p>
    {experience.description && <p className="max-w-prose">{experience.description}</p>}
  </div>;
}
