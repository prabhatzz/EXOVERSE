import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { act, render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { createMemoryRouter, RouterProvider } from "react-router";
import { expect, it } from "vitest";
import { server } from "../../test/msw/server";
import { routes } from "../router";

function open(path = "/no-such-page") {
  server.use(http.get("*/api/v1/categories", () => HttpResponse.json({ items: [] })));
  const router = createMemoryRouter(routes, { initialEntries: [path] });
  render(<QueryClientProvider client={new QueryClient()}><RouterProvider router={router} /></QueryClientProvider>);
  return Object.assign(userEvent.setup(), { router });
}

const nav = () => screen.getByRole("navigation", { name: "Primary" });
const toggle = () => within(nav()).getByRole("button", { name: "Search" });
const box = () => screen.queryByRole("combobox", { name: "Search topics" });

it("keeps search one click away: the header button opens the box, ready to type in, and closes it", async () => {
  const user = open();
  expect(toggle()).toHaveAttribute("aria-expanded", "false");
  expect(box()).not.toBeInTheDocument();

  await user.click(toggle());
  expect(toggle()).toHaveAttribute("aria-expanded", "true");
  expect(box()).toHaveFocus();
  expect(document.getElementById(toggle().getAttribute("aria-controls")!)).toContainElement(box());

  await user.click(toggle());
  expect(box()).not.toBeInTheDocument();
});

it("closes the search with Escape and gives the button its focus back", async () => {
  const user = open();
  await user.click(toggle());
  await user.keyboard("{Escape}");
  expect(box()).not.toBeInTheDocument();
  expect(toggle()).toHaveFocus();
});

it("closes the search when focus moves on to the page, which the open panel would cover", async () => {
  const user = open();
  await user.click(toggle());
  await user.tab({ shift: true });
  expect(toggle()).toHaveFocus();
  expect(box()).toBeInTheDocument(); // still inside the header
  await user.tab();
  expect(box()).toHaveFocus();
  await user.tab();
  expect(screen.getByRole("link", { name: "Explore all topics" })).toHaveFocus();
  expect(box()).not.toBeInTheDocument();
});

it("gives the heading the focus when the search leads to the page already shown", async () => {
  const user = open();
  await user.click(toggle());
  await act(() => user.router.navigate("/no-such-page"));
  expect(box()).not.toBeInTheDocument();
  expect(screen.getByRole("heading", { level: 1 })).toHaveFocus();
});

it("closes the search when another page is opened, and leaves it closed on going back", async () => {
  const user = open();
  await user.click(toggle());
  await act(() => user.router.navigate("/another-missing-page"));
  expect(box()).not.toBeInTheDocument();
  await act(() => user.router.navigate(-1));
  expect(box()).not.toBeInTheDocument();
});

it("marks Explore as the current page on the Explore page only", async () => {
  server.use(http.get("*/api/v1/topics", () => HttpResponse.json({ items: [], page: 0, size: 20, totalItems: 0, totalPages: 0 })));
  const user = open();
  const explore = within(nav()).getByRole("link", { name: "Explore" });
  expect(explore).not.toHaveAttribute("aria-current");
  await user.click(explore);
  expect(explore).toHaveAttribute("aria-current", "page");
});

it("says on every page that the site is independent, with no link to a page that does not exist", () => {
  open();
  const footer = screen.getByRole("contentinfo");
  expect(footer).toHaveTextContent("Independent, not endorsed by NASA or any agency");
  expect(within(footer).queryByRole("link")).not.toBeInTheDocument();
});

it("keeps one sky behind every page, moving it on with the visitor, and hides it from screen readers", async () => {
  const user = open();
  const sky = document.querySelector(".sky")!;
  expect(sky).toHaveAttribute("aria-hidden", "true");
  expect(sky).toHaveAttribute("data-region", "elsewhere");
  await user.click(screen.getByRole("link", { name: "Explore all topics" }));
  expect(document.querySelectorAll(".sky")).toHaveLength(1);
  expect(document.querySelector(".sky")).toBe(sky); // the same element, so that it can travel
  expect(sky).toHaveAttribute("data-region", "atlas");
  expect(sky.querySelectorAll("[data-depth]")).toHaveLength(2); // two moving layers at most (VIS-D12)
  expect(screen.getByRole("contentinfo")).toHaveTextContent("The sky behind the pages is imagined, not a map of a real one");
});

it("credits the sound as sound design, on every page, and says that it is no recording", () => {
  open();
  expect(screen.getByRole("contentinfo")).toHaveTextContent("Sound design · Prabhat Gupta · MIT licence · Made in your browser, not recorded in space");
});
