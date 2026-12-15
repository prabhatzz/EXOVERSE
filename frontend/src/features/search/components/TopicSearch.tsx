import { useId, useRef, useState, type ChangeEvent, type KeyboardEvent } from "react";
import { useNavigate } from "react-router";
import { MAX_QUERY_LENGTH } from "../api/searchTopics";
import { useTopicSearch } from "../hooks/useTopicSearch";
import type { TopicSearchItem } from "../types";
import { EVIDENCE_LABEL_TEXT } from "../../../lib/scientificLabels";

/** Search box with a suggestions dropdown, implemented as an ARIA combobox with a listbox popup. */
export function TopicSearch() {
  const navigate = useNavigate();
  const rootRef = useRef<HTMLDivElement>(null);
  const baseId = useId();
  const listboxId = `${baseId}-listbox`;
  const optionId = (index: number) => `${baseId}-option-${index}`;

  const [text, setText] = useState("");
  const [open, setOpen] = useState(false);
  const [activeIndex, setActiveIndex] = useState(-1);

  const { state, retry } = useTopicSearch(text);
  const items = state.kind === "results" ? state.items : [];
  const showOptions = open && state.kind === "results";
  const showPanel = open && state.kind !== "idle";

  function select(item: TopicSearchItem) {
    setOpen(false);
    setActiveIndex(-1);
    setText("");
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
        setActiveIndex((index) => (index + 1) % items.length);
        break;
      case "ArrowUp":
        if (items.length === 0) return;
        event.preventDefault();
        setOpen(true);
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
        if (open) {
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
      className="relative w-full max-w-md"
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
        autoComplete="off"
        spellCheck={false}
        placeholder="Search worlds and topics"
        aria-expanded={showPanel}
        aria-controls={listboxId}
        aria-autocomplete="list"
        aria-activedescendant={showOptions && activeIndex >= 0 ? optionId(activeIndex) : undefined}
        value={text}
        onChange={handleChange}
        onFocus={() => setOpen(true)}
        onKeyDown={handleKeyDown}
        className="w-full rounded-full border border-white/15 bg-surface px-4 py-2 text-starlight placeholder:text-dim"
      />

      <div role="status" className="sr-only">
        {announcement}
      </div>

      <div
        hidden={!showPanel || state.kind === "results"}
        // Keep focus in the input when the pointer is used inside the panel.
        onMouseDown={(event) => event.preventDefault()}
        className="absolute left-0 right-0 top-full z-20 mt-2 overflow-hidden rounded-2xl border border-white/10 bg-surface-raised shadow-xl"
      >
        {state.kind === "loading" && <p className="px-4 py-3 text-mist">Searching…</p>}
        {state.kind === "tooLong" && (
          <p className="px-4 py-3 text-mist">Search terms can be up to {MAX_QUERY_LENGTH} characters.</p>
        )}
        {state.kind === "empty" && <p className="px-4 py-3 text-mist">No matching topics found.</p>}
        {state.kind === "error" && (
          <div role="alert" className="flex items-center justify-between gap-3 px-4 py-3 text-mist">
            <span>Search is unavailable right now.</span>
            <button
              type="button"
              onClick={retry}
              className="rounded-full border border-ice px-3 py-1 text-ice hover:bg-ice/10"
            >
              Try again
            </button>
          </div>
        )}
      </div>

      {/* Always mounted so aria-controls always resolves, even when the dropdown is closed. */}
      <ul
        id={listboxId}
        role="listbox"
        aria-label="Topic suggestions"
        // Keeps focus in the input when a suggestion is pressed. Without this the input's blur closes
        // and hides the list before the click lands, so a mouse click never selected anything.
        onMouseDown={(event) => event.preventDefault()}
        hidden={!showOptions}
        className={
          showOptions
            ? "absolute left-0 right-0 top-full z-20 mt-2 max-h-80 overflow-y-auto rounded-2xl border border-white/10 bg-surface-raised shadow-xl"
            : undefined
        }
      >
        {items.map((item, index) => (
          <li
            key={item.slug}
            id={optionId(index)}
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
              <span className="rounded border border-white/20 px-1.5 py-0.5">
                {EVIDENCE_LABEL_TEXT[item.evidenceLabel]}
              </span>
              {item.researchStatus === "UNDER_INVESTIGATION" && (
                <span className="rounded border border-violet/60 px-1.5 py-0.5">Under investigation</span>
              )}
            </span>
          </li>
        ))}
      </ul>
    </div>
  );
}
