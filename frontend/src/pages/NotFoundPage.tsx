import { Link } from "react-router";

export function NotFoundPage() {
  return (
    <section>
      <title>Page not found — Exoverse</title>
      <h1 className="text-2xl font-semibold">Page not found</h1>
      <p className="mt-2">
        <Link to="/" className="text-ice underline">
          Back to the home page
        </Link>
      </p>
    </section>
  );
}
