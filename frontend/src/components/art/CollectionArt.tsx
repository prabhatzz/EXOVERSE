import type { ReactNode } from "react";

/** One circle or ellipse, placed in per cent of the plate. (`rounded-full` would turn a wide one into a pill.) */
function Ring({ box, tone = "border-mist/40", tilt = 0, className = "border" }: { box: string; tone?: string; tilt?: number; className?: string }) {
  return <div className={`absolute rounded-[50%] ${className} ${tone} ${box}`} style={tilt ? { rotate: `${tilt}deg` } : undefined} />;
}

/** A small glowing point. */
const Glow = ({ box }: { box: string }) => <div className={`absolute aspect-square rounded-full ${box}`}
  style={{ background: "radial-gradient(circle, var(--color-starlight) 0%, rgb(167 180 199 / 0.5) 50%, transparent 100%)" }} />;

const lines = (children: ReactNode) => <svg viewBox="0 0 400 300" className="absolute inset-0 size-full">{children}</svg>;

// Placed on the plate's centre line.
const MIDDLE = "left-1/2 top-1/2 -translate-1/2";

/** The mockup's drawing for each collection, by the slug the API gives it. */
const DRAWINGS: Record<string, ReactNode> = {
  "exoplanets-life": <>
    <div className="world-sphere absolute left-[38%] top-1/2 aspect-square h-[82%] -translate-y-1/2" />
    <Glow box="left-[24%] top-[18%] w-[4.5%]" />
  </>,
  "black-holes": <>
    <Ring box={`${MIDDLE} h-[26%] w-[78%]`} className="border-[8px] shadow-[0_0_24px_rgb(112_214_232/0.16)]" tone="border-mist/55" />
    <Ring box={`${MIDDLE} aspect-square h-[54%]`} className="border-2" tone="border-starlight/35" />
    <div className={`absolute ${MIDDLE} aspect-square h-[40%] rounded-full bg-[#02040a] shadow-[0_0_0_2px_rgb(244_247_251/0.6)]`} />
  </>,
  "stars-galaxies": <>
    <Ring box={`${MIDDLE} h-[35%] w-[70%]`} tone="border-mist/45" tilt={-18} />
    <Ring box={`${MIDDLE} h-[24%] w-[52%]`} tone="border-mist/35" tilt={-18} />
    <Ring box={`${MIDDLE} h-[14.5%] w-[34%]`} tone="border-mist/30" tilt={-18} />
    <Glow box={`${MIDDLE} w-[10%]`} />
  </>,
  "cosmic-mysteries": lines(<>
    <path d="M40 220 L120 160 L200 190 L270 110 L360 150M120 160 L150 70 L270 110M200 190 L230 260 L330 240 L360 150M60 90 L150 70" fill="none" stroke="rgb(160 190 220 / 0.35)" />
    <g fill="var(--color-mist)">
      {[[40, 220, 3], [120, 160, 4], [200, 190, 3], [270, 110, 5], [360, 150, 3], [150, 70, 3], [230, 260, 3], [330, 240, 4], [60, 90, 2]]
        .map(([cx, cy, r]) => <circle key={cx} cx={cx} cy={cy} r={r} />)}
    </g>
  </>),
  "multiverse-theory": <>
    <Ring box="left-[16%] top-[24%] aspect-square h-[56%] bg-[radial-gradient(circle_at_40%_35%,rgb(112_214_232/0.1),transparent_70%)]" tone="border-mist/45" />
    <Ring box="left-[40%] top-[10%] aspect-square h-[44%]" tone="border-mist/35" />
    <Ring box="left-[56%] top-[42%] aspect-square h-[37%]" tone="border-mist/30" />
    <Ring box="left-[74%] top-[18%] aspect-square h-[22%]" tone="border-mist/20" />
  </>,
  "future-spacecraft": lines(<>
    <path d="M80 160 L250 150 Q300 150 320 160 Q300 170 250 170 L80 170 ZM120 150 L150 110 L200 110 L190 150M120 170 L150 210 L200 210 L190 170M80 160 L60 150M80 170 L60 180" fill="none" stroke="rgb(160 190 220 / 0.55)" strokeWidth="1.2" />
    <path d="M60 165 L10 165" stroke="var(--color-ice)" strokeOpacity="0.5" strokeWidth="2" />
  </>),
  "universe-origins": <>
    <Ring box={`${MIDDLE} aspect-square h-[106%]`} tone="border-mist/15" />
    <Ring box={`${MIDDLE} aspect-square h-[77%]`} tone="border-mist/20" />
    <Ring box={`${MIDDLE} aspect-square h-[48%]`} tone="border-mist/30" />
    <Glow box={`${MIDDLE} h-[19%]`} />
  </>,
};

/**
 * A line drawing for a collection; a plain star field for one without its own. Fills its positioned parent.
 * Decoration only: it is not data, and it carries no visual class, because the API does not classify it.
 * Whoever shows it says beside it that it is an illustration.
 */
export function CollectionArt({ slug }: { slug: string }) {
  return <div aria-hidden="true" className="absolute inset-0">{DRAWINGS[slug]}</div>;
}
