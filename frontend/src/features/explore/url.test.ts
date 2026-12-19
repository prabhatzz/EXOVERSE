import { expect, it } from "vitest";
import { EVIDENCE_LABELS, exploreHref, readExploreParams } from "./url";

const read = (query: string) => readExploreParams(new URLSearchParams(query));

it("reads the collection and the 1-based page, defaulting to all topics on page 1", () => {
  expect(read("")).toEqual({ category: null, evidence: null, page: 1, invalid: null });
  expect(read("category=syn-cat")).toEqual({ category: "syn-cat", evidence: null, page: 1, invalid: null });
  expect(read("category=syn-cat&page=3")).toEqual({ category: "syn-cat", evidence: null, page: 3, invalid: null });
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
    expect(read(`evidence=${evidence}`)).toEqual({ category: null, evidence, page: 1, invalid: null });
  }
  expect(read("category=syn-cat&evidence=HYPOTHESIS&page=2"))
    .toEqual({ category: "syn-cat", evidence: "HYPOTHESIS", page: 2, invalid: null });
});

it("reports an unknown evidence label, keeping a valid collection so the way back can keep it", () => {
  for (const query of ["evidence=", "evidence=observed", "evidence=Observed", "evidence=PROVEN",
    "evidence=OBSERVED,HYPOTHESIS", "evidence=UNDER_INVESTIGATION"]) {
    expect(read(query).invalid).toBe("evidence");
  }
  expect(read("category=syn-cat&evidence=nope&page=2")).toEqual({ category: "syn-cat", evidence: null, page: 1, invalid: "evidence" });
  // A malformed collection is reported first.
  expect(read("category=Bad&evidence=nope").invalid).toBe("category");
});

it("builds the canonical URL with the evidence label between the collection and the page", () => {
  expect(exploreHref({ category: null, evidence: "OBSERVED", page: 1 })).toBe("/explore?evidence=OBSERVED");
  expect(exploreHref({ category: "syn-cat", evidence: "SPECULATIVE", page: 2 }))
    .toBe("/explore?category=syn-cat&evidence=SPECULATIVE&page=2");
  expect(exploreHref({ category: "syn-cat", evidence: null, page: 1 })).toBe("/explore?category=syn-cat");
});
