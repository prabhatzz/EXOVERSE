import { useParams } from "react-router";

/** Route boundary only. The real topic page is F3.5; nothing about the topic is fetched or shown. */
export function TopicRoutePlaceholder() {
  const { slug } = useParams();
  return (
    <section>
      <h1 className="text-2xl font-semibold">Topic: {slug}</h1>
      <p className="mt-2 text-mist">The topic page is not built yet.</p>
    </section>
  );
}
