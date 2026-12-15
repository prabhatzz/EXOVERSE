import { useQuery } from "@tanstack/react-query";
import { getCategories } from "./api";

// The collections change only when content is published, so one fetch per five minutes is plenty.
export function useCategories() {
  return useQuery({
    queryKey: ["categories"],
    queryFn: ({ signal }) => getCategories(signal),
    staleTime: 5 * 60_000,
  });
}
