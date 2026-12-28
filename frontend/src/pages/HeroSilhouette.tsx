/**
 * M4 stand-in for the hero artwork (Homepage Visual Breakdown section 3: "a grey astronaut silhouette"). A flat,
 * neutral shape with no detail, insignia or animation. The licensed or rendered artwork replaces it in M7.
 */
export function HeroSilhouette({ className }: { className: string }) {
  return <svg aria-hidden="true" viewBox="0 0 200 240" className={className} fill="currentColor" stroke="currentColor">
    <g transform="rotate(-14 100 120)" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="100" cy="48" r="29" stroke="none" />
      <rect x="62" y="72" width="76" height="80" rx="22" stroke="none" />
      <g fill="none" strokeWidth="24">
        <path d="M72 90 42 118 26 98" />
        <path d="M128 90 160 108 176 84" />
        <path d="M84 146 74 184 88 218" />
        <path d="M116 146 132 178 124 212" />
      </g>
    </g>
  </svg>;
}
