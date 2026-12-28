import type { Locator, Page, Response } from "@playwright/test";
import { expect, test } from "./same-origin";

// F3.6: the topic page's Planet Viewer in a real browser, on the synthetic fixture experience (seed.setup.ts).
// The scene test needs a working WebGL 2 context: headless Chromium provides one through SwiftShader (software
// rendering) with no GPU and no launch flag. Checked on Windows and in Playwright's Ubuntu 24.04 image.
//
// The caption's image class is not asserted. The launcher hardcodes "Scientific visualization" next to an
// "Illustrative visualization" disclaimer; that inconsistency is an M6 prerequisite, to be resolved by the
// backend's scene_class (docs/EXOVERSE_STATUS_AND_DECISIONS.md, section 6), not by this test.

const TOPIC = "/topic/e2e-synthetic-world";
const EXPERIENCE = "Synthetic E2E Planet Viewer";
// Three.js sets window.__THREE__ when it loads. The string survives minification, and in the production build
// only the scene chunk contains it.
const THREE_MARKER = "__THREE__";

/**
 * Every script the page asks for, as soon as it asks (`requested`, URLs only), and every script it loads with
 * whether its source contains Three.js (`loaded()`). The scene's dynamic import is requested during the Launch
 * click, so `requested` already shows it once the click's outcome is on screen.
 */
function watchScripts(page: Page) {
  const requested: string[] = [];
  const responses: Promise<{ url: string; three: boolean }>[] = [];
  const read = async (response: Response) =>
    ({ url: response.url(), three: (await response.text().catch(() => "")).includes(THREE_MARKER) });
  page.on("request", (request) => { if (request.resourceType() === "script") requested.push(request.url()); });
  page.on("response", (response) => {
    if (response.request().resourceType() === "script") responses.push(read(response));
  });
  return { requested, loaded: () => Promise.all(responses) };
}

const sceneScripts = (urls: string[]) => urls.filter((url) => url.includes("PlanetViewerScene") || /\/three|react-three/.test(url));

/** Console errors and uncaught exceptions, which every test here expects to stay empty. */
function watchErrors(page: Page) {
  const errors: string[] = [];
  page.on("console", (message) => { if (message.type() === "error") errors.push(message.text()); });
  page.on("pageerror", (error) => errors.push(error.message));
  return errors;
}

function watchExperienceRequests(page: Page) {
  const requests: string[] = [];
  page.on("request", (request) => {
    if (new URL(request.url()).pathname.startsWith("/api/v1/experiences/")) requests.push(request.url());
  });
  return requests;
}

/** The RGB colour at each named point of a PNG (x and y as fractions of its size), read in a blank page. */
async function pixels<Name extends string>(page: Page, png: Buffer, points: Record<Name, [x: number, y: number]>) {
  const named: Record<string, [x: number, y: number]> = points;
  const blank = await page.context().newPage();
  try {
    const colours = await blank.evaluate(async ({ src, points }) => {
      const image = new Image();
      image.src = src;
      await image.decode();
      const canvas = document.createElement("canvas");
      canvas.width = image.width;
      canvas.height = image.height;
      const context = canvas.getContext("2d")!;
      context.drawImage(image, 0, 0);
      return Object.fromEntries(Object.entries(points).map(([name, [x, y]]) =>
        [name, Array.from(context.getImageData(Math.round(x * image.width), Math.round(y * image.height), 1, 1).data.slice(0, 3))]));
    }, { src: `data:image/png;base64,${png.toString("base64")}`, points: named });
    return colours as Record<Name, number[]>;
  } finally {
    await blank.close();
  }
}

test("a visitor launches the topic's 3D view, which loads Three.js only then, turns it and closes it", async ({ page }) => {
  const errors = watchErrors(page);
  const scripts = watchScripts(page);
  const experienceRequests = watchExperienceRequests(page);

  await page.goto(TOPIC);
  const viewer = page.getByRole("region", { name: EXPERIENCE });
  const launch = viewer.getByRole("button", { name: "Launch experience" });
  await expect(launch).toBeVisible();
  await expect(viewer).toContainText("It loads only when you launch it.");

  // Before Launch: the page has loaded its scripts, none of them Three.js or the scene chunk, and the
  // experience has not been requested.
  await page.waitForLoadState("networkidle");
  const initial = await scripts.loaded();
  expect(initial.length).toBeGreaterThan(0);
  expect(initial.filter((script) => script.three).map((script) => script.url)).toEqual([]);
  expect(sceneScripts(scripts.requested)).toEqual([]);
  expect(experienceRequests).toEqual([]);

  await launch.click();
  const scene = viewer.getByRole("img", { name: `Interactive 3D view for ${EXPERIENCE}: a plain sphere with a latitude and longitude grid. Turn and zoom it with the view controls below the frame.` });
  await expect(scene).toBeVisible();
  const controls = viewer.getByRole("group", { name: "View controls" });
  await expect(controls).toBeVisible();
  await expect(viewer.getByRole("button", { name: "Close" })).toBeFocused();
  await expect(viewer.locator("figure")).toContainText("Evidence: Theoretical"); // from the API, not the frontend
  await expect(viewer.locator("figcaption")).toContainText("Illustrative visualization. Shape only; it does not show this world’s real surface, colour or atmosphere.");
  await expect(viewer.getByText("WebGL 2 isn’t available")).toHaveCount(0);
  await expect(viewer.getByRole("alert")).toHaveCount(0);

  // The scene drew into a live WebGL 2 context: the centre of the frame (the sphere) is not the background.
  // Measured on 21 December 2026: the background gradient alone differs from the edge by up to 26 per channel
  // (centre 17,27,44), the drawn sphere by about 130 (centre 90,133,151); 60 sits well between the two.
  const canvas = viewer.locator("canvas");
  expect(await canvas.evaluate((element: HTMLCanvasElement) => {
    const gl = element.getContext("webgl2"); // the scene's own context: a canvas keeps the one it was created with
    return gl !== null && !gl.isContextLost() && gl.drawingBufferWidth > 0 && gl.drawingBufferHeight > 0;
  })).toBe(true);
  const { centre, edge } = await pixels(page, await canvas.screenshot(), { centre: [0.5, 0.5], edge: [0.02, 0.5] });
  expect(Math.max(...centre.map((value, i) => Math.abs(value - edge[i]!))), `centre ${centre}, edge ${edge}`).toBeGreaterThan(60);

  // Only now: the scene chunk with Three.js, and one experience request.
  expect((await scripts.loaded()).filter((script) => script.three).length).toBeGreaterThan(0);
  expect(sceneScripts(scripts.requested).length).toBeGreaterThan(0);
  expect(experienceRequests).toHaveLength(1);

  // The view controls move the camera without an error.
  await controls.getByRole("button").first().click();
  await expect(scene).toBeVisible();

  await viewer.getByRole("button", { name: "Close" }).click();
  await expect(launch).toBeFocused();
  await expect(viewer.locator("canvas")).toHaveCount(0);
  expect(errors).toEqual([]);
});

test("without WebGL 2 the visitor gets the static illustration, and nothing of the scene loads", async ({ page }) => {
  const errors = watchErrors(page);
  const scripts = watchScripts(page);
  const experienceRequests = watchExperienceRequests(page);
  await page.addInitScript(() => {
    // As a browser without WebGL 2 answers: no "webgl2" context. Every other kind still works.
    const getContext = HTMLCanvasElement.prototype.getContext as (this: HTMLCanvasElement, ...args: unknown[]) => RenderingContext | null;
    HTMLCanvasElement.prototype.getContext = function (this: HTMLCanvasElement, ...args: unknown[]) {
      return args[0] === "webgl2" ? null : getContext.apply(this, args);
    } as typeof HTMLCanvasElement.prototype.getContext;
  });

  await page.goto(TOPIC);
  const viewer = page.getByRole("region", { name: EXPERIENCE });
  await viewer.getByRole("button", { name: "Launch experience" }).click();

  await expect(viewer.getByRole("status")).toHaveText("This browser can’t run the interactive view because WebGL 2 isn’t available. A static illustration is shown instead.");
  await expectStaticIllustration(viewer);
  expect(sceneScripts(scripts.requested)).toEqual([]);
  expect((await scripts.loaded()).filter((script) => script.three).map((script) => script.url)).toEqual([]);
  expect(experienceRequests).toEqual([]);
  expect(errors).toEqual([]);
});

test("with reduced motion preferred the visitor gets the static illustration, and nothing of the scene loads", async ({ page }) => {
  const errors = watchErrors(page);
  const scripts = watchScripts(page);
  const experienceRequests = watchExperienceRequests(page);
  await page.emulateMedia({ reducedMotion: "reduce" });

  await page.goto(TOPIC);
  const viewer = page.getByRole("region", { name: EXPERIENCE });
  await viewer.getByRole("button", { name: "Launch experience" }).click();

  await expect(viewer.getByRole("status")).toHaveText("Your device is set to reduce motion, so a static illustration is shown instead of the interactive view.");
  await expectStaticIllustration(viewer);
  expect(sceneScripts(scripts.requested)).toEqual([]);
  expect((await scripts.loaded()).filter((script) => script.three).map((script) => script.url)).toEqual([]);
  expect(experienceRequests).toEqual([]);
  expect(errors).toEqual([]);
});

/** The fallback: the same-origin illustration, loaded and shown, with the same caption as the scene's. */
async function expectStaticIllustration(viewer: Locator) {
  const illustration = viewer.getByRole("img", { name: "Illustrative outline of a generic sphere with a latitude and longitude grid" });
  await expect(illustration).toBeVisible();
  expect(await illustration.evaluate((image: HTMLImageElement) => image.complete && image.naturalWidth > 0)).toBe(true);
  await expect(viewer.locator("figcaption")).toContainText("Illustrative visualization. Shape only");
  await expect(viewer.locator("canvas")).toHaveCount(0);
}
