import { VisualClassMark, type VisualClass } from "./VisualClassMark";

const CLASSES: { of: VisualClass; name: string; text: string }[] = [
  { of: "observed", name: "Observed image", text: "Captured by a telescope, spacecraft or instrument." },
  { of: "scientific", name: "Scientific visualization", text: "Derived from stated data and models, with the data cited." },
  { of: "illustrative", name: "Illustrative visualization", text: "Explains an idea. Makes no claim about the real appearance." },
  { of: "artist", name: "Artist’s impression", text: "Imagined from what is known. Not a picture of the real thing." },
];

/** What the four visual classes mean. It classifies nothing itself: the class of a real picture comes from the API. */
export function VisualClassLegend() {
  return <section aria-labelledby="legend-title" className="page-gutter border-t border-line bg-abyss py-16 plate:py-24">
    <h2 id="legend-title" className="eyebrow">How to read what you see</h2>
    <dl className="mt-10 grid gap-8 sm:grid-cols-2 lg:grid-cols-4">
      {CLASSES.map(({ of, name, text }) => <div key={of} className="border-t border-line pt-5">
        <dt className="caption text-xs"><span className="mb-4 block"><VisualClassMark of={of} size={26} /></span>{name}</dt>
        <dd className="mt-2.5 text-[15px] leading-relaxed text-mist">{text}</dd>
      </div>)}
    </dl>
    <p className="mt-8 max-w-prose text-[15px] leading-relaxed text-mist">
      “Hypothetical” is added beside a class when a picture shows something that may not exist. It never replaces the class.
    </p>
  </section>;
}
