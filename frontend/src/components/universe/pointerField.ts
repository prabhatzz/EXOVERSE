import { prefersReducedMotion } from "../../lib/reducedMotion";

/** How far, in pixels, each depth gives way when the pointer is at the edge of the window. */
const DEPTHS: Record<string, number> = { far: 9, near: 26 };

const clamp = (value: number) => Math.max(-1, Math.min(1, value));

/**
 * Makes everything inside `root` answer to where the pointer is, with one listener and no React rendering:
 *
 * - `data-depth="far|near"`: the layer gives way to the pointer, a near one more than a far one.
 * - `data-lean`: while the pointer is over the element it gets `--lean-x` and `--lean-y` (-1 to 1 from its
 *   middle) and `--lit-x` and `--lit-y` (the pointer's place on it). universe.css turns them into movement and
 *   light, and eases them, so any element can take part by naming the attribute.
 *
 * Only a mouse or a pen moves anything: a touch has no hover to answer to. Reduced motion stops all of it.
 */
export function trackPointer(root: HTMLElement): () => void {
  let leaning: HTMLElement[] = [];
  let latest: PointerEvent | null = null, frame = 0, settled = true;

  function release(elements: HTMLElement[]) {
    for (const element of elements) for (const name of ["--lean-x", "--lean-y", "--lit-x", "--lit-y"]) element.style.removeProperty(name);
  }
  function shift(x: number, y: number) {
    for (const layer of root.querySelectorAll<HTMLElement>("[data-depth]")) {
      const reach = DEPTHS[layer.dataset.depth!] ?? 0;
      layer.style.translate = x || y ? `${(-x * reach).toFixed(1)}px ${(-y * reach).toFixed(1)}px` : "";
    }
  }
  function rest() {
    cancelAnimationFrame(frame);
    frame = 0;
    if (settled) return;
    settled = true;
    release(leaning);
    leaning = [];
    shift(0, 0);
  }
  function answer() {
    frame = 0;
    const event = latest;
    if (!event) return;
    settled = false;
    shift(clamp(event.clientX / window.innerWidth * 2 - 1), clamp(event.clientY / window.innerHeight * 2 - 1));

    const now: HTMLElement[] = [];
    let element = event.target instanceof Element ? event.target.closest<HTMLElement>("[data-lean]") : null;
    for (; element && root.contains(element); element = element.parentElement?.closest<HTMLElement>("[data-lean]") ?? null) now.push(element);
    release(leaning.filter(was => !now.includes(was)));
    leaning = now;
    // Every box is read before any style is written, so that the browser lays the page out once at most.
    for (const [each, box] of now.map(each => [each, each.getBoundingClientRect()] as const)) {
      const x = event.clientX - box.left, y = event.clientY - box.top;
      each.style.setProperty("--lean-x", clamp(x / box.width * 2 - 1).toFixed(2));
      each.style.setProperty("--lean-y", clamp(y / box.height * 2 - 1).toFixed(2));
      each.style.setProperty("--lit-x", `${x.toFixed(0)}px`);
      each.style.setProperty("--lit-y", `${y.toFixed(0)}px`);
    }
  }
  function moved(event: PointerEvent) {
    // A held button is turning a planet or selecting text: the rest of the page keeps still for it.
    if (event.pointerType === "touch" || event.buttons !== 0) return;
    if (prefersReducedMotion()) return rest();
    latest = event;
    frame ||= requestAnimationFrame(answer);
  }

  root.addEventListener("pointermove", moved, { passive: true });
  root.addEventListener("pointerleave", rest);
  return () => {
    root.removeEventListener("pointermove", moved);
    root.removeEventListener("pointerleave", rest);
    rest();
  };
}
