import { Fragment } from "react";

/** A title whose words each lean towards the pointer. The words keep their spaces, so it still reads, copies and breaks as one text. */
export function Words({ children }: { children: string }) {
  return children.split(/\s+/).filter(Boolean).map((word, i) => <Fragment key={i}>
    {i > 0 && " "}<span data-lean className="word">{word}</span>
  </Fragment>);
}
