import type { Page, Response } from "@playwright/test";
import { expect, test } from "./same-origin";

// The topic page's planet in a real browser, on the synthetic fixture experience (seed.setup.ts).
// The scene test needs a working WebGL 2 context: headless Chromium provides one through SwiftShader (software
// rendering) with no GPU and no launch flag. Checked on Windows and in Playwright's Ubuntu 24.04 image.

const TOPIC = "/topic/e2e-synthetic-world";
const EXPERIENCE = "Synthetic E2E Planet Viewer";
// Three.js sets window.__THREE__ when it loads. The string survives minification, and in the production build
// only the scene chunk contains it.
const THREE_MARKER = "__THREE__";

/**
 * Every script the page asks for, as soon as it asks (`requested`, URLs only), and every script it loads with
 * whether its source contains Three.js (`loaded()`). The scene's dynamic import is requested during the click that
 * enters, so `requested` already shows it once the click's outcome is on screen.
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

function watchExperienceRequests(page: Page, event: "request" | "requestfinished" = "request") {
  const requests: string[] = [];
  page.on(event as "request", (request) => {
    if (new URL(request.url()).pathname.startsWith("/api/v1/experiences/")) requests.push(request.url());
  });
  return requests;
}

/** The brightest channel at each named point of a PNG (x and y in its own pixels), read in a blank page. */
async function brightness<Name extends string>(page: Page, png: Buffer, points: Record<Name, [x: number, y: number]>) {
  const named: Record<string, [x: number, y: number]> = points;
  const blank = await page.context().newPage();
  try {
    return await blank.evaluate(async ({ src, points }) => {
      const image = new Image();
      image.src = src;
      await image.decode();
      const canvas = document.createElement("canvas");
      canvas.width = image.width;
      canvas.height = image.height;
      const context = canvas.getContext("2d")!;
      context.drawImage(image, 0, 0);
      return Object.fromEntries(Object.entries(points).map(([name, [x, y]]) => {
        // The mean of a small patch, so that one star or one dark crater does not decide it.
        const { data } = context.getImageData(Math.round(x) - 8, Math.round(y) - 8, 16, 16);
        let sum = 0;
        for (let i = 0; i < data.length; i += 4) sum += Math.max(data[i]!, data[i + 1]!, data[i + 2]!);
        return [name, sum / (data.length / 4)];
      }));
    }, { src: `data:image/png;base64,${png.toString("base64")}`, points: named }) as Record<Name, number>;
  } finally {
    await blank.close();
  }
}

const planet = (page: Page) => page.getByRole("application", { name: `3D view of ${EXPERIENCE}` });
const stage = (page: Page) => page.locator(".world-stage");

test("a visitor enters the topic's planet, which loads Three.js only then, moves it by hand and by key, and leaves", async ({ page }) => {
  const errors = watchErrors(page);
  const scripts = watchScripts(page);
  const experienceRequests = watchExperienceRequests(page);
  const experienceAnswers = watchExperienceRequests(page, "requestfinished");

  await page.goto(TOPIC);
  const enter = page.getByRole("region", { name: EXPERIENCE }).getByRole("button", { name: "Enter observatory" });
  await expect(enter).toBeVisible();
  // The planet is part of the page's opening, behind its title, and labelled for what it is.
  await expect(stage(page).getByRole("heading", { level: 1 })).toBeVisible();
  await expectPoster(page);
  await expect(stage(page)).toContainText("Artist’s impression. The surface is invented");

  // Before entering: the page has loaded its scripts, none of them Three.js or the scene chunk, and the
  // experience has not been requested.
  await page.waitForLoadState("networkidle");
  const initial = await scripts.loaded();
  expect(initial.length).toBeGreaterThan(0);
  expect(initial.filter((script) => script.three).map((script) => script.url)).toEqual([]);
  expect(sceneScripts(scripts.requested)).toEqual([]);
  expect(experienceRequests).toEqual([]);

  await enter.click();
  await expect(planet(page)).toBeFocused();
  await expect(page).toHaveURL(/\?view=observatory$/);
  await expect(stage(page)).toHaveAttribute("data-live", "true", { timeout: 20_000 }); // software rendering draws the surface slowly
  await expect(stage(page)).toContainText("Evidence for this view: Theoretical"); // from the API, not the frontend
  await expect(page.getByRole("alert")).toHaveCount(0);

  // The scene drew into a live WebGL 2 context: the planet's lit side is far brighter than the sky beside it.
  const canvas = page.locator("canvas");
  expect(await canvas.evaluate((element: HTMLCanvasElement) => {
    const gl = element.getContext("webgl2"); // the scene's own context: a canvas keeps the one it was created with
    return gl !== null && !gl.isContextLost() && gl.drawingBufferWidth > 0 && gl.drawingBufferHeight > 0;
  })).toBe(true);
  const disc = (await page.locator(".world-disc").boundingBox())!;
  const at = (x: number, y: number): [number, number] => [disc.x + x * disc.width, disc.y + y * disc.height];
  const light = await brightness(page, await page.screenshot(), { ground: at(0.72, 0.4), sky: at(0.8, -0.05) });
  expect(light.ground, JSON.stringify(light)).toBeGreaterThan(light.sky + 40);

  // Only now: the scene chunk with Three.js, and one experience request.
  expect((await scripts.loaded()).filter((script) => script.three).length).toBeGreaterThan(0);
  expect(sceneScripts(scripts.requested).length).toBeGreaterThan(0);
  // Answers, not requests: in development React mounts everything twice, and the first mount's request is cancelled.
  expect(experienceAnswers).toHaveLength(1);

  // No buttons turn or zoom the planet. It is moved directly, and Reset view appears only then.
  await expect(stage(page).getByRole("button")).toHaveText(["Close", "Pause motion"]);
  await page.mouse.move(...at(0.5, 0.5));
  await page.mouse.down();
  await page.mouse.move(...at(0.7, 0.5), { steps: 4 });
  await page.mouse.up();
  await expect(stage(page)).toHaveAttribute("data-stance", "turned");
  await page.getByRole("button", { name: "Reset view" }).click();
  await expect(stage(page)).toHaveAttribute("data-stance", "home");
  await expect(planet(page)).toBeFocused();
  await page.keyboard.press("ArrowLeft");
  await expect(stage(page)).toHaveAttribute("data-stance", "turned");
  await page.keyboard.press("+");
  await expect(stage(page)).toHaveAttribute("data-stance", "near");

  await page.keyboard.press("Escape");
  await expect(enter).toBeFocused();
  await expect(page).toHaveURL(new RegExp(`${TOPIC}$`));
  await expect(page.locator("canvas")).toHaveCount(0);
  await expectPoster(page);
  expect(errors).toEqual([]);
});

test("the entered planet has its own address: a refresh keeps it and Back leaves it", async ({ page }) => {
  await page.goto(TOPIC);
  await page.getByRole("button", { name: "Enter observatory" }).click();
  await expect(page.locator("canvas")).toHaveCount(1);
  await page.reload();
  await expect(planet(page)).toBeVisible();
  await expect(page.locator("canvas")).toHaveCount(1);
  await page.goBack();
  await expect(page.getByRole("button", { name: "Enter observatory" })).toBeVisible();
  await expect(page.locator("canvas")).toHaveCount(0);
});

for (const { name, arrange, message } of [{
  name: "without WebGL 2",
  message: "This browser can’t move the planet because WebGL 2 isn’t available, so it stays still.",
  arrange: (page: Page) => page.addInitScript(() => {
    // As a browser without WebGL 2 answers: no "webgl2" context. Every other kind still works.
    const getContext = HTMLCanvasElement.prototype.getContext as (this: HTMLCanvasElement, ...args: unknown[]) => RenderingContext | null;
    HTMLCanvasElement.prototype.getContext = function (this: HTMLCanvasElement, ...args: unknown[]) {
      return args[0] === "webgl2" ? null : getContext.apply(this, args);
    } as typeof HTMLCanvasElement.prototype.getContext;
  }),
}, {
  name: "with reduced motion preferred",
  message: "Your device is set to reduce motion, so the planet stays still.",
  arrange: (page: Page) => page.emulateMedia({ reducedMotion: "reduce" }),
}]) test(`${name} the visitor keeps the still planet, and nothing of the scene loads`, async ({ page }) => {
  const errors = watchErrors(page);
  const scripts = watchScripts(page);
  const experienceRequests = watchExperienceRequests(page);
  await arrange(page);

  await page.goto(TOPIC);
  await page.getByRole("button", { name: "Enter observatory" }).click();

  await expect(stage(page).getByRole("status")).toHaveText(message);
  await expectPoster(page);
  await expect(page.locator("canvas")).toHaveCount(0);
  expect(sceneScripts(scripts.requested)).toEqual([]);
  expect((await scripts.loaded()).filter((script) => script.three).map((script) => script.url)).toEqual([]);
  expect(experienceRequests).toEqual([]);
  expect(errors).toEqual([]);
});

/** The still planet: the application's own picture, loaded and shown. */
async function expectPoster(page: Page) {
  const poster = page.getByRole("img", { name: /^An imagined rocky world/ });
  await expect(poster).toBeVisible();
  await expect(poster).toHaveCSS("opacity", "1");
  expect(await poster.evaluate((image: HTMLImageElement) => image.complete && image.naturalWidth > 0)).toBe(true);
}

test("a real world, TRAPPIST-1e, never gets the invented planet: a still drawing says that it is not a picture of it", async ({ page }) => {
  const errors = watchErrors(page);
  const scripts = watchScripts(page);
  const experienceRequests = watchExperienceRequests(page);
  const pictures: string[] = [];
  // Scripts aside: the development server also sends each picture's address, as a small script with its name.
  page.on("request", (request) => { if (request.resourceType() !== "script" && request.url().includes("imagined-world")) pictures.push(request.url()); });

  for (const path of ["/topic/trappist-1e", "/topic/trappist-1e?view=observatory"]) {
    const answer = page.waitForResponse((response) => new URL(response.url()).pathname === "/api/v1/topics/trappist-1e");
    await page.goto(path);
    // The topic does have a planet viewer. What keeps the invented planet away is that it is not marked synthetic.
    expect(await (await answer).json()).toMatchObject({ experience: { experienceType: "PLANET_VIEWER" } });
    await expect(page.getByRole("heading", { level: 1, name: "TRAPPIST-1e" })).toBeVisible();
    await expect(page.getByText("Illustration · Not a picture of TRAPPIST-1e")).toBeVisible();
    await page.waitForLoadState("networkidle");
    await expect(page.locator(".world-stage, .world-poster, canvas")).toHaveCount(0);
    await expect(page.getByRole("button", { name: "Enter observatory" })).toHaveCount(0);
  }
  expect(pictures).toEqual([]);
  expect(experienceRequests).toEqual([]);
  expect(sceneScripts(scripts.requested)).toEqual([]);
  expect((await scripts.loaded()).filter((script) => script.three).map((script) => script.url)).toEqual([]);
  expect(errors).toEqual([]);
});

test("the measurements beside the planet stay clear of the arc they stand on", async ({ page }) => {
  for (const width of [1024, 1440, 1920]) {
    await page.setViewportSize({ width, height: 900 });
    await page.goto(TOPIC);
    await expect(page.locator(".world-facts dt")).toHaveCount(2);
    // The arc's radius is 0.565 of the planet's box (TopicHero.tsx): every line of text must lie outside it.
    const gap = await page.locator(".world-facts").evaluate((facts) => {
      const box = facts.getBoundingClientRect();
      const [x, y] = [box.x + box.width / 2, box.y + box.height / 2];
      const text = document.createRange();
      const lines = [...facts.querySelectorAll("dt, dd > span")].flatMap((element) => {
        text.selectNodeContents(element);
        return [...text.getClientRects()].filter((line) => line.width > 1);
      });
      return Math.min(...lines.map((line) => Math.hypot(line.left - x, Math.max(0, line.top - y, y - line.bottom)))) - box.width * 0.565;
    });
    expect(gap, `at ${width}px`).toBeGreaterThan(8);
  }
});

test("entering never waits for a graphics program: each is used only after the browser has said that it is ready", async ({ page }) => {
  // Using a program before then stops the page until it is done. On a real graphics chip that was a freeze of
  // almost two seconds on the first visit; scripts/measure-entry.mjs measures it there. Software rendering has no
  // KHR_parallel_shader_compile, so this stands in for it: a program is not ready when first asked about.
  await page.addInitScript(() => {
    const seen = window as unknown as { waited: string[]; programs: number };
    Object.assign(seen, { waited: [], programs: 0 });
    const COMPLETION_STATUS = 0x91b1, gl = WebGL2RenderingContext.prototype;
    const { getProgramParameter, linkProgram } = gl, asked = new WeakSet<WebGLProgram>(), ready = new WeakSet<WebGLProgram>();
    const getExtension = gl.getExtension as (this: WebGL2RenderingContext, name: string) => unknown;
    gl.getExtension = function (this: WebGL2RenderingContext, name: string) {
      return name === "KHR_parallel_shader_compile" ? { COMPLETION_STATUS_KHR: COMPLETION_STATUS } : getExtension.call(this, name);
    } as typeof gl.getExtension;
    gl.getProgramParameter = function (program, name) {
      if (name !== COMPLETION_STATUS) return getProgramParameter.call(this, program, name) as unknown;
      if (asked.has(program)) ready.add(program);
      asked.add(program);
      return ready.has(program);
    };
    gl.linkProgram = function (program) { seen.programs++; linkProgram.call(this, program); };
    for (const name of ["useProgram", "getProgramInfoLog", "getUniformLocation"] as const) {
      const real = gl[name] as (this: WebGL2RenderingContext, ...args: unknown[]) => unknown;
      gl[name] = function (this: WebGL2RenderingContext, program: WebGLProgram | null, ...rest: unknown[]) {
        if (program && !ready.has(program)) seen.waited.push(name);
        return real.call(this, program, ...rest);
      } as never;
    }
  });
  await page.goto(TOPIC);
  await page.getByRole("button", { name: "Enter observatory" }).click();
  await expect(stage(page)).toHaveAttribute("data-live", "true", { timeout: 20_000 });
  const { waited, programs } = await page.evaluate(() => {
    const seen = window as unknown as { waited: string[]; programs: number };
    return { waited: seen.waited, programs: seen.programs };
  });
  expect(programs).toBeGreaterThan(3);
  expect(waited).toEqual([]);
});

for (const [width, height] of [[1920, 1080], [1440, 900], [768, 1024], [390, 844], [320, 640]] as const) {
  test(`at ${width}px the planet's sky goes on behind the header, and the header stays usable over it`, async ({ page }) => {
    await page.setViewportSize({ width, height });
    await page.goto(TOPIC);
    await page.getByRole("button", { name: "Enter observatory" }).click();
    await expect(page.locator("canvas")).toBeAttached();
    await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
    const top = (selector: string) => page.locator(selector).evaluate((element) => Math.round(element.getBoundingClientRect().top + window.scrollY));
    expect(await top("canvas")).toBeLessThanOrEqual(0); // no edge below the header to be cut off at
    expect(await top("h1")).toBeGreaterThanOrEqual(76); // but the words stay below it
    // Nothing of the stage takes the clicks meant for the header.
    for (const link of await page.getByRole("navigation", { name: "Primary" }).locator("a, button").all()) await link.click({ trial: true });
    expect(await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth)).toBe(0);
  });
}

test("close to the ground, the words that have stepped back cannot take the focus, and they return with the view", async ({ page }) => {
  await page.goto(TOPIC);
  await page.getByRole("button", { name: "Enter observatory" }).click();
  await expect(stage(page)).toHaveAttribute("data-live", "true", { timeout: 20_000 });
  const crumb = page.getByRole("navigation", { name: "Breadcrumb" }).getByRole("link", { name: "Explore" });
  const takesFocus = () => page.locator(".world-aside a").first().evaluate((link: HTMLElement) => { link.focus(); return document.activeElement === link; });
  expect(await takesFocus()).toBe(true);

  await planet(page).focus();
  for (let i = 0; i < 4; i++) await page.keyboard.press("+");
  await expect(stage(page)).toHaveAttribute("data-stance", "near");
  await expect(crumb).toBeHidden();
  expect(await takesFocus()).toBe(false);
  await page.getByRole("button", { name: "Sound off" }).focus(); // the last stop in the header
  await page.keyboard.press("Tab");
  await expect(planet(page).or(page.getByRole("button", { name: "Close" })).and(page.locator(":focus"))).toHaveCount(1);

  await planet(page).focus();
  await page.keyboard.press("r");
  await expect(crumb).toBeVisible();
  expect(await takesFocus()).toBe(true);
});

// A key held down repeats, and on a slow device the page changes only some time after it was asked to.
for (const slower of [1, 6]) test(`one press or many, held or double, take one step in and one step out (processor ${slower}x slower)`, async ({ page }) => {
  // Four entries on a processor slowed on purpose take 31 to 33 seconds of work (24 December 2026), over the usual 30.
  test.slow(slower > 1, "the slowed processor needs more than the usual limit");
  const slow = async (rate: number) => {
    const session = await page.context().newCDPSession(page);
    await session.send("Emulation.setCPUThrottlingRate", { rate });
  };
  const hold = async (key: string) => { for (let i = 0; i < 6; i++) await page.keyboard.down(key); await page.keyboard.up(key); };
  const enter = page.getByRole("button", { name: "Enter observatory" }), close = page.getByRole("button", { name: "Close", exact: true });
  await page.goto("/explore");
  await page.goto(TOPIC);
  const steps = () => page.evaluate(() => window.history.length);
  const before = await steps();

  for (const [name, leave] of Object.entries({
    "Enter held": async () => { await close.focus(); await hold("Enter"); },
    "Enter twice": async () => { await close.focus(); await page.keyboard.press("Enter"); await page.keyboard.press("Enter"); },
    "Escape held": async () => { await planet(page).focus(); await hold("Escape"); },
    "double click": () => close.dblclick(),
  })) {
    await slow(1);
    await enter.focus();
    await slow(slower);
    await hold("Enter"); // in
    await expect(close, name).toBeVisible();
    expect(await steps(), name).toBe(before + 1); // one step, however long the key was held
    await expect(stage(page)).toHaveAttribute("data-live", "true", { timeout: 25_000 });
    await leave();
    await expect(enter, name).toBeVisible();
    await page.waitForTimeout(700); // time for a step too many to show
    await expect(page, name).toHaveURL(new RegExp(`${TOPIC}$`));
    await expect(enter, name).toBeFocused();
  }
});
