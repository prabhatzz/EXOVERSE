import type { RouteObject } from "react-router";
import { HomePage } from "../pages/HomePage";
import { NotFoundPage } from "../pages/NotFoundPage";
import { TopicPage } from "../pages/TopicPage";
import { AppShell } from "./layout/AppShell";

export const routes: RouteObject[] = [
  {
    element: <AppShell />,
    children: [
      { index: true, element: <HomePage /> },
      { path: "topic/:slug", element: <TopicPage /> },
      { path: "*", element: <NotFoundPage /> },
    ],
  },
];
