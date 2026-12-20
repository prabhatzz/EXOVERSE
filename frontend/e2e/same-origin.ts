import { expect, test as base } from "@playwright/test";

/**
 * The journeys' `test`: Playwright's own, plus a check that runs with every test. The browser may load
 * only the application under test (the base URL's origin): every other request is blocked, and a test
 * that made one fails, naming it. The application must work with no external API, CDN, font or image
 * host, both in CI and in the network-disconnected demonstration (infrastructure/docker/OFFLINE_DEMO.md).
 * Links to other sites (a DOI, an arXiv record) are fine: the journeys do not follow them.
 */
export const test = base.extend<{ sameOriginOnly: void }>({
  sameOriginOnly: [
    async ({ page, baseURL }, use) => {
      const appOrigin = new URL(baseURL ?? "").origin;
      const blocked: string[] = [];
      await page.route(
        (url) => url.origin !== appOrigin,
        (route) => {
          blocked.push(route.request().url());
          return route.abort("blockedbyclient");
        },
      );
      await use();
      expect(blocked, `requests outside ${appOrigin}`).toEqual([]);
    },
    { auto: true },
  ],
});

export { expect };
