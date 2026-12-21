import { Link } from "react-router";

/**
 * Shown inside the app shell when a page fails to render, so the navigation stays usable. The error itself
 * is never shown to visitors: React Router reports it to the console in development.
 */
export function RouteErrorPage() {
  return <section>
    <title>Something went wrong — Exoverse</title>
    <h1 className="text-3xl">Something went wrong</h1>
    <p className="my-3 text-mist">This page couldn’t be shown. Please try again later.</p>
    <Link to="/" className="inline-flex min-h-11 items-center text-ice underline">Back to home</Link>
  </section>;
}
