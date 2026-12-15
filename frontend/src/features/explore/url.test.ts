import { expect, it } from "vitest";
import { exploreHref, readExploreParams } from "./url";

const read = (query: string) => readExploreParams(new URLSearchParams(query));

it("reads the collection and the 1-based page, defaulting to all topics on page 1", () => {
  expect(read("")).toEqual({ category: null, page: 1, invalid: null });
  expect(read("category=syn-cat")).toEqual({ category: "syn-cat", page: 1, invalid: null });
  expect(read("category=syn-cat&page=3")).toEqual({ category: "syn-cat", page: 3, invalid: null });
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
