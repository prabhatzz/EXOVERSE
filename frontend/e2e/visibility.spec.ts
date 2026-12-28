import type { Page } from "@playwright/test";
import { querySql } from "./db";
import { expect, test } from "./same-origin";

// M4 acceptance: no unpublished topic is reachable through the UI. The fixture (seed.setup.ts) has a DRAFT and
// a RETIRED topic in the synthetic collection, each with an alias, linked to and from World and Fixture Node
// Alpha through a VERIFIED source, so only their publication status keeps them out. Proves the rule on
// synthetic fixtures against the real backend; it says nothing about real content.

const HIDDEN = [
  { slug: "e2e-synthetic-quarantined-draft", name: "Quarantined Draft Waypoint", alias: "Veiled Draft Marker" },
  { slug: "e2e-synthetic-quarantined-retired", name: "Quarantined Retired Waypoint", alias: "Veiled Retired Marker" },
];
// Every hidden name and alias contains one of these words; no published fixture topic does.
const HIDDEN_WORDS = /Quarantined|Veiled/i;

// Whole words (FULLTEXT), exact names, exact aliases and prefixes (LIKE): every way search can match.
const SEARCH_TERMS = ["quarantined waypoint", ...HIDDEN.flatMap(topic => [topic.name, topic.alias]), "Quaran", "Veil"];

// Every check below passes when the hidden topics are simply absent, so first prove the fixture holds them.
// (The rows are inserted by INSERT ... SELECT and JOINs, which insert nothing, silently, if a slug changes.)
test.beforeAll(() => {
  const slugs = HIDDEN.map(topic => `'${topic.slug}'`).join(", ");
  const sorted = (rows: string[]) => [...rows].sort();
  const fixture = "the visibility fixture in seed.setup.ts";

  expect(sorted(querySql(`SELECT t.slug, t.publication_status, c.slug FROM topic t JOIN category c ON c.id = t.category_id
    WHERE t.slug IN (${slugs});`)), `${fixture}: the DRAFT and the RETIRED topic, in the synthetic collection`).toEqual(sorted([
    "e2e-synthetic-quarantined-draft\tDRAFT\te2e-synthetic-collection",
    "e2e-synthetic-quarantined-retired\tRETIRED\te2e-synthetic-collection",
  ]));
  expect(sorted(querySql(`SELECT t.slug, a.alias FROM topic_alias a JOIN topic t ON t.id = a.topic_id
    WHERE t.slug IN (${slugs});`)), `${fixture}: one alias for each hidden topic`)
    .toEqual(sorted(HIDDEN.map(topic => `${topic.slug}\t${topic.alias}`)));
  // A LEFT JOIN, because source_id may be NULL: a relationship without a source shows as NO SOURCE and fails,
  // like any relationship of a hidden topic beyond these four.
  expect(sorted(querySql(`SELECT a.slug, b.slug, COALESCE(s.verification_status, 'NO SOURCE') FROM topic_relationship r
    JOIN topic a ON a.id = r.source_topic_id JOIN topic b ON b.id = r.target_topic_id LEFT JOIN source s ON s.id = r.source_id
    WHERE a.slug IN (${slugs}) OR b.slug IN (${slugs});`)), `${fixture}: exactly four relationships, each with a VERIFIED source`)
    .toEqual(sorted([
      "e2e-synthetic-world\te2e-synthetic-quarantined-draft\tVERIFIED",
      "e2e-synthetic-quarantined-retired\te2e-synthetic-world\tVERIFIED",
      "e2e-fixture-node-alpha\te2e-synthetic-quarantined-retired\tVERIFIED",
      "e2e-synthetic-quarantined-draft\te2e-fixture-node-alpha\tVERIFIED",
    ]));
});

/** Waits for the top-nav search's response to exactly these terms, so the empty state shown is theirs. */
function searchResponse(page: Page, term: string) {
  return page.waitForResponse(response => {
    const url = new URL(response.url());
    return url.pathname === "/api/v1/topics/search" && url.searchParams.get("q") === term;
  });
}

test("a draft or retired topic's address shows Topic not found", async ({ page }) => {
  for (const topic of HIDDEN) {
    await page.goto(`/topic/${topic.slug}`);
    await expect(page.getByRole("heading", { level: 1, name: "Topic not found" })).toBeVisible();
    await expect(page.getByText("There’s no published topic at this address.")).toBeVisible();
    await expect(page).toHaveTitle("Topic not found — Exoverse");
    await expect(page.getByText(HIDDEN_WORDS)).toHaveCount(0);
  }
});

test("the top-nav search finds no draft or retired topic, by name, alias or prefix", async ({ page }) => {
  await page.goto("/");
  await page.getByRole("navigation", { name: "Primary" }).getByRole("button", { name: "Search" }).click();
  const box = page.getByRole("combobox", { name: "Search topics" });
  const options = page.getByRole("listbox", { name: "Topic suggestions" }).getByRole("option");
  for (const term of SEARCH_TERMS) {
    const response = searchResponse(page, term);
    await box.fill(term);
    await response;
    await expect(page.getByText("No matching topics found.")).toBeVisible();
    await expect(options).toHaveCount(0);
  }
});

test("Explore search finds no draft or retired topic, by name, alias or prefix", async ({ page }) => {
  for (const term of SEARCH_TERMS) {
    await page.goto(`/explore?q=${encodeURIComponent(term)}`);
    await expect(page.getByText(`No published topics match “${term}”.`)).toBeVisible();
    await expect(page.getByRole("list", { name: "Topics" })).toHaveCount(0);
    await expect(page.getByRole("link", { name: HIDDEN_WORDS })).toHaveCount(0);
  }
});

test("collection counts and the collection's Explore list leave out draft and retired topics", async ({ page }) => {
  // The synthetic collection holds World (published), the older draft, and the draft and retired topics here.
  await page.goto("/");
  const card = page.getByRole("region", { name: "The index" }).getByRole("listitem")
    .filter({ has: page.getByRole("link", { name: "Synthetic E2E Collection" }) });
  await expect(card).toContainText("1 published topic");

  await page.goto("/explore");
  await expect(page.getByRole("navigation", { name: "Collections" }).getByRole("link", { name: "Synthetic E2E Collection" }))
    .toHaveAccessibleName(/^Synthetic E2E Collection\s*, 1 published topic$/); // Chromium puts a space before the comma

  const topics = page.getByRole("list", { name: "Topics" }).getByRole("listitem");
  await page.goto("/explore?category=e2e-synthetic-collection");
  await expect(topics).toHaveCount(1);
  await expect(topics.first()).toContainText("Synthetic E2E World");
  await expect(page.getByText(HIDDEN_WORDS)).toHaveCount(0);

  // The draft is labelled Observed and the retired topic Hypothesis, so each label's list is checked too.
  await page.goto("/explore?category=e2e-synthetic-collection&evidence=OBSERVED");
  await expect(topics).toHaveCount(1);
  await expect(topics.first()).toContainText("Synthetic E2E World");
  await expect(page.getByText(HIDDEN_WORDS)).toHaveCount(0);
  await page.goto("/explore?category=e2e-synthetic-collection&evidence=HYPOTHESIS");
  await expect(page.getByText("No published topics in this collection are labelled Hypothesis yet.")).toBeVisible();
  await expect(page.getByText(HIDDEN_WORDS)).toHaveCount(0);
});

test("Related topics and their connections leave out draft and retired topics, in both directions", async ({ page }) => {
  // World links to the draft and the retired topic links to World: only Alpha is shown.
  await page.goto("/topic/e2e-synthetic-world");
  const related = page.getByRole("region", { name: "Related topics" });
  await expect(related.getByRole("listitem")).toHaveCount(1);
  await expect(related.getByRole("link", { name: "Fixture Node Alpha" })).toBeVisible();

  // Alpha links to the retired topic and the draft links to Alpha: only Beta is left besides World.
  await related.getByRole("button", { name: "Explore more connections of Fixture Node Alpha" }).click();
  const connections = page.getByRole("region", { name: "Connections of Fixture Node Alpha" });
  await expect(connections.getByRole("listitem")).toHaveCount(1);
  await expect(connections.getByRole("link", { name: "Fixture Node Beta" })).toBeVisible();
  await expect(page.getByText(HIDDEN_WORDS)).toHaveCount(0);

  // Alpha's own page: World (incoming) and Beta (outgoing), nothing unpublished either way.
  await page.goto("/topic/e2e-fixture-node-alpha");
  const alphaRelated = page.getByRole("region", { name: "Related topics" });
  await expect(alphaRelated.getByRole("listitem")).toHaveCount(2);
  await expect(alphaRelated.getByRole("link", { name: "Synthetic E2E World" })).toBeVisible();
  await expect(alphaRelated.getByRole("link", { name: "Fixture Node Beta" })).toBeVisible();
  await expect(page.getByText(HIDDEN_WORDS)).toHaveCount(0);
});
