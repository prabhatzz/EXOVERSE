import { useEffect, useId, useRef, useState, type ChangeEvent, type KeyboardEvent } from "react";
import { Link, useNavigate } from "react-router";
import { MAX_QUERY_LENGTH, normalizeQuery } from "../api/searchTopics";
import { useTopicSearch } from "../hooks/useTopicSearch";
import type { TopicSearchItem } from "../types";
import { EVIDENCE_LABEL_TEXT, RESEARCH_STATUS_TEXT } from "../../../lib/scientificLabels";
import { searchHref } from "../../explore/url";
import { SuggestedSearches } from "./SuggestedSearches";

/** Search box with a suggestions dropdown, implemented as an ARIA combobox with a listbox popup. */
export function TopicSearch({ autoFocus = false }: { autoFocus?: boolean }) {
  const navigate = useNavigate();
  const rootRef = useRef<HTMLDivElement>(null);
  const baseId = useId();
  const listboxId = `${baseId}-listbox`;
  const optionId = (index: number) => `${baseId}-option-${index}`;

  const [text, setText] = useState("");
  const [open, setOpen] = useState(false);
  const [activeIndex, setActiveIndex] = useState(-1);
  const activeOption = useRef<HTMLLIElement>(null);
  const movedByKeyboard = useRef(false);

  const { state, retry } = useTopicSearch(text);
  const items = state.kind === "results" ? state.items : [];
  const showOptions = open && state.kind === "results";
  const showPanel = open && state.kind !== "idle";

  // The list scrolls, so an option reached with the arrow keys may be out of sight. The mouse only reaches
  // options that are already visible; scrolling for it would move the list away from under the pointer.
  useEffect(() => {
    if (movedByKeyboard.current) activeOption.current?.scrollIntoView({ block: "nearest" });
    movedByKeyboard.current = false;
  }, [activeIndex]);

  function reset() {
    setOpen(false);
    setActiveIndex(-1);
    setText("");
  }

  function select(item: TopicSearchItem) {
    reset();
    void navigate(`/topic/${encodeURIComponent(item.slug)}`);
  }

  function handleChange(event: ChangeEvent<HTMLInputElement>) {
    setText(event.target.value);
    setOpen(true);
    setActiveIndex(-1);
  }

  function handleKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    switch (event.key) {
      case "ArrowDown":
        if (items.length === 0) return;
        event.preventDefault();
        setOpen(true);
        movedByKeyboard.current = true;
        setActiveIndex((index) => (index + 1) % items.length);
        break;
      case "ArrowUp":
        if (items.length === 0) return;
        event.preventDefault();
        setOpen(true);
        movedByKeyboard.current = true;
        setActiveIndex((index) => (index <= 0 ? items.length - 1 : index - 1));
        break;
      case "Enter": {
        // Enter opens the highlighted suggestion, or the best (first) match if none is highlighted.
        const item = showOptions ? items[activeIndex >= 0 ? activeIndex : 0] : undefined;
        if (item) {
          event.preventDefault();
          select(item);
        }
        break;
      }
      case "Escape":
        // With nothing shown under the box there is nothing to close here: the header closes the whole search.
        if (showPanel) {
          event.preventDefault();
          setOpen(false);
          setActiveIndex(-1);
        }
        break;
    }
  }

  const announcement = !open
    ? ""
    : state.kind === "loading"
      ? "Searching"
      : state.kind === "empty"
        ? "No matching topics found"
        : state.kind === "results"
          ? `${items.length} ${items.length === 1 ? "suggestion" : "suggestions"} available. Use the up and down arrow keys to review, Enter to open.`
          : "";

  return (
    <div
      ref={rootRef}
      role="search"
      aria-label="Site"
      className="relative w-full max-w-3xl"
      onBlur={(event) => {
        if (!rootRef.current?.contains(event.relatedTarget)) setOpen(false);
      }}
    >
      <label htmlFor={`${baseId}-input`} className="sr-only">
        Search topics
      </label>
      <input
        id={`${baseId}-input`}
        type="text"
        role="combobox"
        autoFocus={autoFocus}
        autoComplete="off"
        spellCheck={false}
        placeholder="Search worlds and topics"
        aria-expanded={showOptions}
        aria-controls={listboxId}
        aria-autocomplete="list"
        aria-activedescendant={showOptions && activeIndex >= 0 ? optionId(activeIndex) : undefined}
        value={text}
        onChange={handleChange}
        onFocus={() => setOpen(true)}
        onKeyDown={handleKeyDown}
        className="min-h-13 w-full rounded-xs border border-line-mid bg-surface px-4 text-starlight placeholder:text-dim"
      />

      <div role="status" className="sr-only">
        {announcement}
      </div>

      <div
        hidden={!showPanel}
        // Keeps focus in the input when the pointer is used inside the panel. Without this the input's blur
        // closes the panel before the click lands, so a mouse click never selected anything.
        onMouseDown={(event) => event.preventDefault()}
        className="absolute inset-x-0 top-full z-20 mt-1 overflow-hidden border border-line-mid bg-surface-raised"
      >
        {state.kind === "loading" && <p className="px-4 py-3 text-mist">Searching…</p>}
        {state.kind === "tooLong" && (
          <p className="px-4 py-3 text-mist">Search terms can be up to {MAX_QUERY_LENGTH} characters.</p>
        )}
        {state.kind === "empty" && (
          <div className="px-4 py-3">
            <p className="mb-3 text-mist">No matching topics found.</p>
            <SuggestedSearches terms={normalizeQuery(text)} onChoose={reset} />
          </div>
        )}
        {state.kind === "error" && (
          <div role="alert" className="flex items-center justify-between gap-3 px-4 py-3 text-mist">
            <span>Search is unavailable right now.</span>
            <button
              type="button"
              onClick={retry}
              className="text-action"
            >
              Try again
            </button>
          </div>
        )}

        {/* Always mounted so aria-controls always resolves, even when there is nothing to choose from. */}
        <ul
          id={listboxId}
          role="listbox"
          aria-label="Topic suggestions"
          hidden={!showOptions}
          className={showOptions ? "max-h-80 overflow-y-auto" : undefined}
        >
          {items.map((item, index) => (
            <li
              key={item.slug}
              id={optionId(index)}
              ref={index === activeIndex ? activeOption : undefined}
              role="option"
              aria-selected={index === activeIndex}
              onClick={() => select(item)}
              onMouseMove={() => setActiveIndex(index)}
              className={`cursor-pointer px-4 py-3 ${index === activeIndex ? "bg-ice/15 outline outline-2 -outline-offset-2 outline-ice" : ""}`}
            >
              <span className="flex flex-wrap items-baseline gap-x-2">
                <span className="font-medium text-starlight">{item.name}</span>
                <span className="text-sm text-mist">{item.category.name}</span>
              </span>
              {item.hook && <span className="mt-1 block text-sm text-mist">{item.hook}</span>}
              <span className="mt-1 flex flex-wrap gap-2 text-xs text-mist">
                <span className="chip">
                  {EVIDENCE_LABEL_TEXT[item.evidenceLabel]}
                </span>
                {item.researchStatus === "UNDER_INVESTIGATION" && (
                  <span className="chip">{RESEARCH_STATUS_TEXT.UNDER_INVESTIGATION}</span>
                )}
              </span>
            </li>
          ))}
        </ul>
        {state.kind === "results" && state.totalItems > items.length && (
          <Link
            to={searchHref(normalizeQuery(text), 1)}
            onClick={reset}
            className="flex min-h-11 items-center border-t border-line px-4 text-ice underline underline-offset-4 -outline-offset-2"
          >
            See all {state.totalItems} results
          </Link>
        )}
      </div>
    </div>
  );
}
