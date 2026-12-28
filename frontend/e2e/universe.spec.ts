import type { Page } from "@playwright/test";
import { expect, test } from "./same-origin";

// The sky, the movement and the sound that every page shares, as only a real browser can show them: jsdom has no
// layout, no scrolling and no scroll-driven animation. Everything here uses the synthetic fixture.

const TOPIC = "/topic/e2e-synthetic-world";
const title = (page: Page) => page.getByRole("heading", { level: 1 });

/** Counts the audio contexts a page makes, from before its own code runs. */
async function countAudio(page: Page) {
  await page.addInitScript(() => {
    const Real = window.AudioContext;
    const counted = window as unknown as { audio: AudioContext[] };
    counted.audio = [];
    window.AudioContext = class extends Real {
      constructor(options?: AudioContextOptions) { super(options); counted.audio.push(this); }
    };
  });
  return () => page.evaluate(() => (window as unknown as { audio: AudioContext[] }).audio.map((context) => context.state));
}

/**
 * How much of each unfolding part shows, and whether the whole of it is inside the window. Read after a drawn
 * frame: a part that has only just been added has no place on the scroll timeline before that.
 */
const unfolding = (page: Page) => page.evaluate(async () => {
  await new Promise((done) => requestAnimationFrame(() => requestAnimationFrame(done)));
  return [...document.querySelectorAll(".unfolds > :not(.unfolds, .companion, .plate-tag)")].map((part) => {
    const box = part.getBoundingClientRect();
    return { opacity: Number(getComputedStyle(part).opacity), whole: box.top >= 0 && box.bottom <= window.innerHeight, below: box.top > window.innerHeight };
  });
});

test("one sky lies behind every page, without WebGL, and stays when the visitor goes on", async ({ page }) => {
  await page.goto("/");
  await page.locator(".sky").evaluate((sky) => { (sky as HTMLElement & { mine?: boolean }).mine = true; });
  await page.getByRole("navigation", { name: "Primary" }).getByRole("link", { name: "Explore" }).click();
  await expect(title(page)).toHaveText("Explore the universe.");
  expect(await page.locator(".sky").evaluate((sky) => (sky as HTMLElement & { mine?: boolean }).mine)).toBe(true);
  await page.goto(TOPIC);
  await expect(title(page)).toHaveText("Synthetic E2E World"); // its words are apart, and still read as one name
  await expect.poll(() => page.locator(".sky-plate").evaluate((plate: HTMLImageElement) => plate.complete && plate.naturalWidth > 0)).toBe(true);
  await expect(page.locator("canvas")).toHaveCount(0);
});

test("a word leans towards the pointer and goes back when it leaves", async ({ page }) => {
  await page.goto(TOPIC);
  const word = title(page).locator(".word").first();
  const box = (await word.boundingBox())!;
  const shift = () => word.evaluate((element) => getComputedStyle(element).translate);
  expect(await shift()).toBe("0px");
  await page.mouse.move(box.x + box.width * 0.9, box.y + box.height / 2);
  await expect.poll(async () => parseFloat(await shift())).toBeGreaterThan(2);
  await page.mouse.move(box.x + box.width * 0.1, box.y + box.height / 2);
  await expect.poll(async () => parseFloat(await shift())).toBeLessThan(-2);
  await page.mouse.move(box.x + 20, box.y + 700);
  await expect.poll(shift).toBe("0px");
});

test("the page scrolls as the wheel says, its parts unfold on the way, and none is left half shown", async ({ page }) => {
  await page.goto(TOPIC);
  await expect(page.getByRole("region", { name: "Related topics" }).getByRole("listitem").first()).toBeAttached();
  expect((await unfolding(page)).filter((part) => part.below).every((part) => part.opacity === 0)).toBe(true);

  await page.mouse.move(200, 200); // over the words, not over the planet
  await page.mouse.wheel(0, 240);
  await expect.poll(() => page.evaluate(() => Math.round(window.scrollY))).toBe(240);

  const end = await page.evaluate(() => document.documentElement.scrollHeight - window.innerHeight);
  for (let at = 240; at <= end + 120; at += 120) {
    await page.evaluate((top) => window.scrollTo({ top, behavior: "instant" }), at);
    for (const part of await unfolding(page)) if (part.whole) expect(part.opacity, `scrolled to ${at}`).toBeGreaterThan(0.99);
  }
});

test("with reduced motion preferred everything simply stands in its place", async ({ page }) => {
  await page.emulateMedia({ reducedMotion: "reduce" });
  await page.goto(TOPIC);
  await expect(page.getByRole("region", { name: "Related topics" }).getByRole("listitem").first()).toBeAttached();
  expect((await unfolding(page)).every((part) => part.opacity === 1)).toBe(true);
  await title(page).locator(".word").first().hover();
  await page.mouse.wheel(0, 300);
  await expect.poll(() => page.evaluate(() => window.scrollY)).toBe(300);
  // Light may still fade in under the pointer; nothing may move.
  const moving = await page.evaluate(() => document.getAnimations()
    .filter((each) => !(each instanceof CSSTransition) || !/opacity|color|shadow|visibility/.test(each.transitionProperty)).length);
  expect(moving).toBe(0);
  expect(await page.locator(".word, [data-depth]").evaluateAll((all) => all.every((each) => getComputedStyle(each).translate === "none"))).toBe(true);
});

test("there is no sound, nor anything that could make one, until it is asked for; it lasts the visit and no longer", async ({ page }) => {
  const audio = await countAudio(page);
  const files: string[] = [];
  page.on("request", (request) => { if (request.resourceType() === "media" || /\.(mp3|ogg|wav|m4a|opus|webm)/.test(request.url())) files.push(request.url()); });
  await page.goto(TOPIC);
  await page.getByRole("button", { name: "Enter observatory" }).click(); // a moment that has a sound of its own
  await expect(page.getByRole("button", { name: "Close" })).toBeVisible();
  expect(await audio()).toEqual([]);

  await page.getByRole("button", { name: "Sound off" }).click();
  await expect(page.getByRole("button", { name: "Sound on" })).toBeVisible();
  await expect.poll(audio).toEqual(["running"]);
  await page.getByRole("navigation", { name: "Primary" }).getByRole("link", { name: "Explore" }).click();
  await expect(title(page)).toHaveText("Explore the universe.");
  expect(await audio()).toEqual(["running"]); // the same one, on the next page

  await page.getByRole("button", { name: "Sound on" }).click();
  await expect.poll(audio).toEqual(["closed"]);
  await page.getByRole("button", { name: "Sound off" }).click();
  await page.reload();
  await expect(page.getByRole("button", { name: "Sound off" })).toBeVisible();
  expect(await audio()).toEqual([]);
  expect(files).toEqual([]); // it is made in the browser
});

test("entering in one column, the planet glides to its new place and never jumps", async ({ page }) => {
  await page.setViewportSize({ width: 768, height: 1024 });
  await page.goto(TOPIC);
  await expect(page.getByRole("button", { name: "Enter observatory" })).toBeVisible();
  await page.evaluate(() => document.fonts.ready);
  const change = page.evaluate(() => new Promise<{ box: number; picture: number }>((done) => {
    const picture = document.querySelector(".world-poster")!, box = document.querySelector(".world-disc")!;
    const centre = (element: Element) => { const { top, height } = element.getBoundingClientRect(); return top + height / 2 + window.scrollY; };
    const before = centre(box);
    // Told after the page's own observer and before the frame is painted: what is measured here is what is seen.
    new ResizeObserver(() => {
      if (Math.abs(centre(box) - before) > 1) done({ box: centre(box) - before, picture: centre(picture) - before });
    }).observe(document.querySelector(".world-stage")!);
  }));
  await page.getByRole("button", { name: "Enter observatory" }).click();
  const { box, picture } = await change;
  expect(Math.abs(box)).toBeGreaterThan(20); // its place does change here, or this test proves nothing
  expect(Math.abs(picture)).toBeLessThan(2); // but in that frame the planet is still seen where it was
  await expect.poll(() => page.evaluate(() => {
    const [one, other] = [".world-poster", ".world-disc"].map((each) => document.querySelector(each)!.getBoundingClientRect());
    return Math.round(Math.abs(one!.top + one!.height / 2 - other!.top - other!.height / 2));
  })).toBe(0); // and then it gets there
});

test("on paper everything is there: nothing waits to be scrolled to, nor has stepped back, and it is dark on white", async ({ page }) => {
  await page.goto(TOPIC);
  const parts = {
    title: title(page), description: page.locator(".world-stage p", { hasText: "A synthetic topic for the end-to-end test." }),
    breadcrumb: page.getByRole("navigation", { name: "Breadcrumb" }), evidence: page.locator(".world-stage").getByText("Observed", { exact: true }),
    impression: page.getByText("Artist’s impression.", { exact: true }),
    measurements: page.getByRole("region", { name: "Measurements" }).getByRole("table"),
    related: page.getByRole("region", { name: "Related topics" }).getByRole("listitem").first(),
  };
  await expect(parts.related).toBeAttached();
  const onPaper = async (when: string) => {
    await page.emulateMedia({ media: "print" });
    for (const [name, part] of Object.entries(parts)) {
      const shown = await part.evaluate((element) => {
        let opacity = 1;
        for (let each: Element | null = element; each; each = each.parentElement) opacity *= Number(getComputedStyle(each).opacity);
        const [r = 0, g = 0, b = 0] = getComputedStyle(element).color.match(/[\d.]+/g)!.map(Number);
        // Paper is white, also for a reader who prints the backgrounds.
        const behind: string[] = [];
        for (let each: Element | null = element; each; each = each.parentElement) for (const pseudo of [null, "::before", "::after"]) {
          const { backgroundColor, backgroundImage, content } = getComputedStyle(each, pseudo);
          if (pseudo && content === "none") continue;
          if (backgroundImage !== "none" || !["rgba(0, 0, 0, 0)", "rgb(255, 255, 255)"].includes(backgroundColor)) behind.push(`${each.className}${pseudo ?? ""}`);
        }
        return { opacity, visible: element.checkVisibility({ visibilityProperty: true }), light: Math.max(r, g, b), behind };
      });
      expect(shown.visible, `${name}, ${when}`).toBe(true);
      expect(shown.opacity, `${name}, ${when}`).toBe(1);
      expect(shown.light, `${name}, ${when}`).toBeLessThan(110);
      expect(shown.behind, `${name}, ${when}`).toEqual([]);
    }
    expect((await unfolding(page)).map((part) => part.opacity).filter((opacity) => opacity !== 1), when).toEqual([]);
    // A4 less the margins. Paper cannot scroll, so the last column, the sources, has to be on it.
    await page.setViewportSize({ width: 718, height: 1000 });
    const source = await parts.measurements.getByRole("link").first().evaluate((link) => link.closest("td")!.getBoundingClientRect().right);
    expect(source, `the sources, ${when}`).toBeLessThanOrEqual(718);
    await page.emulateMedia({ media: null });
  };
  await onPaper("as it opens");

  // Entered, in one column and close to the ground, the screen hides the most.
  await page.setViewportSize({ width: 768, height: 1024 });
  await page.getByRole("button", { name: "Enter observatory" }).click();
  await expect(page.locator(".world-stage")).toHaveAttribute("data-live", "true", { timeout: 20_000 });
  for (let i = 0; i < 4; i++) await page.keyboard.press("+");
  await expect(page.locator(".world-stage")).toHaveAttribute("data-stance", "near");
  await onPaper("entered and close");
});

/** What the visitor sees in a part of the window, as pixels: red, green, blue, one after another. */
async function pixels(page: Page, clip: { x: number; y: number; width: number; height: number }) {
  const picture = (await page.screenshot({ clip })).toString("base64");
  return page.evaluate(async (data) => {
    const image = new Image();
    image.src = `data:image/png;base64,${data}`;
    await image.decode();
    const canvas = Object.assign(document.createElement("canvas"), { width: image.width, height: image.height });
    const context = canvas.getContext("2d")!;
    context.drawImage(image, 0, 0);
    return [...context.getImageData(0, 0, image.width, image.height).data].filter((_, i) => i % 4 !== 3);
  }, picture);
}
/** What the page notes about its planet in the tests below. */
interface Watched {
  surfaces: { width: number; freed: boolean }[];
  looks: { light: number; alive: number }[];
  look: () => number;
  watch: () => void;
}
const enter = async (page: Page) => {
  await page.goto(TOPIC);
  await page.getByRole("button", { name: "Enter observatory" }).click();
  await expect(page.locator(".world-stage")).toHaveAttribute("data-live", "true", { timeout: 30_000 });
};

// The planet's surface is drawn again when the canvas passes 1200 device pixels, either way. While that goes on the
// planet has to keep the one it has. Software rendering always draws one small size, so here the browser names another
// renderer, and the ground is given less noise, which software would take minutes over. All the rest is as it is.
for (const { name, scale, from, to } of [
  { name: "the window widens", scale: 1, from: [1100, 600], to: [[1300, 600]] },
  { name: "the window narrows", scale: 1, from: [1300, 600], to: [[1100, 600]] },
  { name: "a phone is turned on its side", scale: 2, from: [390, 844], to: [[844, 390]] },
  { name: "the window changes many times in a row", scale: 1, from: [1100, 600], to: [[1300, 600], [1000, 600], [1350, 600], [1100, 500], [1300, 600]] },
]) test.describe(name, () => {
  test.use({ viewport: { width: from[0]!, height: from[1]! }, deviceScaleFactor: scale });
  test("the planet stays lit until its new surface is ready", async ({ page }) => {
    test.setTimeout(90_000);
    await page.addInitScript(() => {
      const gl = WebGL2RenderingContext.prototype, { getParameter, shaderSource, texImage2D, deleteTexture } = gl;
      const watched = window as unknown as Watched, known = new Map<unknown, Watched["surfaces"][number]>();
      watched.surfaces = [];
      watched.looks = [];
      gl.getParameter = function (key) { return key === 0x9246 ? "A graphics card" : getParameter.call(this, key) as unknown; };
      gl.shaderSource = function (shader, source) { shaderSource.call(this, shader, source.replace("l < layerCount", "l < 4").replace("i < bowlCount * 8", "i < 0")); };
      gl.texImage2D = function (this: WebGL2RenderingContext, ...all: unknown[]) {
        const texture: unknown = getParameter.call(this, this.TEXTURE_BINDING_2D), width = Number(all[3]);
        if (width >= 2048 && !known.has(texture)) { known.set(texture, { width, freed: false }); watched.surfaces.push(known.get(texture)!); }
        (texImage2D as (...all: unknown[]) => void).apply(this, all);
      } as typeof texImage2D;
      gl.deleteTexture = function (texture) { const one = known.get(texture); if (one) one.freed = true; deleteTexture.call(this, texture); };
      // A frame can then still be read after it has been shown.
      const { getContext } = HTMLCanvasElement.prototype;
      HTMLCanvasElement.prototype.getContext = function (this: HTMLCanvasElement, kind: string, options?: object) {
        return (getContext as (...all: unknown[]) => unknown).call(this, kind, kind === "webgl2" ? { ...options, preserveDrawingBuffer: true } : options);
      } as typeof getContext;
      // How light the planet is, a little to the lit side of its middle: nothing where nothing is drawn.
      const small = Object.assign(document.createElement("canvas"), { width: 8, height: 8 }).getContext("2d", { willReadFrequently: true })!;
      let place = { x: 0, y: 0 };
      watched.look = () => {
        const canvas = document.querySelector<HTMLCanvasElement>(".world-stage canvas")!, scale = window.devicePixelRatio;
        const room = canvas.parentElement!.getBoundingClientRect(), disc = document.querySelector(".world-disc")!.getBoundingClientRect();
        // The page may have its new shape a frame before the canvas has: the planet is then still where it was drawn.
        if (Math.abs(canvas.width - room.width * scale) < 2 && Math.abs(canvas.height - room.height * scale) < 2)
          place = { x: (disc.left + disc.width * 0.62 - room.left) * scale, y: (disc.top + disc.width * 0.4 - room.top) * scale };
        small.clearRect(0, 0, 8, 8);
        small.drawImage(canvas, place.x - 20, place.y - 20, 40, 40, 0, 0, 8, 8);
        return Math.round(small.getImageData(0, 0, 8, 8).data.reduce((sum, each, i) => sum + (i % 4 === 3 ? 0 : each), 0) / 192);
      };
      // After every frame that is shown, from when the test asks for it.
      const shown = new MessageChannel();
      shown.port1.onmessage = () => watched.looks.push({ light: watched.look(), alive: watched.surfaces.filter(({ freed }) => !freed).length });
      watched.watch = () => requestAnimationFrame(() => { shown.port2.postMessage(null); watched.watch(); });
    });
    await enter(page);
    // The picture has made way for the scene. A slow machine without a graphics card may show no frame for seconds first.
    await expect(page.locator(".world-poster")).toHaveCSS("opacity", "0", { timeout: 30_000 });
    const { before, first } = await page.evaluate(() => {
      const { look, surfaces, watch } = window as unknown as Watched;
      watch();
      return { before: look(), first: surfaces.length };
    });
    expect(before).toBeGreaterThan(50);

    for (const [width, height] of to) await page.setViewportSize({ width: width!, height: height! });
    // A surface is three textures. In the end there is one again, of the right size, and it is not the first.
    const size = to.at(-1)![0]! * scale >= 1200 ? 4096 : 2048;
    const left = () => page.evaluate(() => (window as unknown as Watched).surfaces.flatMap(({ width, freed }, i) => (freed ? [] : [{ width, i }])));
    await expect.poll(async () => (await left()).map(({ width, i }) => (i >= first ? width : 0)), { timeout: 60_000 }).toEqual([size, size, size]);
    const looks = await page.evaluate(() => (window as unknown as Watched).looks);
    expect(looks.filter(({ alive }) => alive > 3).length, "frames shown while a new surface was being drawn").toBeGreaterThan(5);
    const lights = looks.map(({ light }) => light);
    expect(Math.min(...lights), `lightness: ${before}, then ${lights.join(" ")}`).toBeGreaterThan(before / 2);
  });
});

test("with the text at twice its size, a phone still shows the whole header and no page scrolls sideways", async ({ page }) => {
  for (const [width, path] of [[390, "/"], [390, "/explore"], [390, TOPIC], [320, "/"], [320, "/explore"], [320, TOPIC]] as const) {
    await page.setViewportSize({ width, height: 844 });
    await page.goto(path);
    await page.addStyleTag({ content: "html { font-size: 200%; }" });
    await expect(page.locator("h1")).toBeVisible();
    for (const control of [page.getByRole("link", { name: "Explore", exact: true }).first(), page.getByRole("button", { name: "Search", exact: true }).first(), page.getByRole("button", { name: /^Sound/ })])
      await expect(control, `${path} at ${width}`).toBeInViewport({ ratio: 1 });
    expect(await page.evaluate(() => document.documentElement.scrollWidth), `${path} at ${width}`).toBeLessThanOrEqual(width);
  }
});

test("with the text at twice its size, what stands in for a page while it loads fits the narrowest phone", async ({ page }) => {
  await page.setViewportSize({ width: 320, height: 844 });
  await page.route("**/api/v1/**", () => {}); // no answer comes: the page goes on loading
  for (const path of ["/", "/explore", TOPIC]) {
    await page.goto(path);
    await page.addStyleTag({ content: "html { font-size: 200%; }" });
    const placeholders = page.locator("[class*='animate-pulse']");
    await expect(placeholders.first(), path).toBeAttached();
    expect(await page.evaluate(() => document.documentElement.scrollWidth), path).toBeLessThanOrEqual(320);
    const outside = await placeholders.locator("*").evaluateAll((parts) => parts.filter((part) => {
      const around = part.parentElement!;
      return part.getBoundingClientRect().right > around.getBoundingClientRect().right - parseFloat(getComputedStyle(around).paddingRight) + 0.5;
    }).length);
    expect(outside, `${path}: placeholders that stick out of what holds them`).toBe(0);
  }
});

test("with the text at twice its size, every word of a page's title is whole, even on the narrowest phone", async ({ page }) => {
  for (const [width, path] of [[320, "/"], [360, "/"], [390, "/"], [320, "/explore"], [320, TOPIC], [320, "/topic/trappist-1e"], [320, "/nowhere"]] as const) {
    await page.setViewportSize({ width, height: 844 });
    await page.goto(path);
    await expect(title(page)).toBeVisible();
    const words = () => title(page).evaluate((heading) => {
      const text = document.createRange(), walker = document.createTreeWalker(heading, NodeFilter.SHOW_TEXT), found: { word: string; left: number; right: number; lines: number }[] = [];
      while (walker.nextNode()) for (const word of walker.currentNode.nodeValue!.matchAll(/\S+/g)) {
        text.setStart(walker.currentNode, word.index);
        text.setEnd(walker.currentNode, word.index + word[0].length);
        const { left, right } = text.getBoundingClientRect();
        found.push({ word: word[0], left, right, lines: new Set([...text.getClientRects()].map((line) => Math.round(line.top))).size });
      }
      return { size: parseFloat(getComputedStyle(heading).fontSize), found };
    });
    const usual = await words();
    await page.addStyleTag({ content: "html { font-size: 200%; }" });
    const doubled = await words();
    // The page clips what stands past its edge, so it never scrolls sideways to show a word that is too long.
    // A title made of names may break one ("TRAPPIST-1e" has no space to break at); the home page's own may not.
    for (const { word, left, right, lines } of doubled.found) {
      expect(left, `${word} on ${path} at ${width}`).toBeGreaterThanOrEqual(0);
      expect(right, `${word} on ${path} at ${width}`).toBeLessThanOrEqual(width);
      if (path === "/") expect(lines, `${word} on ${path} at ${width}`).toBe(1);
    }
    expect(doubled.size, `${path} at ${width}: larger text still makes the title larger`).toBeGreaterThan(usual.size * 1.4);
  }
});

for (const [width, height] of [[768, 1024], [390, 844], [320, 640]] as const)
  test(`close to the ground at ${width} pixels, how to go on can still be read`, async ({ page }) => {
    test.slow();
    await page.setViewportSize({ width, height });
    await enter(page);
    const planetTop = () => page.locator(".world-disc").evaluate((element) => element.getBoundingClientRect().top + window.scrollY);
    const before = await planetTop();
    for (let i = 0; i < 6; i++) await page.keyboard.press("+");
    await expect(page.locator(".world-stage")).toHaveAttribute("data-stance", "near");
    const legend = page.locator(".world-legend");
    await legend.getByRole("button", { name: "Pause motion" }).click(); // a picture that holds still can be measured
    for (const words of [legend.locator("p"), legend.getByRole("button", { name: "Reset view" }), legend.getByRole("button", { name: "Resume motion" })]) {
      await words.scrollIntoViewIfNeeded();
      // The words with their underline, in whole pixels. Not the whole button: that is 44 pixels high to be easy to
      // press, and its last row can lie half outside the shade, where there is nothing to read.
      const { colour, place } = await words.evaluate((element) => {
        const style = getComputedStyle(element), text = document.createRange();
        text.selectNodeContents(element);
        const { left, top, right, bottom } = text.getBoundingClientRect();
        const x = Math.floor(left), y = Math.floor(top), underline = parseFloat(style.textUnderlineOffset) || 0; // "auto" where there is none
        return { colour: style.color.match(/[\d.]+/g)!.slice(0, 3).map(Number), place: { x, y, width: Math.ceil(right) - x, height: Math.ceil(bottom + underline) - y } };
      });
      await words.evaluate((element) => { for (const each of [element, ...element.querySelectorAll("*")]) (each as HTMLElement).style.cssText = "color: transparent !important; text-decoration-color: transparent !important; transition: none"; });
      const behind = await pixels(page, place);
      await words.evaluate((element) => { for (const each of [element, ...element.querySelectorAll("*")]) (each as HTMLElement).style.cssText = ""; });
      const luminance = ([r = 0, g = 0, b = 0]: number[]) => [r, g, b].map((each) => each / 255)
        .map((each) => (each <= 0.04045 ? each / 12.92 : ((each + 0.055) / 1.055) ** 2.4)).reduce((sum, each, i) => sum + each * [0.2126, 0.7152, 0.0722][i]!, 0);
      const ink = luminance(colour) + 0.05;
      let worst = Infinity;
      for (let i = 0; i < behind.length; i += 3) worst = Math.min(worst, ink / (luminance(behind.slice(i, i + 3)) + 0.05));
      expect(worst).toBeGreaterThanOrEqual(4.5); // over every pixel, the lightest ground included
    }
    expect(await planetTop()).toBeCloseTo(before, 0); // going closer moves nothing on the page
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(width);
    // The shade takes no room: without it, the planet is in the same place.
    await page.addStyleTag({ content: ".world-legend::before { display: none !important; }" });
    expect(await planetTop()).toBeCloseTo(before, 0);
  });
