// Measures how long the page stands still when a visitor enters the observatory for the first time.
// Run it after changing the surface, the scene's materials or Three.js:
//
//   npm run dev                         (in one terminal)
//   node scripts/measure-entry.mjs      (in another; an argument replaces the page that is opened)
//
// It needs a real graphics chip, so it opens the installed Chrome, not Playwright's own browser, and is not part
// of CI. Every visit has a new profile: a browser keeps the shaders it has prepared, and only the first visit has
// to wait for them. The limits leave room for a busy machine; before they were met, both numbers were near 1800 ms.
import { mkdtemp, rm } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { chromium } from "@playwright/test";

const url = process.argv[2] ?? "http://localhost:5173/dev/planet-viewer-demo";
const VISITS = 5, LIMITS = { "longest task": 500, "longest time without a frame": 600 };
const median = values => values.toSorted((a, b) => a - b)[values.length >> 1];

async function visit() {
  const profile = await mkdtemp(join(tmpdir(), "exoverse-entry-"));
  const context = await chromium.launchPersistentContext(profile, {
    channel: "chrome", args: ["--enable-gpu", "--ignore-gpu-blocklist"], viewport: { width: 1440, height: 900 },
  });
  try {
    const page = await context.newPage();
    await page.goto(url);
    await page.getByRole("button", { name: "Enter observatory" }).waitFor();
    await page.waitForTimeout(1000);
    return await page.evaluate(() => new Promise((resolve, reject) => {
      const gl = document.createElement("canvas").getContext("webgl2"), info = gl?.getExtension("WEBGL_debug_renderer_info");
      const chip = info ? gl.getParameter(info.UNMASKED_RENDERER_WEBGL) : "unknown";
      gl?.getExtension("WEBGL_lose_context")?.loseContext();
      let task = 0, still = 0, last, live;
      new PerformanceObserver(list => { for (const { duration } of list.getEntries()) task = Math.max(task, duration); }).observe({ type: "longtask" });
      setTimeout(() => reject(new Error("The planet did not come to life within 20 seconds")), 20_000);
      const start = performance.now();
      last = start;
      const frame = () => {
        const now = performance.now();
        still = Math.max(still, now - last);
        last = now;
        if (!live && document.querySelector("[data-live]")) live = now;
        if (live && now - live > 1500) resolve({ chip, "planet alive after": live - start, "longest task": task, "longest time without a frame": still });
        else requestAnimationFrame(frame);
      };
      requestAnimationFrame(frame);
      [...document.querySelectorAll("button")].find(button => button.textContent.includes("Enter observatory")).click();
    }));
  } finally {
    await context.close();
    await rm(profile, { recursive: true, force: true, maxRetries: 5 }).catch(() => {});
  }
}

await visit(); // the development server prepares its modules on the first request
const visits = [];
for (let i = 0; i < VISITS; i++) visits.push(await visit());
console.log(visits[0].chip);
if (/swiftshader|llvmpipe|softpipe|basic render/i.test(visits[0].chip)) console.log("This browser has no graphics chip: the numbers say little about one that has.");
for (const name of ["planet alive after", ...Object.keys(LIMITS)]) {
  const values = visits.map(each => Math.round(each[name])), middle = median(values), limit = LIMITS[name];
  const failed = limit && middle > limit;
  console.log(`${name}: ${middle} ms (${values.join(", ")})${limit ? `, limit ${limit}: ${failed ? "TOO LONG" : "ok"}` : ""}`);
  if (failed) process.exitCode = 1;
}
