/** Placeholder cards in the shape of the list that is loading. The visible text beside them says what loads. */
export function SkeletonCards({ count, className }: { count: number; className: string }) {
  return <ul aria-hidden="true" className={`grid gap-5 motion-safe:animate-pulse ${className}`}>
    {Array.from({ length: count }, (_, index) => <li key={index} className="min-w-0 border border-line p-6">
      <div className="h-7 w-28 max-w-full bg-surface" />
      <div className="mt-4 h-7 w-3/5 bg-surface-raised" />
      <div className="mt-3 h-5 w-4/5 bg-surface" />
    </li>)}
  </ul>;
}
