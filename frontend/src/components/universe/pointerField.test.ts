import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { stubReducedMotion } from "../../test/reducedMotion";
import { trackPointer } from "./pointerField";

let root: HTMLElement, stop: () => void;
const find = (id: string) => document.getElementById(id)!;
const lean = (id: string) => [find(id).style.getPropertyValue("--lean-x"), find(id).style.getPropertyValue("--lean-y")];

beforeEach(() => {
  // One frame at a time, by hand: what the listener does is spread over frames.
  vi.stubGlobal("requestAnimationFrame", (run: FrameRequestCallback) => { queueMicrotask(() => run(0)); return 1; });
  vi.stubGlobal("innerWidth", 1000);
  vi.stubGlobal("innerHeight", 500);
  document.body.innerHTML = `<div id="root">
    <div id="far" data-depth="far"></div><div id="near" data-depth="near"></div>
    <div id="card" data-lean><span id="inside">text</span><a id="link" data-lean>link</a></div><p id="plain">plain</p></div>`;
  for (const [id, x, y, width, height] of [["card", 100, 100, 200, 100], ["link", 110, 150, 40, 20]] as const) {
    find(id).getBoundingClientRect = () => new DOMRect(x, y, width, height);
  }
  root = find("root");
  stop = trackPointer(root);
});
afterEach(() => { stop(); vi.unstubAllGlobals(); document.body.innerHTML = ""; });

async function move(target: string, x: number, y: number, init: PointerEventInit = {}) {
  const event = new MouseEvent("pointermove", { bubbles: true, clientX: x, clientY: y, buttons: init.buttons ?? 0 });
  find(target).dispatchEvent(Object.assign(event, { pointerType: init.pointerType ?? "mouse" }));
  await Promise.resolve();
}

it("moves the near layer further than the far one, away from the pointer, and only those two", async () => {
  await move("plain", 1000, 0);
  expect(find("far").style.translate).toBe("-9px 9px");
  expect(find("near").style.translate).toBe("-26px 26px");
  expect(find("plain")).not.toHaveAttribute("style");
});

it("tells an element from which side the pointer comes, and everything around it that also leans", async () => {
  await move("link", 150, 150);
  expect(lean("link")).toEqual(["1.00", "-1.00"]);
  expect(lean("card")).toEqual(["-0.50", "0.00"]);
  expect(find("card").style.getPropertyValue("--lit-x")).toBe("50px");

  await move("inside", 300, 200); // off the link, still on the card
  expect(lean("link")).toEqual(["", ""]);
  expect(lean("card")).toEqual(["1.00", "1.00"]);

  await move("plain", 500, 400);
  expect(lean("card")).toEqual(["", ""]);
});

it("puts everything back when the pointer leaves, and when it is switched off", async () => {
  await move("inside", 300, 200);
  root.dispatchEvent(new Event("pointerleave"));
  expect(lean("card")).toEqual(["", ""]);
  expect(find("near").style.translate).toBe("");

  await move("inside", 300, 200);
  stop();
  expect(lean("card")).toEqual(["", ""]);
  await move("inside", 300, 200);
  expect(lean("card")).toEqual(["", ""]);
});

it("ignores touches, which have no hover, and a pressed button, which is doing something else", async () => {
  await move("inside", 300, 200, { pointerType: "touch" });
  await move("inside", 300, 200, { buttons: 1 });
  expect(lean("card")).toEqual(["", ""]);
  expect(find("near").style.translate).toBe("");
});

it("keeps still while the visitor prefers reduced motion, from the moment they do", async () => {
  const motion = stubReducedMotion(false);
  await move("inside", 300, 200);
  expect(lean("card")).toEqual(["1.00", "1.00"]);
  motion.set(true);
  await move("inside", 120, 120);
  expect(lean("card")).toEqual(["", ""]);
  expect(find("far").style.translate).toBe("");
});
