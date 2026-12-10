import { describe, expect, it } from "vitest";
import { citationUrl, formatMeasurement } from "./format";

describe("measurement display", () => {
  const numeric = { value: 1e-8, valueText: null, uncertainty: null, limit: "NONE" as const, unit: "m" };
  it("keeps small values and upper/lower bounds", () => {
    expect(formatMeasurement({ ...numeric, limit: "UPPER" })).toBe("< 0.00000001 m");
    expect(formatMeasurement({ ...numeric, value: 0, limit: "LOWER" })).toBe("> 0 m");
  });
  it.each([
    [0.1, 0.1, "±0.1"], [0.2, 0.1, "+0.2/−0.1"], [null, 0, "−0"], [0.2, null, "+0.2"],
  ] as const)("preserves plus %s and minus %s", (plus, minus, text) => {
    expect(formatMeasurement({ ...numeric, uncertainty: { plus, minus } })).toBe(`0.00000001 ${text} m`);
  });
  it("renders a textual value without inventing a unit", () => {
    expect(formatMeasurement({ ...numeric, value: null, valueText: "Synthetic class", unit: null })).toBe("Synthetic class");
  });
});

it("uses a safe external URL, DOI or arXiv, in order, or leaves the citation unlinked", () => {
  const ref = { url: "https://example.invalid/ref", doi: "10.test/example", arxivId: "test-id" };
  expect(citationUrl(ref)).toBe(ref.url);
  expect(citationUrl({ ...ref, url: "javascript:alert(1)" })).toBe("https://doi.org/10.test/example");
  expect(citationUrl({ ...ref, doi: null, url: null })).toBe("https://arxiv.org/abs/test-id");
  expect(citationUrl({ url: "//example.invalid", doi: null, arxivId: null })).toBeNull();
});
