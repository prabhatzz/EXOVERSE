import type { Citation, KeyProperty } from "./types";

// Significant digits (not decimal places) keep tiny nonzero values visible.
const decimal = new Intl.NumberFormat("en", { useGrouping: false, maximumSignificantDigits: 21 });

/** The value alone, with its bound when it is an upper or lower limit. */
export function formatValue(p: Pick<KeyProperty, "value" | "valueText" | "limit">) {
  const bound = p.limit === "UPPER" ? "<" : p.limit === "LOWER" ? ">" : "";
  return [bound, p.value === null ? p.valueText : decimal.format(p.value)].filter(Boolean).join(" ");
}

/** The stored uncertainty; empty when none is stored. */
export function formatUncertainty(uncertainty: KeyProperty["uncertainty"]) {
  const { plus, minus } = uncertainty ?? { plus: null, minus: null };
  return plus !== null && plus === minus ? `±${decimal.format(plus)}` :
    [plus !== null && `+${decimal.format(plus)}`, minus !== null && `−${decimal.format(minus)}`].filter(Boolean).join("/");
}

/** Value, uncertainty and unit on one line. */
export function formatMeasurement(p: Pick<KeyProperty, "value" | "valueText" | "unit" | "limit" | "uncertainty">) {
  return [formatValue(p), formatUncertainty(p.uncertainty), p.unit].filter(Boolean).join(" ");
}

export function citationUrl(ref: Pick<Citation, "url" | "doi" | "arxivId">): string | null {
  if (ref.url && URL.canParse(ref.url)) {
    const url = new URL(ref.url);
    if (url.protocol === "https:" || url.protocol === "http:") return url.href;
  }
  if (ref.doi) return `https://doi.org/${ref.doi}`;
  if (ref.arxivId) return `https://arxiv.org/abs/${ref.arxivId}`;
  return null;
}

export function label(code: string) {
  if (code === "MODEL_PREDICTED") return "Model prediction";
  return code[0] + code.slice(1).toLowerCase().replaceAll("_", " ");
}
