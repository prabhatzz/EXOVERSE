/** Placeholder cards in the shape of the list that is loading. The visible text beside them says what loads. */
export function SkeletonCards({ count, className }: { count: number; className: string }) {
  return <ul aria-hidden="true" className={`grid gap-3 motion-safe:animate-pulse ${className}`}>
    {Array.from({ length: count }, (_, index) => <li key={index} className="rounded border border-dim/40 bg-surface p-5">
      <div className="h-6 w-1/2 rounded bg-surface-raised" />
      <div className="mt-4 h-4 w-3/4 rounded bg-surface-raised" />
    </li>)}
  </ul>;
}
