# Experience feature (F3.6)

The topic page's interactive visualization: a **Launch experience** button that, on request, loads an
illustrative 3D planet viewer. Slice 4 built the launcher; Slice 5 added the viewer.

## Architecture

| File | Role | Bundle |
|---|---|---|
| `components/ExperienceLauncher.tsx` | Launch button and every state: loading, errors, fallbacks, retry, close, focus, the reserved control row | main |
| `api.ts`, `hooks.ts`, `types.ts` | `GET /api/v1/experiences/{slug}` through TanStack Query, enabled only after Launch | main |
| `webgl.ts` | WebGL 2 probe, run only on Launch | main |
| `reducedMotion.ts` | `prefers-reduced-motion`: a live hook, plus a read-now function for event handlers | main |
| `scene/PlanetViewerScene.tsx` | The lazily imported scene: R3F `<Canvas>`, OrbitControls wiring, context-loss listener, the seven buttons | scene chunk |
| `scene/PlanetModel.tsx` | Sphere, grid and lights, declared in JSX | scene chunk |
| `scene/viewControls.ts` | OrbitControls set-up, limits and the seven button actions (Three.js only, no React) | scene chunk |
| `scene/graticule.ts` | Vertex positions for the latitude/longitude grid | scene chunk |
| `assets/planet-viewer-fallback.svg` | The static illustration | own file, fetched only when shown |

The launcher and the scene share one contract, `ExperienceSceneProps` in `types.ts`: the `experience`,
the `controlsSlot` (the reserved row the scene renders its buttons into, through a React portal) and
`onContextLost`.

### Launcher states

On Launch, in this order:

1. Reduced motion preferred (read at the moment of the click): the static illustration. Nothing is probed or loaded.
2. No WebGL 2: the static illustration.
3. Otherwise the viewer opens. The scene chunk import and the API request start together, and
   "Loading visualization…" shows until both arrive.

Every state renders inside one 16:9 frame. While the viewer is open, the control row below the frame
is reserved even before the scene arrives, so nothing on the page moves when the buttons appear.
Launch and Try again move focus to Close; Close returns it to Launch.

## Rendering

- `<Canvas frameloop="demand">` draws only when asked: the first frame, each camera change, and each
  resize (R3F asks itself). There is no continuous render loop, so an idle viewer uses no GPU time and
  there is nothing to pause when the tab is hidden.
- The pixel ratio is capped at 2 (`dpr={[1, 2]}`) and the GPU preference is `"default"`; R3F would
  otherwise ask for a laptop's discrete GPU.
- `flat` turns off tone mapping, so the colours render as specified. The canvas is transparent over a
  CSS radial gradient made from the design tokens (`surface-raised` to `void`).
- Camera: 35° field of view, starting 5 units from the centre and 15° above the equator.
- R3F sizes the canvas to the frame and updates the camera's aspect ratio when the frame resizes
  (ResizeObserver), so the sphere never stretches.

## Sphere appearance and its limits

- A sphere of radius 1 (64×32 segments) with a matte, neutral material (`#5d6b80`, roughness 0.9).
- A latitude/longitude grid: parallels and meridians every 15°, in the cyan accent at 40% opacity,
  just above the surface. It is a coordinate grid, matching the static illustration.
- One neutral white light fixed in the scene, plus a faint ambient light. Orbiting round shows the
  unlit side. The light is not tinted to suggest the host star's colour.
- **Nothing here comes from data about the planet.** There is no radius, colour, texture, terrain,
  cloud or atmosphere, and no starfield (random stars would be an invented sky). The caption says so,
  after the image class (Visual Guide §14.3), worded as in the static fallback: "◐ Scientific
  visualization · Illustrative visualization. Shape only; it does not show this world's real surface,
  colour or atmosphere."
- Below 640 px (`sm`) the caption has its own row under the canvas, in 12 px type, and the canvas
  takes the rest of the frame. Laid over a phone-width frame it would hide a third to two thirds of
  the sphere. From 640 px it lies over the foot of the frame, below the sphere.

## Mouse and touch

OrbitControls (`three/addons/controls/OrbitControls.js`) listens on the canvas.

- Drag (left mouse button or one finger) rotates; the wheel or a pinch zooms.
- Pan is off: right-drag, Shift- or Ctrl-drag and two-finger panning do nothing, so the sphere stays centred.
- Damping (inertia) and auto-rotate are off. Each input moves the camera once and asks for one
  frame; nothing keeps moving after release.
- Limits: distance 2.5 to 10, and 10° to 170° from the north pole, so the camera never flips over a pole.

## The seven controls

They sit in the reserved row below the frame, in a group named "View controls" that is described by
the hint "Drag to rotate · scroll or pinch to zoom".

| Button | Effect |
|---|---|
| Rotate left, Rotate right | 15° around the vertical axis, in the same direction as a drag that way |
| Rotate up, Rotate down | 15° around the horizontal axis, stopping at the pole limits |
| Zoom in, Zoom out | Distance × 0.8 or ÷ 0.8, stopping at the distance limits |
| Reset view | Back to the starting view |

The buttons call OrbitControls' public `rotateLeft`, `rotateUp`, `dollyIn`, `dollyOut` and `reset`,
so the same limits apply to them as to the pointer. Each is a 44×44 px `<button type="button">`: the
arrow symbol is `aria-hidden`, the accessible name is visually hidden text, and `title` gives the same
name as a tooltip.

The row's reserved height matches its layout:

| Viewport | Layout | Reserved height |
|---|---|---|
| Under 358 px | Hint above two rows of buttons (seven buttons plus page padding no longer fit in one) | 124 px |
| 358 to 767 px | Hint above one row | 72 px |
| 768 px and up | Hint and buttons side by side | 44 px |

If the buttons, gaps or hint change size, update these heights in `ExperienceLauncher.tsx` too.

## Keyboard accessibility

- Tab reaches the seven buttons in order; Enter and Space activate them. The focus ring is the global
  `:focus-visible` outline (2 px, ice).
- There are no keyboard shortcuts. OrbitControls' own key handling is not enabled
  (`listenToKeyEvents` is never called), and our code adds no key listener to the window or document.
  OrbitControls itself adds one passive key listener to the document to notice the Control key during
  wheel zooms. It never cancels the key event and is removed on dispose.
- The canvas wrapper has `role="img"` and a name that describes the sphere and points to the controls.
  The experience's description, when it has one, becomes its accessible description.

## Reduced motion

This follows the Blueprint v0.3 fallback table: when the visitor prefers reduced motion, the static
illustration replaces the interactive viewer. There is no partial mode such as slower rotation.

- **At Launch** the preference is read at the moment of the click (`prefersReducedMotion()`), because
  the browser reports a changed setting a frame later. The static illustration shows with an
  explanatory message, and nothing is probed, imported or requested.
- **While the viewer is open** `usePrefersReducedMotion()` follows the setting live. Turning reduced
  motion on replaces the viewer with the static illustration: the scene unmounts and its GPU resources
  are released. Turning it off brings the viewer back.
- **If the visitor launched with reduced motion on** and then turns it off, the static illustration
  stays until they close and launch again. 3D content only ever starts downloading from a Launch click.

## WebGL failure and fallback

| Situation | Shown in the frame | Try again |
|---|---|---|
| No WebGL 2 at Launch | Static illustration, "WebGL 2 isn't available" | No |
| API 404 | Static illustration, "no longer available" | No |
| API 5xx or network failure, after the two shared retries | Static illustration, "couldn't be loaded" | Refetches |
| Scene chunk fails to import, or the scene throws while rendering | Static illustration, "The interactive view couldn't be loaded." | Re-imports |
| WebGL context lost | Static illustration, "The interactive view stopped working." | Builds a new scene and context; the experience is not refetched |

**On phones.** Below 640 px (`sm`) the frame is only 160 to 360 px tall. The fallback tightens there:
smaller padding and gaps, a 12 px caption and a 14 px message. The illustration takes whatever height
is left: about 20 to 27 px at 320 px, 42 to 50 px at 360 px and 50 to 78 px at 375 px. The caption,
message and Try again (still 44 px tall) always fit. If they still overflow, for example with enlarged
text, "safe" centring (`justify-center-safe`) starts the content at the top instead of cutting off both
ends, and the frame scrolls. From 640 px the layout is unchanged.

**Context loss.** The browser can take a WebGL context away at any time, for example after a GPU
reset or when too many contexts are open. The scene listens for `webglcontextlost` on its canvas and
calls `onContextLost`. The launcher then marks the scene as lost and renders the fallback. This is an
explicit React state, not an error thrown from an event handler. The listener is a layout effect in
the component that renders `<Canvas>`, so React removes it before R3F starts its teardown, which
forces a context loss of its own whenever the viewer closes.

## Resource lifecycle

| Resource | Owner | Released |
|---|---|---|
| Renderer and its WebGL context | R3F | On unmount: `renderer.dispose()` then `forceContextLoss()` |
| Sphere and grid geometries, materials, lights | R3F (declared in JSX) | On unmount, by R3F. Never dispose of them by hand: that would free them twice |
| Grid vertex array | Module constant (a plain `Float32Array`, no GPU memory) | Not needed; the GPU buffer belongs to the geometry |
| OrbitControls and its listeners | `ViewRig` effect | `controls.dispose()` in its cleanup |
| OrbitControls `change` → redraw listener | `ViewRig` effect | Removed in its cleanup |
| `webglcontextlost` listener | `PlanetViewerScene` layout effect | Removed in its cleanup |
| R3F's pointer-event listeners | R3F | On unmount |
| Media-query listener | `usePrefersReducedMotion` | When the launcher unmounts |

There are no textures, timers or animation loops of our own.

## Lazy loading

- The launcher calls `import("../scene/PlanetViewerScene")` only on Launch, and Vite emits the scene,
  Three.js and R3F as one chunk. The main bundle reaches `scene/` only through that dynamic import;
  `ExperienceSceneProps` is a type-only import.
- The fallback SVG is its own file (`?no-inline`), fetched only when a fallback is shown.
- Sizes from `npm run build` at Slice 5 (12 December 2026):

  | Output | Raw | Gzip | Change from Slice 4 |
  |---|---|---|---|
  | Main JS | 372.32 kB | 116.89 kB | +1.37 kB raw, +0.49 kB gzip |
  | CSS | 20.94 kB | 5.04 kB | +2.08 kB raw, +0.44 kB gzip |
  | Scene chunk | 941.26 kB | 247.82 kB | Was a 0.39 kB placeholder |

  Of the scene chunk, Three.js is about 762 kB raw (188 kB gzip), measured in a build that split it
  out. R3F and its dependencies are about 175 kB, and the scene code about 4 kB.
- Vite warns that the scene chunk is over 500 kB. That is expected, and the warning is left visible:
  the chunk is lazy and loads only on Launch. R3F registers the whole Three.js namespace as JSX
  elements, so Three.js cannot be tree-shaken through `<Canvas>`. Trimming it is M6 work.

## Local demo (development only)

Until approved experiences are published, `npm run dev` serves the real launcher and viewer with
clearly synthetic details at `/dev/planet-viewer-demo` (`src/dev/`). It is reached by URL only, with no
link from the navigation or home page. It needs no backend data: the synthetic details are pre-filled in
the demo's own query client, so no API request is made and the app's cache and the database are not
touched. It shows a "Demo · Synthetic" label and no evidence badge (`showEvidence={false}`), since it makes
no scientific claim. The route is guarded by a literal `import.meta.env.DEV` in `app/router.tsx`, so a
production build contains neither the route nor the page (checked by searching `dist`). Delete
`src/dev/`, the route and `showEvidence` once real experiences can be reached from topic pages.

## Tests and verification

Vitest and React Testing Library, in jsdom:

- `scene/viewControls.test.ts` runs real OrbitControls on a real camera. It covers the configuration,
  each rotate button against a real drag in that direction, the pole and distance limits (buttons and
  wheel), no pan, an exact reset, and that a disposed controller ignores input.
- `scene/graticule.test.ts` checks the grid's points and counts.
- `scene/PlanetViewerScene.test.tsx` replaces R3F with a stand-in canvas, because jsdom has no WebGL.
  The OrbitControls, camera, buttons and listeners are real. It covers the canvas configuration and
  labels; the seven named controls rendered into the slot; Tab, Enter and Space; no shortcuts; drag and
  wheel wiring; context-loss reporting; and cleanup. On unmount, every listener added to a canvas, the
  document or the window must be removed, and repeated opening and closing must not accumulate any.
- `reducedMotion.test.ts` checks the live preference and its listener cleanup.
- `components/ExperienceLauncher.test.tsx` keeps every Slice 4 test and adds the reserved row, reduced
  motion (at Launch, read at the click, and switched on and off while open), context loss with retry,
  and the open viewer's caption (its image class and wording, and the layout classes that keep it off
  the sphere on phones).

These tests do not draw pixels and prove nothing about GPU behaviour.

**Real-browser smoke check (manual, Slice 5).** Headless Chrome with software WebGL (SwiftShader),
driven over the DevTools Protocol with a throwaway harness that is not committed, confirmed:

- the scene renders on WebGL 2;
- the canvas follows its frame on resize (desktop width, a shrinking container, and 375 px at 2× pixel ratio);
- a real drag and the wheel move the camera, and Tab shows the focus ring;
- 20 close and reopen cycles left no extra document listeners and raised no "too many WebGL contexts" warning;
- a real context loss shows the fallback, and Try again recovers;
- the context-loss, reduced-motion and no-WebGL fallbacks fit unclipped at 320, 360, 375 and 414 px,
  and are unclipped at 640, 768 and 1280 px, where 640 px measured identical to before; with 150% text at 320 px the fallback scrolls,
  and Try again stays reachable and works;
- reduced motion works at Launch and while the viewer is open;
- the control row's height equals its reserved height at every width from 320 to 1280 px;
- in portrait, the caption covers none of the sphere at any width from 320 to 1280 px, the frame
  stays 16:9, and the canvas follows when the window is resized across 640 px while the viewer is
  open. At 320, 360 and 375 px the sphere is about 67, 81 and 87 px across.

**Still to check in Slice 6, in real browsers:** rendering on real GPUs; mouse drag and wheel on real
hardware; touch rotate and pinch on real phones and tablets; resizing and orientation changes; repeated
launch and close watching GPU memory; screen readers (NVDA, VoiceOver); and the browser matrix
(Chrome, Edge, Firefox, Safari on macOS and iOS).

## Known limitations

- Over the viewer, the wheel zooms instead of scrolling the page, and on touch screens a drag that
  starts on the viewer rotates instead of scrolling (OrbitControls sets `touch-action: none`). The page
  still scrolls outside the frame, and Close removes the viewer.
- R3F 9.8.2 with Three.js 0.187 logs "THREE.Clock: This module has been deprecated" on each launch,
  from R3F's internal clock. It is harmless and should go away with an R3F release that uses
  `THREE.Timer`.
- After a context loss, Three.js warns "WEBGL_lose_context extension not supported" when R3F tears
  down the already-lost context. This is harmless.
- On a phone held sideways (measured at 640, 740 and 800 × 360 px) the frame is capped at 70% of the
  window's height, so the overlaid caption covers the lowest 8% of the sphere. At 320 px the evidence
  badge touches the top-left edge of the sphere by about 5 px, as it did before the caption change.
- The sphere is generic: the experience API carries no scene configuration, and every experience type
  gets the planet scene. The `experience_type` vocabulary is not defined yet.
- It has been verified only with software WebGL; there is no device or browser matrix yet.

## Deferred

**M6:** pausing when off-screen or hidden (not needed while rendering is on demand and nothing
animates), quality tiers and low-power detection, a device test matrix and frame budget, the v0.3
arrow/+/−/R keyboard shortcuts if they are still wanted, a visible information panel, scene
configuration from the API (naming the reference for any value used), real models and textures (GLB,
Draco), trimming Three.js, refining wheel and touch gestures, the black-hole visualization and the
Experiences gallery.

**M7:** the polish and accessibility review, and the cinematic homepage (parallax, scroll-driven
travel, ambience, interface sounds and a sound toggle). The viewer does not constrain any of these: it
lives in its own lazy chunk, renders into its own canvas only while open, and takes over no
application-wide pointer, scroll, keyboard or audio behaviour.
