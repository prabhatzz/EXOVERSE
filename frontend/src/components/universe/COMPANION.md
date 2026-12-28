# The companion: what the final artwork has to be

The figure in `components/art/Astronaut.tsx` is a **stand-in**, there to prove places, movement and scale. It is
not the final character. The final artwork replaces what `Astronaut` draws; `Companion` and the CSS stay.

## What exists

- **Places** (`universe.css`, `data-place`): `world`, beside the planet, and `onward`, over the way to the next topic.
- **Poses**: `arrival`, `drifting`, `observing`, `leading`.
- **Movement**: it arrives along a curve, moves with the near stars, and goes ahead of the visitor, then fades, when
  they enter the observatory. Under 900 px, where there is no free space beside the planet, it is not shown.

## What the artwork must be

| | |
|---|---|
| Figure | One adult-proportioned astronaut, the same person and suit in every pose. No face: visor closed, or seen from behind |
| Suit | Invented. No agency's design, badge, flag, logo or lettering |
| View | From behind or three-quarters from behind, looking where the visitor looks |
| Light | One hard light from the upper right, as on the planets, and deep shadow on the left. No glow baked in |
| Finish | Rendered or painted with real folds, scratches and reflections. Not flat, not outlined, not a cartoon |
| Poses | The four above, each whole, with no limb cut off |
| Anchor | The feet, or the lowest point, at the bottom centre of one shared canvas size, so poses can be exchanged |
| Files | Transparent AVIF or WebP at 320 and 640 px wide, at most about 60 kB each at 640 px |
| Rights | A recorded creator, tool and licence that allows this use. The large master files stay outside Git (VIS-D19) |

Movement in the figure itself (a turning head, a drifting tether) is a later step: it needs either separate
layers with a pivot each, or a short sequence of frames. Decide which before the artwork is ordered.

## Rules for every use (VIS-C5)

- Hidden from screen readers. It never carries information that is not also in words.
- Marked ○ Artist's impression, in the caption or with its own tag.
- Never over text or a control, and it steps back when the visitor starts to explore.
- One figure in view at a time.
