import type { Page } from "@playwright/test";
import { expect, test } from "./same-origin";

// Release 1 foundation: what the component tests cannot prove, because jsdom neither lays out nor scrolls.
// Everything here uses the synthetic fixture; it says nothing about real content.

const PHONE = { width: 375, height: 740 };
const TABLET = { width: 768, height: 1024 };

// The measurements table on the real API: value, uncertainty, unit, value kind, evidence label and source together.
test("a topic's measurements show their uncertainty, unit, kind, evidence and source, and never a draft", async ({ page }) => {
  await page.goto("/topic/e2e-synthetic-world");
  const rows = page.getByRole("region", { name: "Measurements" }).getByRole("row");
  await expect(rows).toHaveCount(3); // the column headings and two properties
  const cells = rows.nth(1).getByRole("cell");
  await expect(rows.nth(1).getByRole("rowheader")).toContainText("Fixture number");
  await expect(rows.nth(1).getByRole("rowheader")).toContainText("2 measurements"); // the draft is not counted
  await expect(cells.nth(0)).toHaveText("12.5");
  await expect(cells.nth(1)).toHaveText("+0.5/−0.25");
  await expect(cells.nth(2)).toHaveText("fixture units");
  await expect(cells.nth(3)).toHaveText("Derived");
  await expect(cells.nth(4)).toContainText("Established");
  await expect(cells.nth(5).getByRole("link", { name: "Synthetic E2E source" })).toHaveAttribute("href", "https://example.invalid/e2e-source");
  await expect(rows.nth(2)).toContainText("Fixture class");
  await expect(rows.nth(2)).toContainText("Hypothesis");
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
  await expect(page.getByRole("heading", { level: 1, name: "Explore the universe." })).toBeFocused();
  await expect(card).toBeInViewport();
  expect(Math.abs(await page.evaluate(() => window.scrollY) - left)).toBeLessThan(5);
});

test("going Back to the home page's collections returns to the position they were left at", async ({ page }) => {
  await page.setViewportSize({ width: PHONE.width, height: 400 }); // short, so that the few fixture cards need scrolling
  await page.goto("/");
  await page.getByRole("link", { name: "Explore the unknown" }).click();
  const card = page.getByRole("main").getByRole("link", { name: "Evidence Fixture Collection" });
  await card.scrollIntoViewIfNeeded();
  const left = await page.evaluate(() => window.scrollY);
  const heading = page.getByRole("heading", { level: 2, name: "Premise" });
  await expect(heading).not.toBeInViewport(); // or this test proves nothing

  await card.click();
  await expect(page.getByRole("heading", { level: 1, name: "Evidence Fixture Collection" })).toBeFocused();
  await page.goBack();
  await expect(heading).toBeFocused();
  await expect(card).toBeInViewport();
  expect(Math.abs(await page.evaluate(() => window.scrollY) - left)).toBeLessThan(5);
});

test("every suggestion can be seen when reached by keyboard, and the rest are one link away", async ({ page }) => {
  await page.goto("/");
  await page.getByRole("navigation", { name: "Primary" }).getByRole("button", { name: "Search" }).click();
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

for (const [device, viewport] of Object.entries({ "narrow phone": { width: 320, height: 640 }, phone: PHONE, tablet: TABLET })) {
  test(`on a ${device} no page scrolls sideways and the search box is wide enough to use`, async ({ page }) => {
    await page.setViewportSize(viewport);
    for (const [path, heading] of [
      ["/", "Worlds beyond our own."], ["/explore", "Explore the universe."],
      ["/explore?q=evidence+fixture", "Explore the universe."], ["/explore?category=e2e-synthetic-collection", "Synthetic E2E Collection"],
      ["/topic/e2e-synthetic-world", "Synthetic E2E World"], ["/no-such-page", "Page not found"],
    ] as const) {
      await page.goto(path);
      await expect(page.getByRole("heading", { level: 1, name: heading })).toBeVisible();
      await expect(page.getByRole("main").getByRole("status")).toHaveCount(0); // loaded, not a skeleton
      expect(await overflow(page), `${path} at ${viewport.width} px`).toBeLessThanOrEqual(0);
    }
    await page.getByRole("navigation", { name: "Primary" }).getByRole("button", { name: "Search" }).click();
    const box = await page.getByRole("combobox", { name: "Search topics" }).boundingBox();
    expect(box!.width).toBeGreaterThan(viewport.width * 0.7);
    expect(box!.height).toBeGreaterThanOrEqual(44);
    expect(await overflow(page), `the open search panel at ${viewport.width} px`).toBeLessThanOrEqual(0);
  });
}

// The figure is sized by the window's height and the title by its width, so the wide and short windows matter.
test("the home page's astronaut never stands behind the text or the buttons", async ({ page }) => {
  await page.goto("/");
  await page.evaluate(() => document.fonts.ready);
  for (const [width, height] of [[1920, 1080], [1440, 900], [1366, 768], [1280, 720], [1100, 700], [900, 700], [768, 640], [375, 740], [320, 640]] as const) {
    await page.setViewportSize({ width, height });
    const covered = await page.evaluate(() => {
      const hero = document.querySelector("section[aria-labelledby=home-title]")!;
      const parts = [...hero.querySelectorAll("svg[viewBox='0 0 200 380'] :is(path, rect, circle)")].map(part => part.getBoundingClientRect());
      return [...hero.querySelectorAll("h1, h1 ~ div a, p:not(.plate-tag)")].filter(element => {
        const text = document.createRange();
        text.selectNodeContents(element); // the lines themselves, not the block around them
        return [...text.getClientRects()].some(line => parts.some(part =>
          line.left < part.right && part.left < line.right && line.top < part.bottom && part.top < line.bottom));
      }).map(element => element.textContent);
    });
    expect(covered, `at ${width} × ${height}`).toEqual([]);
  }
});
