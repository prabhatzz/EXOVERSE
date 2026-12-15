import { expect, test } from "@playwright/test";

// M3 exit gate (one end-to-end test) and M4 slice 1: Home → Search → Topic page, against the real
// backend and MySQL, with the synthetic fixture from seed.setup.ts.
test("a visitor goes from the homepage through search to a topic page", async ({ page }) => {
  await page.goto("/");
  await expect(page.getByRole("heading", { level: 1, name: "Exoverse" })).toBeVisible();

  const explore = page.getByRole("region", { name: "Explore" });
  const cards = explore.getByRole("listitem");
  await expect(cards).toHaveCount(2);
  await expect(cards.nth(0)).toContainText("Synthetic E2E Collection");
  await expect(cards.nth(0)).toContainText("1 published topic"); // the draft is not counted
  await expect(cards.nth(1)).toContainText("No published topics yet");

  await page.getByRole("combobox", { name: "Search topics" }).fill("synthetic e2e");
  const options = page.getByRole("listbox", { name: "Topic suggestions" }).getByRole("option");
  await expect(options).toHaveCount(1); // the draft is not searchable
  await options.first().click();

  await expect(page).toHaveURL(/\/topic\/e2e-synthetic-world$/);
  await expect(page.getByRole("heading", { level: 1, name: "Synthetic E2E World" })).toBeVisible();
  await expect(page).toHaveTitle("Synthetic E2E World — Exoverse");
});
