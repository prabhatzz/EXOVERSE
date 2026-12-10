export type EvidenceLabel = "OBSERVED" | "ESTABLISHED" | "THEORETICAL" | "HYPOTHESIS" | "SPECULATIVE";
export type ResearchStatus = "NONE" | "UNDER_INVESTIGATION";

export const EVIDENCE_LABEL_TEXT: Record<EvidenceLabel, string> = {
  OBSERVED: "Observed",
  ESTABLISHED: "Established",
  THEORETICAL: "Theoretical",
  HYPOTHESIS: "Hypothesis",
  SPECULATIVE: "Speculative",
};

// NONE is never displayed, so it has no label.
export const RESEARCH_STATUS_TEXT: Record<Exclude<ResearchStatus, "NONE">, string> = {
  UNDER_INVESTIGATION: "Under investigation",
};
