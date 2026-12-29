import { expect, test } from "./same-origin";

// The trace of a failure leaves out the page snapshots here: packing those of some sixty animated pages takes
// longer than the test itself.
test.use({ trace: { mode: "retain-on-failure", snapshots: false } });

/**
 * M4 in a real browser, over the whole catalogue rather than one chosen topic: whatever the fixture holds,
 * Explore's pages together list every topic once, and every topic listed opens and names its sources.
 * The fixture is synthetic: this shows that the pages work, not that the content is ready.
 */
test("Explore's pages list every topic once, and every one opens with a source beside each value", async ({ page }) => {
  test.setTimeout(90_000); // it opens every topic, as a visitor would: from its card, and back
  await page.goto("/explore");
  const list = page.getByRole("list", { name: "Topics" });
  const links = list.getByRole("listitem").getByRole("link");
  const pagination = page.getByRole("navigation", { name: "Pagination" });
  // Read as text content: the page shows both in capitals.
  const total = Number.parseInt(await page.getByText(/^\d+ topics$/).textContent() ?? "", 10);
  const pages = Number(/of (\d+)$/.exec(await pagination.getByText(/^Page \d+ of \d+$/).textContent() ?? "")?.[1]);
  expect(pages).toBeGreaterThan(1); // or there is nothing to page through

  const opened: string[] = [];
  let values = 0;
  for (let number = 1; number <= pages; number++) {
    await expect(pagination).toContainText(`Page ${number} of ${pages}`);
    await expect(list).toHaveAttribute("aria-busy", "false"); // not the previous page, still shown while this one loads
    const onThisPage = await links.count();
    for (let index = 0; index < onThisPage; index++) {
      const name = await links.nth(index).textContent() ?? "";
      await links.nth(index).click();
      await expect(page.getByRole("heading", { level: 1, name, exact: true })).toBeVisible();
      opened.push(new URL(page.url()).pathname);
      // The page asks for its related topics separately; it is complete once they have come or there are none.
      await expect(page.getByText("Loading related topics…")).toHaveCount(0);
      await expect(page.getByRole("alert")).toHaveCount(0);
      for (const row of await page.getByRole("region", { name: "Measurements" }).locator("tbody tr").all()) {
        await expect(row.getByRole("cell").last().getByRole("link")).toHaveAttribute("href", /^https:/);
        values++;
      }
      await page.goBack();
      await expect(links).toHaveCount(onThisPage);
    }
    const next = pagination.getByRole("link", { name: "Next page" });
    if (number < pages) await next.click();
    else await expect(next).toHaveCount(0);
  }
  expect(opened).toHaveLength(total);
  expect(new Set(opened).size).toBe(total);
  expect(values).toBeGreaterThan(0); // or no value was checked
});
