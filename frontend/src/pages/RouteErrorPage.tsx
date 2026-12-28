import { MessageLink, MessagePage } from "../components/ui/MessagePage";

/**
 * Shown inside the app shell when a page fails to render, so the navigation stays usable. The error itself
 * is never shown to visitors: React Router reports it to the console in development.
 */
export function RouteErrorPage() {
  return <MessagePage heading="Something went wrong" text="This page couldn’t be shown. Please try again later.">
    <MessageLink to="/">Back to home</MessageLink>
  </MessagePage>;
}
