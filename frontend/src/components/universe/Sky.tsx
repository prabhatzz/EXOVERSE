import { useLocation } from "react-router";
import skyLarge from "./assets/sky-2560.webp";
import skySmall from "./assets/sky-1280.webp";

/** Where in the one sky a page lies. Going from page to page moves the view across it (universe.css). */
const regionOf = (pathname: string) =>
  pathname === "/" ? "threshold" : pathname.startsWith("/explore") ? "atlas" : pathname.startsWith("/topic/") ? "world" : "elsewhere";

/**
 * The sky behind every page. The app shell keeps it mounted, so it is the same sky all the way through a visit.
 *
 * A still picture lies at the back, and two layers of stars pass in front of it: `far` and `near`, the only two
 * depths that ever move (VIS-D12). It is pictures and CSS alone, because outside the observatory no page may
 * run WebGL. All of it is invented, which the footer says; it is no map of a real sky.
 */
export function Sky() {
  const { pathname } = useLocation();
  return <div aria-hidden="true" data-region={regionOf(pathname)} className="sky">
    <img src={skyLarge} srcSet={`${skySmall} 1280w, ${skyLarge} 2560w`} sizes="max(120vw, 190vh)" alt="" fetchPriority="low" decoding="async" className="sky-plate" />
    <div data-depth="far" className="sky-stars sky-far"><div /></div>
    <div data-depth="near" className="sky-stars sky-near"><div /></div>
  </div>;
}
