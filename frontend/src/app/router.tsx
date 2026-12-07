import type { RouteObject } from "react-router";
import { HomePage } from "../pages/HomePage";
import { NotFoundPage } from "../pages/NotFoundPage";
import { TopicRoutePlaceholder } from "../pages/TopicRoutePlaceholder";
import { AppShell } from "./layout/AppShell";

export const routes: RouteObject[] = [
  {
    element: <AppShell />,
    children: [
      { index: true, element: <HomePage /> },
      { path: "topic/:slug", element: <TopicRoutePlaceholder /> },
      { path: "*", element: <NotFoundPage /> },
    ],
  },
];
