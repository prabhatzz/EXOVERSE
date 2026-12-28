import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { useState } from "react";
import { ExperienceLauncher } from "../features/experience/components/ExperienceLauncher";
import type { ExperienceDetail } from "../features/experience/types";
import { DEMO_SLUG, demoDetail, demoSummary } from "./demoExperience";

// A week ahead, so the pre-filled entry does not count as stale for the whole dev session and the launcher
// never asks the API for it. Kept under 24 days: browsers cap timers at 2^31 ms, and TanStack Query sets one.
const WEEK_MS = 7 * 24 * 60 * 60 * 1000;

/** A private query client holding only the synthetic entry, so nothing reaches the app's cache or the API. */
function makeDemoClient(): QueryClient {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false, refetchOnWindowFocus: false } } });
  client.setQueryData(["experience", DEMO_SLUG], demoDetail as ExperienceDetail, { updatedAt: Date.now() + WEEK_MS });
  return client;
}

/**
 * Development-only demonstration of the real planet viewer (F3.6 Slice 5), reachable only by URL in
 * `npm run dev`. It is the production ExperienceLauncher with synthetic details; delete this folder and
 * its route once approved experiences can be reached from topic pages.
 */
export function PlanetViewerDemoPage() {
  const [client] = useState(makeDemoClient);
  return <div>
    <QueryClientProvider client={client}>
      <ExperienceLauncher experience={demoSummary} showEvidence={false}>
        <div className="relative z-10 space-y-4 pt-6 plate:max-w-[44%]">
          <h1 className="display-section">Planet Viewer — Interactive Demo</h1>
          <p className="chip border-ice text-ice">
            Demo · Synthetic
          </p>
          <p className="max-w-prose text-mist">
            A procedural demonstration planet, not a scientifically accurate planetary model. It is not TRAPPIST-1e or
            any other real world, and none of this comes from the Exoverse database. It exists only so the interactive
            view can be tried locally.
          </p>
        </div>
      </ExperienceLauncher>
    </QueryClientProvider>
  </div>;
}
