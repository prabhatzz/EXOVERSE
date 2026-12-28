import { expect, test } from "./same-origin";

// M3 exit gate (one end-to-end test) and M4 slice 1: Home → Search → Topic page. Both journeys run against
// the real backend and MySQL, with the synthetic fixture from seed.setup.ts.
test("a visitor goes from the homepage through search to a topic page", async ({ page }) => {
  await page.goto("/");
  await expect(page.getByRole("heading", { level: 1, name: "Worlds beyond our own." })).toBeVisible();

  const index = page.getByRole("region", { name: "The index" });
  const cards = index.getByRole("list", { name: "Collections" }).getByRole("listitem");
  await expect(cards).toHaveCount(4);
  await expect(cards.nth(0)).toContainText("Synthetic E2E Collection");
  await expect(cards.nth(0)).toContainText("1 published topic"); // the draft is not counted
  await expect(cards.nth(1)).toContainText("No published topics yet");
  await expect(cards.nth(2)).toContainText("Synthetic E2E Connections"); // the connections journey's fixture
  await expect(cards.nth(3)).toContainText("Evidence Fixture Collection"); // the evidence filter journey's fixture
  await expect(cards.nth(3)).toContainText("24 published topics"); // the draft is not counted

  await page.getByRole("navigation", { name: "Primary" }).getByRole("button", { name: "Search" }).click();
  await page.getByRole("combobox", { name: "Search topics" }).fill("synthetic e2e");
  const options = page.getByRole("listbox", { name: "Topic suggestions" }).getByRole("option");
  await expect(options).toHaveCount(1); // the draft is not searchable
  await options.first().click();

  await expect(page).toHaveURL(/\/topic\/e2e-synthetic-world$/);
  await expect(page.getByRole("heading", { level: 1, name: "Synthetic E2E World" })).toBeVisible();
  await expect(page).toHaveTitle("Synthetic E2E World — Exoverse");
  // As written, not in capitals: TRAPPIST-1e is a planet, and a capital letter would name a companion star.
  await expect(page.getByRole("navigation", { name: "Breadcrumb" })).toContainText("Synthetic E2E World", { useInnerText: true });
  // The topic opens on an imagined planet, which says that it is one.
  await expect(page.getByText("Artist’s impression.")).toBeVisible();
});

// M4 slice 2: Home → a collection card → that collection on the Explore page → Topic page.
test("a visitor goes from a homepage collection through the Explore page to a topic page", async ({ page }) => {
  await page.goto("/");
  await page.getByRole("region", { name: "The index" }).getByRole("link", { name: "Synthetic E2E Collection" }).click();

  await expect(page).toHaveURL(/\/explore\?category=e2e-synthetic-collection$/);
  await expect(page.getByRole("heading", { level: 1, name: "Synthetic E2E Collection" })).toBeVisible();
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

// M4 slice: Topic A → its related Topic B → B's own connections → Topic C, one level per click.
// Proves the UI journey on synthetic fixtures; it says nothing about real published relationships.
test("a visitor explores a related topic's own connections and continues to one of them", async ({ page }) => {
  await page.goto("/topic/e2e-synthetic-world");
  const related = page.getByRole("region", { name: "Related topics" });
  await expect(related.getByRole("link", { name: "Fixture Node Alpha" })).toBeVisible();
  await expect(related.getByText("Synthetic link to")).toBeVisible();
  await expect(related.getByRole("link", { name: "Synthetic E2E source" })).toHaveAttribute("href", "https://example.invalid/e2e-source");

  const toggle = related.getByRole("button", { name: "Explore more connections of Fixture Node Alpha" });
  await expect(toggle).toHaveAttribute("aria-expanded", "false");
  await toggle.focus();
  await page.keyboard.press("Enter");
  await expect(toggle).toHaveAttribute("aria-expanded", "true");

  const connections = page.getByRole("region", { name: "Connections of Fixture Node Alpha" });
  const items = connections.getByRole("listitem");
  await expect(items).toHaveCount(1); // the topic being viewed and the draft are both left out
  await expect(items.first()).toContainText("Synthetic link to");
  await expect(items.first()).toContainText("Synthetic relationship for the end-to-end test.");
  await expect(items.first()).toContainText("Synthetic source for the end-to-end test");
  await expect(connections.getByRole("link", { name: "Synthetic E2E World" })).toHaveCount(0);
  await expect(connections.getByText("Synthetic E2E Draft")).toHaveCount(0);

  await connections.getByRole("link", { name: "Fixture Node Beta" }).click();
  await expect(page).toHaveURL(/\/topic\/e2e-fixture-node-beta$/);
  await expect(page.getByRole("heading", { level: 1, name: "Fixture Node Beta" })).toBeVisible();
});

// M4 slice 3: Explore → an evidence label → a collection with it → the second page → reload. Proves the
// filter, its URL state and its pagination on synthetic fixtures; it says nothing about real content.
test("a visitor filters Explore by evidence label and collection, pages through and reloads", async ({ page }) => {
  await page.goto("/explore");
  const evidence = page.getByRole("navigation", { name: "Evidence" });
  const collections = page.getByRole("navigation", { name: "Collections" });
  const topics = page.getByRole("list", { name: "Topics" }).getByRole("listitem");
  const pagination = page.getByRole("navigation", { name: "Pagination" });
  await expect(evidence.getByRole("link", { name: "Any evidence" })).toHaveAttribute("aria-current", "true");

  // Evidence alone: 22 hypotheses in the evidence collection plus the outlier elsewhere, no draft.
  await evidence.getByRole("link", { name: "Hypothesis" }).click();
  await expect(page).toHaveURL(/\/explore\?evidence=HYPOTHESIS$/);
  await expect(evidence.getByRole("link", { name: "Hypothesis" })).toHaveAttribute("aria-current", "true");
  await expect(topics).toHaveCount(20);
  await expect(topics.filter({ hasNotText: "Evidence: Hypothesis" })).toHaveCount(0);
  await expect(pagination).toContainText("Page 1 of 2");
  await pagination.getByRole("link", { name: "Next page" }).click();
  await expect(page).toHaveURL(/\/explore\?evidence=HYPOTHESIS&page=2$/);
  await expect(topics).toHaveCount(3);
  await expect(topics.nth(2)).toContainText("Evidence Fixture Outlier");

  // With the collection: the page resets and the outlier from another collection drops out.
  await collections.getByRole("link", { name: "Evidence Fixture Collection" }).click();
  await expect(page).toHaveURL(/\/explore\?category=e2e-evidence-collection&evidence=HYPOTHESIS$/);
  await expect(page.getByRole("heading", { level: 1, name: "Evidence Fixture Collection" })).toBeVisible();
  await expect(page.getByText("Evidence: Hypothesis", { exact: true }).first()).toBeVisible();
  await expect(topics).toHaveCount(20);
  await expect(topics.filter({ hasNotText: "Evidence: Hypothesis" })).toHaveCount(0);
  await expect(topics.first()).toContainText("Evidence Fixture H01"); // the H00 draft is not listed
  await expect(pagination).toContainText("Page 1 of 2");
  await pagination.getByRole("link", { name: "Next page" }).click();
  await expect(page).toHaveURL(/\/explore\?category=e2e-evidence-collection&evidence=HYPOTHESIS&page=2$/);
  await expect(topics).toHaveCount(2);
  await expect(topics.nth(0)).toContainText("Evidence Fixture H21");
  await expect(topics.nth(1)).toContainText("Evidence Fixture H22");

  // A reload keeps every part of the state.
  await page.reload();
  await expect(page).toHaveURL(/\/explore\?category=e2e-evidence-collection&evidence=HYPOTHESIS&page=2$/);
  await expect(topics).toHaveCount(2);
  await expect(pagination).toContainText("Page 2 of 2");
  await expect(evidence.getByRole("link", { name: "Hypothesis" })).toHaveAttribute("aria-current", "true");
  await expect(collections.getByRole("link", { name: "Evidence Fixture Collection" })).toHaveAttribute("aria-current", "true");

  // Another label starts again from the first page; clearing the label keeps the collection.
  await evidence.getByRole("link", { name: "Speculative" }).click();
  await expect(page).toHaveURL(/\/explore\?category=e2e-evidence-collection&evidence=SPECULATIVE$/);
  await expect(topics).toHaveCount(2);
  await expect(topics.filter({ hasNotText: "Evidence: Speculative" })).toHaveCount(0);
  await expect(pagination).toHaveCount(0);
  await evidence.getByRole("link", { name: "Any evidence" }).click();
  await expect(page).toHaveURL(/\/explore\?category=e2e-evidence-collection$/);
  await expect(pagination).toContainText("Page 1 of 2"); // 24 published topics
});

// M4: search on the Explore page, from a filtered list: the terms go in the URL, the filters are off while
// they are shown, the results page through, and Back and Forward move between the list and the search.
// Proves the journey on synthetic fixtures; it says nothing about real content or search quality.
test("a visitor searches from a filtered Explore page, pages through, goes Back and Forward and clears the search", async ({ page }) => {
  await page.goto("/explore?category=e2e-evidence-collection&evidence=HYPOTHESIS");
  const collections = page.getByRole("navigation", { name: "Collections" });
  const evidence = page.getByRole("navigation", { name: "Evidence" });
  const topics = page.getByRole("list", { name: "Topics" }).getByRole("listitem");
  const pagination = page.getByRole("navigation", { name: "Pagination" });
  const box = page.getByRole("searchbox", { name: "Search all topics" });
  await expect(topics).toHaveCount(20);

  // The fixture's 25 published "Evidence Fixture" topics, plus the two connection fixtures, whose
  // descriptions also say "fixture". Drafts are never found.
  await box.fill("evidence fixture");
  await box.press("Enter");
  await expect(page).toHaveURL(/\/explore\?q=evidence\+fixture$/);
  await expect(page.getByText("Search: “evidence fixture”")).toBeVisible();
  await expect(topics).toHaveCount(20);
  await expect(pagination).toContainText("Page 1 of 2");
  for (const link of await collections.getByRole("link").all()) await expect(link).toHaveAttribute("aria-disabled", "true");
  for (const link of await evidence.getByRole("link").all()) await expect(link).toHaveAttribute("aria-disabled", "true");
  await pagination.getByRole("link", { name: "Next page" }).click();
  await expect(page).toHaveURL(/\/explore\?q=evidence\+fixture&page=2$/);
  await expect(topics).toHaveCount(7);
  await expect(topics.filter({ hasText: "Draft" })).toHaveCount(0);

  // Back to the first page of results, then to the filtered list; Forward to the search again.
  await page.goBack();
  await expect(page).toHaveURL(/\/explore\?q=evidence\+fixture$/);
  await expect(topics).toHaveCount(20);
  await page.goBack();
  await expect(page).toHaveURL(/\/explore\?category=e2e-evidence-collection&evidence=HYPOTHESIS$/);
  await expect(box).toHaveValue("");
  await expect(evidence.getByRole("link", { name: "Hypothesis" })).toHaveAttribute("aria-current", "true");
  await expect(topics.filter({ hasNotText: "Evidence: Hypothesis" })).toHaveCount(0);
  await page.goForward();
  await expect(page).toHaveURL(/\/explore\?q=evidence\+fixture$/);
  await expect(box).toHaveValue("evidence fixture");

  await box.fill("qqqzz");
  await box.press("Enter");
  await expect(page.getByText("No published topics match “qqqzz”.")).toBeVisible();

  await page.getByRole("link", { name: "Clear search" }).click();
  await expect(page).toHaveURL(/\/explore$/);
  // Nothing is chosen, so the page opens with a plate for every collection and has no filter row.
  await expect(collections.getByRole("listitem")).toHaveCount(4);
  await expect(collections.getByRole("link", { name: "All", exact: true })).toHaveCount(0);
  await expect(evidence.getByRole("link", { name: "Any evidence" })).toHaveAttribute("aria-current", "true");
  await expect(box).toHaveValue("");
});
