# Experience feature

A topic whose experience is marked synthetic opens on its planet. The planet is the page's own opening, with the
topic's title, labels and first values around it. **Enter observatory** brings that same planet to life where it already is:
there is no viewer, frame or toolbar.

F3.6 built the first version, a sphere in a 16:9 frame with seven buttons. The owner rejected that presentation
on 22 December 2026 and asked for the planet and the interface to be one composition, with no visible buttons for
turning or zooming. This document describes the version that replaced it.

## Architecture

| File | Role | Bundle |
|---|---|---|
| `components/ExperienceLauncher.tsx` | The stage: poster, title and values around it, entering and leaving, every message | main |
| `synthetic.ts` | Which experiences may have the invented planet | main |
| `api.ts`, `hooks.ts`, `types.ts` | `GET /api/v1/experiences/{slug}` through TanStack Query, enabled only once entered | main |
| `webgl.ts`, `lib/reducedMotion.ts` | The WebGL 2 probe (run on entering) and `prefers-reduced-motion` | main |
| `scene/PlanetViewerScene.tsx` | The lazily imported scene: canvas, off-screen pause, Reset view and Pause motion | scene chunk |
| `scene/viewControls.ts` | The visitor's hand on the planet: drag, wheel, pinch, tap, keys, drift, slow turn (Three.js only, no React) | scene chunk |
| `scene/surface.ts` | Draws the invented surface on the GPU, once for each size it is needed in | scene chunk |
| `scene/PlanetModel.tsx`, `scene/light.ts`, `scene/Backdrop.tsx` | The planet, its light, and the stars behind it | scene chunk |
| `assets/imagined-world-{900,1600}.webp` | The poster: 39 and 86 kB | own files |
| `styles/index.css`, "the world stage" | The layout | CSS |
| `components/universe/` | The sky, glass, leaning words, companion and sound, shared with every page (see its README) | main |

`features/topic/components/TopicHero.tsx` puts the topic's title, hook and first three values on the stage.

### One planet, two pictures

The poster was taken from the scene, and the scene stands its planet where the poster is: `placePlanet` measures
the poster's box and shifts the camera's lens to match. CSS alone therefore decides where the planet stands, at
every width. The poster stays until the scene has drawn the same view, then fades. When text arrives and moves the
planet's place before that, the poster glides there (`useGlidingPoster`), and never jumps.

The stage starts at the top of the window, behind the see-through site header (`--spacing-header`), so that the
scene has no edge below it. Its words begin under the header.

After changing the surface, the light or the opening view, take the poster again:
`node scripts/capture-planet-poster.mjs` (with `npm run dev` running).

### Entering

The address holds the state: `?view=observatory`. Refresh keeps it, Back leaves it, and it can be shared. On
entering, in this order:

1. Reduced motion preferred, read at that moment: the poster stays, with a message. Nothing is probed or loaded.
2. No WebGL 2: the same, with its own message.
3. Otherwise the scene chunk and the API request start together.

Focus moves to the planet, or to Close when there is no live planet. Close, Escape and Back return it to Enter
observatory. The Escape listener is the only one outside the stage; it ignores the site's search above the page.

One press is one step. Enter observatory and Close stand in for each other, so a held key, or the second half of a
double click, would press the one that has just appeared. The stage ignores a key that repeats and a press within
400 ms of the last step.

## What the planet is, and is not

It is an **artist's impression** (○, Visual Guide §14.3), and the caption says so before and after entering: the
surface, the light and the slow turn are invented, and none of it is an observation of the topic. The owner allows this
for the synthetic mockup planet only (28 December 2026, VIS-C12): a real object shows sourced properties.

`synthetic.ts` enforces that. The API's `experienceType` must be exactly `SYNTHETIC_PLANET_VIEWER`; the launcher's own
type accepts nothing else, so code that skips the check does not compile. Any other type, `PLANET_VIEWER` or one this
version does not know, keeps the topic's still collection drawing, even at `?view=observatory`, and neither the poster,
the scene nor the experience is requested. The mark is for fixtures and the local demo: the seed loader refuses it.

- **Nothing in it comes from data.** `surface.ts` works the ground out from fixed random numbers. There are no
  oceans, clouds, ice, vegetation or city lights, which would suggest something about the world.
- The thin glow on the limb is a drawing of light, not a claim that there is an atmosphere.
- The slow turn is not a measured rotation, and the stars are not a star chart.
- The ticks beside the values lead to an arc around the planet and stop there. A line to a place on the ground
  would claim a position nobody measured.

The class is still a constant in the frontend. The backend's `scene_class` and poster media arrive with the M6
migration and must replace it (`docs/EXOVERSE_STATUS_AND_DECISIONS.md`, section 6).

## Moving the planet

| | Turn | Zoom | Bring a place to the front | Reset |
|---|---|---|---|---|
| Mouse | Drag | Wheel | Click (a small ring marks the place) | Reset view |
| Touch | Drag | Pinch | Tap | Reset view |
| One finger, no dragging | Tap | Double tap, and again to come back | Tap | Reset view |
| Keyboard, on the planet | Arrow keys (15°) | + and − | | R |

- **No button turns or zooms the planet.** The two actions in the corner are Pause motion, which WCAG 2.2.2 requires for
  motion that lasts, and Reset view, which appears only after the planet has been moved.
- OrbitControls moves an unseen camera at once and the real one glides after it. That one rule smooths every kind
  of input. Limits: distance 1.9 to 7, and 10° to 170° from the north pole.
- With a mouse the view drifts by up to 3° across and 2° up or down (specification K3), never while dragging.
- After four seconds at rest the planet turns by 1.4° a second.
- **The page keeps its own scrolling.** Input is taken only around the planet; on phones, only on its disc. At a zoom
  limit the wheel goes back to the page.
- The planet has `role="application"`, so that screen readers pass the arrow keys on. Its name, the experience's
  description and the legend describe it. Its focus ring is a circle around the planet.
- Close to the ground, the breadcrumb, hook and values step back and cannot take the focus. On a wide screen the rest
  of the words, and the site header, stand on shade.

## Rendering

- `frameloop="demand"`: each frame asks for the next only while something moves. Paused and at rest, or off the
  screen, nothing is drawn. The browser stops frames in a hidden tab.
- The surface is drawn into 4096 × 2048 textures; 2048 × 1024 when the canvas is under 1200 device pixels wide, and
  1024 × 512 without a GPU, where the full size froze the page for 6.8 s. First colour, then height, then the slopes worked out from the height. The noise reads its random numbers from a
  small texture; hashing them in the shader took over ten seconds to compile on Direct3D.
- **Entering must not stop the page.** Three things together keep it going, and one alone does not:
  - the browser prepares every shader beside the page (`compileAsync`), and nothing is drawn before all are ready;
  - the ground's shader is small, one loop for all noise and one for all craters, because Direct3D prepares a shader
    in full at its first use and everything waits for that;
  - the surface is drawn in strips, one a frame, while the poster stands in for it.

  On an Intel Iris Xe the longest pause of a first visit fell from between 0.8 and 1.8 s, depending on how busy the
  machine was, to between 0.1 and 0.4 s. After changing a shader, a material or Three.js, measure it:
  `node scripts/measure-entry.mjs` (with `npm run dev` running).
- Keep `args` in the scene's JSX constant. A new object there makes a new material, whose shader is prepared again.
- Pixel ratio 1 to 2, GPU preference `"default"`.
- When the canvas passes 1200 device pixels, either way, the surface is drawn again at the other size. The planet keeps
  the one it has until then, so it never goes dark; a change that is overtaken by another is ended and freed.
- R3F disposes of what is declared in JSX. The drawn textures are freed by `PlanetModel`: when the next ones have taken
  their place, or when the scene closes.

## When something fails

| Situation | Message | Try again |
|---|---|---|
| API 404 | No longer available | No |
| API 5xx or network failure, after the shared retries | Couldn't be loaded | Refetches |
| The scene chunk fails to load, or the scene throws | The interactive view couldn't be loaded | Imports it again |
| WebGL context lost | The interactive view stopped working | Builds a new scene |

The poster, the title and the values stay in all of them.

## Local demo (development only)

`npm run dev` serves the same stage with clearly synthetic details at `/dev/planet-viewer-demo` (`src/dev/`). It
makes no API request and shows no evidence label. A production build contains neither the route nor the page.

## Tests

- `scene/surface.test.ts`: the surface waits for its shaders, is drawn in strips, and leaves nothing behind when it is
  ended early.
- `scene/PlanetModel.test.tsx`: the planet keeps its surface until the next one is ready, through quick changes, failures
  and closing.
- `scene/viewControls.test.ts`: real OrbitControls and a real camera. Placement, every input, limits, disposal.
- `scene/PlanetViewerScene.test.tsx`: the scene with a stand-in canvas. The only buttons, pause, off-screen, clean-up.
- `components/ExperienceLauncher.test.tsx`: nothing before entering, focus, Escape, held keys, address, every failure.
- `pages/TopicPage.test.tsx` and `e2e/experience.spec.ts`: TRAPPIST-1e never gets the invented planet.
- `e2e/experience.spec.ts`: a real browser, a real WebGL 2 context (software) and the real backend.

## Known limitations

- A real world has no interactive view yet: how to show one is an open owner decision.
- Every synthetic experience shows the same imagined world: the API carries no scene settings until M6.
- Not yet tried on real phones, in Safari or Firefox, or with a screen reader.
- R3F 9.8.2 logs "THREE.Clock: This module has been deprecated" when the scene opens. It is harmless.
- `scene/graticule.ts` and `assets/planet-viewer-fallback.svg` belong to the first version and are no longer used.
