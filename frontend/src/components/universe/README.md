# The universe every page stands in

One sky, one glass, one way of answering the visitor, and one companion, shared by every page. The Planet Viewer
is the first page to use all of it. The styles are in `src/styles/universe.css`.

| Part | Use it by | What it does |
|---|---|---|
| `Sky.tsx` | Nothing to do: `AppShell` mounts it once | A still sky picture and two layers of stars. Each part of the site looks at another part of it (`data-region`) |
| `pointerField.ts` | `data-lean` on any element; `data-depth="far"` or `"near"` on a layer | One listener writes where the pointer is as CSS variables. No React rendering |
| `Words.tsx` | `<Words>{title}</Words>` | Each word of a title leans by itself. It still reads and copies as one text |
| Glass | `glass` on a panel; `glass glass-button` on a button, with `glass-button-lit` for the one main action | A see-through pane with a lit rim. With `data-lean`, light follows the pointer across it |
| Unfolding | `unfolds` on a section | Its children come out of the distance as they are scrolled to |
| Coming forward | `comes-forward` | For something that answers a click |
| `Companion.tsx` | `<Companion place="…" pose="…" />` | The astronaut, at a named place. See `COMPANION.md` |
| `sound.ts`, `soundscape.ts`, `SoundControl.tsx` | `playCue("enter" \| "leave" \| "select")` | Quiet sound, made in the browser. A cue does nothing while sound is off |

## Rules it keeps

- **No canvas or WebGL.** Outside the observatory a page is pictures and CSS.
- **Two moving depths, `far` and `near`** (VIS-D12). A new layer joins one of them; there is no third.
- **Scrolling belongs to the browser** (VIS-D18). Scroll effects are CSS scroll-driven animations: no scroll or wheel
  listener. A browser without them shows everything in place.
- **Touch has no hover.** Only a mouse or a pen makes things lean, and nothing depends on it.
- **Reduced motion** stops leaning, depth, unfolding and the companion's travel. Everything stands in its place.
- Only `transform`, `translate`, `scale` and `opacity` are animated, and nothing loops.
- **The sky is invented.** The footer says so on every page. It is not a map of a real sky.
- **Paper gets everything.** Unfolding is for the screen only. The print styles leave out the sky and the scene, turn
  the words dark on white, and make the table of measurements fit the page, its sources included.

## Sound

Off on every visit, and never remembered (FR-33, VIS-D13, VIS-D15). No `AudioContext` exists until the visitor
turns sound on in the header, where the switch and the volume always are. It stops in a hidden tab. There are no
audio files: `soundscape.ts` makes a low chord, a slow wind and rare bells. It is mood, not the sound of a place, and the
footer credits it as specification section 11.3 asks: sound design, creator, licence.

## The pictures

`node scripts/render-sky.mjs` draws the sky once, offline, and writes `assets/sky-2560.webp` (118 kB) and
`assets/sky-1280.webp` (45 kB); a browser loads one of them. The stars are two small SVG tiles.

## Tests

- `pointerField.test.ts`, `SoundControl.test.tsx`, `app/layout/AppShell.test.tsx`
- `e2e/universe.spec.ts`: a real browser, for what depends on layout, scrolling and reduced motion.
