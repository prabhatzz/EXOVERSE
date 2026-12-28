import { useId } from "react";
import { VisualClassMark } from "../science/VisualClassMark";

/**
 * How the figure holds itself: its right arm (shoulder, elbow, glove), its left arm, its legs and its lean.
 * It is always seen from behind and lit from the upper right, like the planets, whatever it does.
 */
const POSES = {
  arrival: { right: "M148 138 Q176 164 186 208", left: "M52 138 Q30 178 34 226", legs: ["M80 236 Q74 292 68 344", "M120 236 Q126 292 134 344"], lean: 0 },
  drifting: { right: "M148 138 Q180 152 192 190", left: "M52 138 Q22 166 24 208", legs: ["M80 236 Q66 286 70 334", "M120 236 Q132 276 118 326"], lean: -14 },
  observing: { right: "M148 138 Q168 182 160 228", left: "M52 138 Q32 182 40 228", legs: ["M80 236 Q76 292 72 344", "M120 236 Q124 292 128 344"], lean: 0 },
  leading: { right: "M148 134 Q184 122 204 92", left: "M52 138 Q26 172 34 214", legs: ["M80 236 Q62 284 48 326", "M120 236 Q118 288 98 334"], lean: 12 },
};
export type Pose = keyof typeof POSES;

/**
 * The astronaut companion (VIS-C5): one figure for the whole site. This is a stand-in, a shape in the dark with
 * light along one side, until the final artwork exists; what that has to be is set out in
 * ../universe/COMPANION.md. It is decoration: hidden from screen readers, and never over text or a control.
 */
export function Astronaut({ pose, mirrored = false, className }: { pose: Pose; mirrored?: boolean; className: string }) {
  const { right, left, legs, lean } = POSES[pose];
  const id = useId(), paint = (name: string) => `url(#${id}${name})`;
  const limb = (d: string, width: number) => <g key={d} fill="none" strokeLinecap="round">
    <path d={d} stroke={paint("suit")} strokeWidth={width} />
    <path d={d} stroke={paint("edge")} strokeWidth={width * 0.2} transform={`translate(${width * 0.37} -1)`} filter={paint("soft")} />
  </g>;
  return <svg aria-hidden="true" viewBox="0 0 200 380" className={`pointer-events-none overflow-visible ${className}`}>
    <defs>
      <linearGradient id={`${id}suit`} gradientUnits="userSpaceOnUse" x1="10" y1="260" x2="200" y2="110">
        <stop stopColor="#04060b" /><stop offset=".55" stopColor="#121a27" /><stop offset="1" stopColor="#34465a" />
      </linearGradient>
      <linearGradient id={`${id}edge`} gradientUnits="userSpaceOnUse" x1="30" y1="330" x2="190" y2="60">
        <stop stopColor="#8fd4e2" stopOpacity="0" /><stop offset=".45" stopColor="#8fd4e2" stopOpacity=".28" /><stop offset="1" stopColor="#fff1e2" stopOpacity=".95" />
      </linearGradient>
      <radialGradient id={`${id}helmet`} cx=".74" cy=".24" r=".85">
        <stop stopColor="#b9c9d4" /><stop offset=".16" stopColor="#596b7d" /><stop offset=".45" stopColor="#1c2635" /><stop offset="1" stopColor="#05080e" />
      </radialGradient>
      <filter id={`${id}soft`} x="-40%" y="-40%" width="180%" height="180%"><feGaussianBlur stdDeviation="1.5" /></filter>
    </defs>
    <g transform={`${mirrored ? "translate(200 0) scale(-1 1) " : ""}rotate(${lean} 100 190)`}>
      {limb(left, 31)}
      {legs.map(leg => limb(leg, 38))}
      {/* Boots and gloves: the ends of the limbs, a little heavier. */}
      {[...legs, left, right].map((d, i) => {
        const [x, y] = d.split(" ").slice(-2);
        return <circle key={d} cx={x} cy={Number(y) + 4} r={i < 2 ? 21 : 15.5} fill={paint("suit")} />;
      })}
      <path d="M52 122 Q100 104 148 122 Q160 178 146 246 Q100 262 54 246 Q40 178 52 122 Z" fill={paint("suit")} />
      <path d="M147 124 Q159 178 146 244" fill="none" stroke={paint("edge")} strokeWidth="4" filter={paint("soft")} />
      {limb(right, 31)}
      {/* The life-support pack. */}
      <rect x="55" y="104" width="90" height="118" rx="15" fill={paint("suit")} stroke="#5d7285" strokeOpacity=".35" />
      <path d="M130 105.5 Q144.5 105.5 144.5 120 V206" fill="none" stroke={paint("edge")} strokeWidth="2.5" filter={paint("soft")} />
      <path d="M66 134 H134 M66 196 H134 M78 146 V184 M122 146 V184" stroke="#8aa2b5" strokeOpacity=".2" strokeWidth="1.5" />
      <circle cx="100" cy="164" r="1.8" fill="#70d6e8" />
      <circle cx="100" cy="66" r="42" fill={paint("helmet")} />
      <path d="M112 25.8 A42 42 0 0 1 141 74" fill="none" stroke="#fff1e2" strokeOpacity=".9" strokeWidth="2.2" filter={paint("soft")} />
      <path d="M64 87 Q100 108 136 87" fill="none" stroke="#8aa2b5" strokeOpacity=".3" strokeWidth="2" />
    </g>
  </svg>;
}

/** Shown wherever the companion is: a picture with an imagined figure is never more than an artist's impression. */
export function CompanionTag({ className = "" }: { className?: string }) {
  return <p className={`plate-tag max-plate:hidden ${className}`}><VisualClassMark of="artist" />Companion · artist’s impression</p>;
}
