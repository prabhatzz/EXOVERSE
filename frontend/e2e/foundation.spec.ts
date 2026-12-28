import type { Page } from "@playwright/test";
import { expect, test } from "./same-origin";

// Release 1 foundation: what the component tests cannot prove, because jsdom neither lays out nor scrolls.
// Everything here uses the synthetic fixture; it says nothing about real content.

const PHONE = { width: 375, height: 740 };
const TABLET = { width: 768, height: 1024 };

// F3's cards on the real API: value, uncertainty, unit, value kind, evidence label and source together.
test("a topic's measurements show their uncertainty, unit, kind, evidence and source, and never a draft", async ({ page }) => {
  await page.goto("/topic/e2e-synthetic-world");
  const toggle = page.getByRole("button", { name: /Explore the Science/ });
  await expect(toggle).toContainText("2 properties");
  await toggle.click();

  const cards = page.locator("#science-panel").getByRole("listitem");
  await expect(cards).toHaveCount(2);
  const number = cards.nth(0);
  await expect(number.getByRole("heading", { name: "Fixture number" })).toBeVisible();
  await expect(number).toContainText("12.5 +0.5/−0.25 fixture units");
  await expect(number).toContainText("Derived");
  await expect(number).toContainText("Established");
  await expect(number.getByRole("link", { name: "Synthetic E2E source" })).toHaveAttribute("href", "https://example.invalid/e2e-source");
  await expect(number).toContainText("2 measurements"); // the draft is not counted
  await expect(cards.nth(1)).toContainText("Fixture class");
  await expect(cards.nth(1)).toContainText("Hypothesis");
  await expect(page.getByText("98.75")).toHaveCount(0);
});

test("going Back to a list returns to the position it was left at", async ({ page }) => {
  await page.setViewportSize(PHONE);
  await page.goto("/explore?evidence=HYPOTHESIS");
  const card = page.getByRole("link", { name: "Evidence Fixture H15" });
  await card.scrollIntoViewIfNeeded();
  const left = await page.evaluate(() => window.scrollY);
  expect(left).toBeGreaterThan(500);

  await card.click();
  await expect(page.getByRole("heading", { level: 1, name: "Evidence Fixture H15" })).toBeFocused();
  expect(await page.evaluate(() => window.scrollY)).toBe(0);

  await page.goBack();
  await expect(page.getByRole("heading", { level: 1, name: "Explore" })).toBeFocused();
  await expect(card).toBeInViewport();
  expect(Math.abs(await page.evaluate(() => window.scrollY) - left)).toBeLessThan(5);
});

test("going Back to the home page's collections returns to the position they were left at", async ({ page }) => {
  await page.setViewportSize({ width: PHONE.width, height: 400 }); // short, so that the few fixture cards need scrolling
  await page.goto("/");
  await page.getByRole("link", { name: "Explore the collections" }).click();
  const card = page.getByRole("main").getByRole("link", { name: "Evidence Fixture Collection" });
  await card.scrollIntoViewIfNeeded();
  await page.evaluate(() => window.scrollTo(0, document.body.scrollHeight));
  const left = await page.evaluate(() => window.scrollY);
  const heading = page.getByRole("heading", { level: 2, name: "Explore" });
  await expect(heading).not.toBeInViewport(); // or this test proves nothing

  await card.click();
  await expect(page.getByRole("heading", { level: 1, name: "Explore" })).toBeFocused();
  await page.goBack();
  await expect(heading).toBeFocused();
  await expect(card).toBeInViewport();
  expect(Math.abs(await page.evaluate(() => window.scrollY) - left)).toBeLessThan(5);
});

test("every suggestion can be seen when reached by keyboard, and the rest are one link away", async ({ page }) => {
  await page.goto("/");
  const box = page.getByRole("combobox", { name: "Search topics" });
  await box.fill("evidence fixture");
  const options = page.getByRole("listbox", { name: "Topic suggestions" }).getByRole("option");
  await expect(options).toHaveCount(8);
  await expect(options.nth(7)).not.toBeInViewport({ ratio: 1 }); // the list scrolls, or this test proves nothing
  await box.press("ArrowUp"); // from the input to the last option
  await expect(options.nth(7)).toHaveAttribute("aria-selected", "true");
  await expect(options.nth(7)).toBeInViewport({ ratio: 1 });

  await page.getByRole("link", { name: "See all 27 results" }).click();
  await expect(page).toHaveURL(/\/explore\?q=evidence\+fixture$/);
  await expect(page.getByText("27 topics")).toBeVisible();
});

// The M3 demonstration runs with the machine disconnected, which the browser reports as "offline".
test("the application keeps loading data after the browser reports that it is offline", async ({ page }) => {
  await page.goto("/explore?category=e2e-synthetic-collection");
  await page.evaluate(() => window.dispatchEvent(new Event("offline")));
  await page.getByRole("link", { name: "Synthetic E2E World" }).click();
  await expect(page.getByRole("heading", { level: 1, name: "Synthetic E2E World" })).toBeVisible();
  await expect(page.getByRole("region", { name: "Related topics" }).getByRole("link", { name: "Fixture Node Alpha" })).toBeVisible();
});

/** How far the page is wider than the screen; anything above 0 makes the whole page scroll sideways. */
const overflow = (page: Page) => page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);

for (const [device, viewport] of Object.entries({ phone: PHONE, tablet: TABLET })) {
  test(`on a ${device} no page scrolls sideways and the search box is wide enough to use`, async ({ page }) => {
    await page.setViewportSize(viewport);
    for (const [path, heading] of [
      ["/", "Exoverse"], ["/explore", "Explore"], ["/explore?q=evidence+fixture", "Explore"],
      ["/topic/e2e-synthetic-world", "Synthetic E2E World"], ["/no-such-page", "Page not found"],
    ] as const) {
      await page.goto(path);
      await expect(page.getByRole("heading", { level: 1, name: heading })).toBeVisible();
      await expect(page.getByRole("main").getByRole("status")).toHaveCount(0); // loaded, not a skeleton
      expect(await overflow(page), `${path} at ${viewport.width} px`).toBeLessThanOrEqual(0);
    }
    const box = await page.getByRole("combobox", { name: "Search topics" }).boundingBox();
    expect(box!.width).toBeGreaterThan(280);
    expect(box!.height).toBeGreaterThanOrEqual(44);
  });
}
