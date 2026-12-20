import { expect, it } from "vitest";
import { EVIDENCE_LABELS, exploreHref, readExploreParams, searchHref } from "./url";

const read = (query: string) => readExploreParams(new URLSearchParams(query));

it("reads the collection and the 1-based page, defaulting to all topics on page 1", () => {
  expect(read("")).toEqual({ category: null, evidence: null, q: null, page: 1, invalid: null });
  expect(read("category=syn-cat")).toEqual({ category: "syn-cat", evidence: null, q: null, page: 1, invalid: null });
  expect(read("category=syn-cat&page=3")).toEqual({ category: "syn-cat", evidence: null, q: null, page: 3, invalid: null });
});

it("reports a malformed collection or page instead of guessing", () => {
  for (const query of ["category=", "category=Syn", "category=syn_cat", `category=${"a".repeat(121)}`]) {
    expect(read(query).invalid).toBe("category");
  }
  for (const query of ["page=", "page=0", "page=-1", "page=1.5", "page=abc", "page=01", "page=1000000"]) {
    expect(read(query).invalid).toBe("page");
  }
});

it("builds the canonical URL, leaving out the defaults", () => {
  expect(exploreHref({ category: null, page: 1 })).toBe("/explore");
  expect(exploreHref({ category: null, page: 2 })).toBe("/explore?page=2");
  expect(exploreHref({ category: "syn-cat", page: 1 })).toBe("/explore?category=syn-cat");
  expect(exploreHref({ category: "syn-cat", page: 4 })).toBe("/explore?category=syn-cat&page=4");
});

it("reads each of the five evidence labels, alone and with a collection and page", () => {
  expect(EVIDENCE_LABELS).toEqual(["OBSERVED", "ESTABLISHED", "THEORETICAL", "HYPOTHESIS", "SPECULATIVE"]);
  for (const evidence of EVIDENCE_LABELS) {
    expect(read(`evidence=${evidence}`)).toEqual({ category: null, evidence, q: null, page: 1, invalid: null });
  }
  expect(read("category=syn-cat&evidence=HYPOTHESIS&page=2"))
    .toEqual({ category: "syn-cat", evidence: "HYPOTHESIS", q: null, page: 2, invalid: null });
});

it("reports an unknown evidence label, keeping a valid collection so the way back can keep it", () => {
  for (const query of ["evidence=", "evidence=observed", "evidence=Observed", "evidence=PROVEN",
    "evidence=OBSERVED,HYPOTHESIS", "evidence=UNDER_INVESTIGATION"]) {
    expect(read(query).invalid).toBe("evidence");
  }
  expect(read("category=syn-cat&evidence=nope&page=2")).toEqual({ category: "syn-cat", evidence: null, q: null, page: 1, invalid: "evidence" });
  // A malformed collection is reported first.
  expect(read("category=Bad&evidence=nope").invalid).toBe("category");
});

it("builds the canonical URL with the evidence label between the collection and the page", () => {
  expect(exploreHref({ category: null, evidence: "OBSERVED", page: 1 })).toBe("/explore?evidence=OBSERVED");
  expect(exploreHref({ category: "syn-cat", evidence: "SPECULATIVE", page: 2 }))
    .toBe("/explore?category=syn-cat&evidence=SPECULATIVE&page=2");
  expect(exploreHref({ category: "syn-cat", evidence: null, page: 1 })).toBe("/explore?category=syn-cat");
});

// ---- search ------------------------------------------------------------------------------------

it("reads search terms, trimmed as the API trims them, with the page", () => {
  expect(read("q=mars")).toEqual({ category: null, evidence: null, q: "mars", page: 1, invalid: null });
  expect(read("q=%20%20red%20planet%20&page=3")).toEqual({ category: null, evidence: null, q: "red planet", page: 3, invalid: null });
  expect(read(`q=${"a".repeat(80)}`).invalid).toBeNull();
});

it("ignores a collection or evidence label beside search terms, as the page does while searching", () => {
  expect(read("q=mars&category=syn-cat&evidence=HYPOTHESIS&page=2"))
    .toEqual({ category: null, evidence: null, q: "mars", page: 2, invalid: null });
  // Even malformed ones: they are not used, so they are not reported.
  expect(read("q=mars&category=Bad&evidence=nope").invalid).toBeNull();
});

it("treats blank search terms as no search", () => {
  for (const query of ["q=", "q=%20%20", "q=&category=syn-cat"]) expect(read(query).q).toBeNull();
  expect(read("q=%20&category=syn-cat&evidence=OBSERVED"))
    .toEqual({ category: "syn-cat", evidence: "OBSERVED", q: null, page: 1, invalid: null });
});

it("reports search terms outside 2 to 80 characters, and a malformed page beside valid terms", () => {
  for (const query of ["q=a", "q=%20a%20", `q=${"a".repeat(81)}`]) expect(read(query).invalid).toBe("q");
  expect(read("q=a&page=abc").invalid).toBe("q");
  expect(read("q=mars&page=0")).toEqual({ category: null, evidence: null, q: "mars", page: 1, invalid: "page" });
});

it("builds the canonical search URL, with the page only after the first", () => {
  expect(searchHref("mars", 1)).toBe("/explore?q=mars");
  expect(searchHref("red planet", 2)).toBe("/explore?q=red+planet&page=2");
  expect(searchHref("a&b=c", 1)).toBe("/explore?q=a%26b%3Dc");
  expect(read(new URL(searchHref("red planet", 2), "http://x").search.slice(1)))
    .toEqual({ category: null, evidence: null, q: "red planet", page: 2, invalid: null });
});
