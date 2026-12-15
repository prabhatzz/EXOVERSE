import { expect, test } from "@playwright/test";

// M3 exit gate (one end-to-end test) and M4 slice 1: Home → Search → Topic page. Both journeys run against
// the real backend and MySQL, with the synthetic fixture from seed.setup.ts.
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

// M4 slice 2: Home → a collection card → that collection on the Explore page → Topic page.
test("a visitor goes from a homepage collection through the Explore page to a topic page", async ({ page }) => {
  await page.goto("/");
  await page.getByRole("region", { name: "Explore" }).getByRole("link", { name: "Synthetic E2E Collection" }).click();

  await expect(page).toHaveURL(/\/explore\?category=e2e-synthetic-collection$/);
  await expect(page.getByRole("heading", { level: 1, name: "Explore" })).toBeVisible();
  await expect(page.getByText("Collection: Synthetic E2E Collection")).toBeVisible();
  await expect(page).toHaveTitle("Synthetic E2E Collection — Explore — Exoverse");

  const filters = page.getByRole("navigation", { name: "Collections" });
  await expect(filters.getByRole("link", { name: "Synthetic E2E Collection" })).toHaveAttribute("aria-current", "true");
  await expect(filters.getByRole("link", { name: "Empty E2E Collection" })).toHaveCount(0); // no published topics

  const topics = page.getByRole("list", { name: "Topics" }).getByRole("listitem");
  await expect(topics).toHaveCount(1); // the draft is not listed
  await expect(topics.first()).toContainText("Evidence: Observed");
  await topics.first().getByRole("link", { name: "Synthetic E2E World" }).click();

  await expect(page).toHaveURL(/\/topic\/e2e-synthetic-world$/);
  await expect(page.getByRole("heading", { level: 1, name: "Synthetic E2E World" })).toBeVisible();
});
