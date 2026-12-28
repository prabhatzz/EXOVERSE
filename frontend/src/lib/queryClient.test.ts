import { onlineManager } from "@tanstack/react-query";
import { expect, it, onTestFinished } from "vitest";
import { makeQueryClient } from "./queryClient";

/** Makes TanStack Query believe what the browser's `offline` event told it. */
function goOffline() {
  onlineManager.setOnline(false);
  onTestFinished(() => onlineManager.setOnline(true));
}

// The local application must work with the network cable unplugged (M3's offline demonstration): the API is on
// the same machine, so the browser's "offline" says nothing about it.
it("still asks the API after the browser reports that it is offline", async () => {
  goOffline();
  const answer = makeQueryClient().fetchQuery({ queryKey: ["synthetic"], queryFn: () => Promise.resolve("answered") });
  const outcome = await Promise.race([answer, new Promise(resolve => setTimeout(() => resolve("paused"), 200))]);
  expect(outcome).toBe("answered");
});
