export function publishedTopicsLabel(count: number): string {
  if (count === 0) return "No published topics yet";
  return count === 1 ? "1 published topic" : `${count} published topics`;
}
