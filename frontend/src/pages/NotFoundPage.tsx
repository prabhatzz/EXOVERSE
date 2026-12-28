import { MessageLink, MessagePage } from "../components/ui/MessagePage";

export function NotFoundPage() {
  return <MessagePage heading="Page not found" text="There’s no page at this address.">
    <MessageLink to="/explore">Explore all topics</MessageLink>
    <MessageLink to="/">Back to the home page</MessageLink>
  </MessagePage>;
}
