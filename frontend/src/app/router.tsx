import type { RouteObject } from "react-router";
import { ExplorePage } from "../pages/ExplorePage";
import { HomePage } from "../pages/HomePage";
import { NotFoundPage } from "../pages/NotFoundPage";
import { RouteErrorPage } from "../pages/RouteErrorPage";
import { TopicPage } from "../pages/TopicPage";
import { AppShell } from "./layout/AppShell";

// Local demonstration of the planet viewer. The guard must stay a literal `import.meta.env.DEV` right
// here: Vite replaces it with `false` in a production build, and the bundler then drops this route and its
// dynamic import, so no demo chunk exists in production. (Passing the flag through a function parameter
// would hide that from the bundler and ship the demo.)
const demoRoutes: RouteObject[] = import.meta.env.DEV ? [{
  path: "dev/planet-viewer-demo",
  HydrateFallback: () => null, // shown while the lazy route loads on a first visit; also silences React Router's warning
  lazy: async () => ({ Component: (await import("../dev/PlanetViewerDemoPage")).PlanetViewerDemoPage }),
}] : [];

/** `withDemo` is a parameter only so tests can build both shapes; the application passes the development flag. */
export function buildRoutes(withDemo: boolean): RouteObject[] {
  return [
    {
      element: <AppShell />,
      children: [
        {
          // Pathless layout route: a page that fails to render is replaced by the error page inside the
          // shell, so the navigation and the skip link stay usable.
          errorElement: <RouteErrorPage />,
          children: [
            { index: true, element: <HomePage /> },
            { path: "explore", element: <ExplorePage /> },
            { path: "topic/:slug", element: <TopicPage /> },
            ...(withDemo ? demoRoutes : []),
            { path: "*", element: <NotFoundPage /> },
          ],
        },
      ],
    },
  ];
}

export const routes = buildRoutes(import.meta.env.DEV);
