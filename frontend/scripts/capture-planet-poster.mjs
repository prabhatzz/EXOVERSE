// Takes the planet's poster from the planet's own scene, so that the picture and the 3D view are the same.
// Run it after changing the surface, the light or the opening view:
//
//   npm run dev                                 (in one terminal)
//   node scripts/capture-planet-poster.mjs      (in another; an argument replaces http://localhost:5173)
//
// It opens the development-only demo page, leaves out the stars (the page draws its own) and the opening
// camera move, and saves the planet on a transparent background, twice as wide as the planet itself.
import { writeFile } from "node:fs/promises";
import { chromium } from "@playwright/test";

const base = process.argv[2] ?? "http://localhost:5173";
const assets = new URL("../src/features/experience/assets/", import.meta.url);
const SIZE = 1600;

const browser = await chromium.launch();
try {
  const page = await browser.newPage({ viewport: { width: 2000, height: 1800 } });
  await page.route("**/scene/Backdrop.tsx*", route => route.fulfill({ contentType: "text/javascript", body: "export const Backdrop = () => null;" }));
  // The scene as it is, but for two values: no opening move, and the full surface although this browser has no GPU.
  for (const [file, from, to] of [
    ["viewControls.ts", /export const HOME = [^;]+;/, "export const HOME = OPENING;"],
    ["surface.ts", /return 1024;/, "return 4096;"],
  ]) await page.route(`**/scene/${file}*`, async route => {
    const response = await route.fetch(), body = await response.text();
    if (!from.test(body)) throw new Error(`${file} no longer reads as this script expects`);
    await route.fulfill({ response, body: body.replace(from, to) });
  });
  await page.goto(`${base}/dev/planet-viewer-demo?view=observatory`);
  await page.addStyleTag({ content: `
    .world-stage { --disc: ${SIZE / 2}px !important; min-height: 1750px !important; }
    html, body, body * { background: none !important; visibility: hidden !important; }
    canvas { visibility: visible !important; }` });
  await page.locator("[data-live]").waitFor({ state: "attached", timeout: 30_000 });
  await page.getByRole("button", { name: "Pause motion", includeHidden: true }).evaluate(button => button.click());
  await page.waitForTimeout(1000);
  const disc = await page.locator(".world-disc").boundingBox();
  const png = await page.screenshot({
    omitBackground: true,
    clip: { x: disc.x - disc.width / 2, y: disc.y - disc.height / 2, width: SIZE, height: SIZE },
  });
  for (const width of [SIZE, 900]) {
    const webp = await page.evaluate(async ({ png, width }) => {
      const image = new Image();
      image.src = `data:image/png;base64,${png}`;
      await image.decode();
      const canvas = Object.assign(document.createElement("canvas"), { width, height: width });
      const context = canvas.getContext("2d");
      context.imageSmoothingQuality = "high";
      context.drawImage(image, 0, 0, width, width);
      return canvas.toDataURL("image/webp", 0.86).split(",")[1];
    }, { png: png.toString("base64"), width });
    const file = new URL(`imagined-world-${width}.webp`, assets);
    await writeFile(file, Buffer.from(webp, "base64"));
    console.log(`${file.pathname}: ${Math.round(webp.length * 0.75 / 1024)} kB`);
  }
} finally {
  await browser.close();
}
