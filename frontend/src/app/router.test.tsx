import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import { createMemoryRouter, RouterProvider } from "react-router";
import { expect, it } from "vitest";
import { buildRoutes, routes } from "./router";

function open(dev: boolean, path: string) {
  const router = createMemoryRouter(buildRoutes(dev), { initialEntries: [path] });
  render(<QueryClientProvider client={new QueryClient()}><RouterProvider router={router} /></QueryClientProvider>);
}

const paths = (dev: boolean) => buildRoutes(dev)[0]!.children!.map(route => route.path ?? "(index)");

it("adds the demo route in development only, leaving every other route as it was", () => {
  expect(paths(false)).toEqual(["(index)", "explore", "topic/:slug", "*"]);
  expect(paths(true)).toEqual(["(index)", "explore", "topic/:slug", "dev/planet-viewer-demo", "*"]);
});

it("serves the demo page in development", async () => {
  open(true, "/dev/planet-viewer-demo");
  expect(await screen.findByRole("heading", { name: "Planet Viewer — Interactive Demo" })).toBeVisible();
});

it("treats the demo URL as an unknown page in production", () => {
  open(false, "/dev/planet-viewer-demo");
  expect(screen.getByRole("heading", { name: "Page not found" })).toBeVisible();
  expect(screen.queryByText(/Interactive Demo/)).not.toBeInTheDocument();
});

it("exports the application routes for the current environment (tests run in development mode)", () => {
  expect(routes).toHaveLength(1);
  expect(import.meta.env.DEV).toBe(true);
});

it("does not link to the demo from the home page or the navigation", async () => {
  open(true, "/");
  expect(await screen.findByRole("heading", { name: "Exoverse", level: 1 })).toBeVisible();
  expect(screen.queryByRole("link", { name: /demo/i })).not.toBeInTheDocument();
});
