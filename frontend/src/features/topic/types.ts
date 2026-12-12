import type { EvidenceLabel, ResearchStatus } from "../../lib/scientificLabels";
import type { ExperienceSummary } from "../experience/types";

export interface Citation {
  referenceLabel: string;
  doi: string | null;
  arxivId: string | null;
  url: string | null;
}

export interface Reference extends Citation {
  publishedOn: string | null; // Already truncated to the stored precision by TopicMapper.
  publishedOnPrecision: "YEAR" | "MONTH" | "DAY" | null;
}

export interface Source extends Reference {
  title: string;
  sourceType: "JOURNAL_ARTICLE" | "PREPRINT" | "DATASET" | "ARCHIVE_RECORD" | "IMAGE_CREDIT" | "AGENCY_PAGE";
  publisher: string | null;
  retrievedOn: string | null;
  verificationStatus: "UNVERIFIED" | "VERIFIED" | "DISPUTED";
}

export interface KeyProperty {
  key: string;
  label: string;
  value: number | null;
  valueText: string | null;
  unit: string | null;
  uncertainty: { plus: number | null; minus: number | null } | null;
  limit: "NONE" | "UPPER" | "LOWER";
  valueKind: "MEASURED" | "DERIVED" | "ESTIMATED" | "THEORETICAL" | "MODEL_PREDICTED";
  evidenceLabel: EvidenceLabel;
  reference: Reference;
  measurementCount: number;
  agreement: "SINGLE" | null;
}

export interface DiscoveryEvent {
  year: number;
  date: string | null;
  type: "PROPOSAL" | "PREDICTION" | "DETECTION" | "OBSERVATION" | "MISSION_MILESTONE";
  description: string;
  source: Reference | null;
}

export interface TopicDetail {
  slug: string;
  name: string;
  category: { slug: string; name: string };
  hook: string | null;
  evidenceLabel: EvidenceLabel;
  researchStatus: ResearchStatus;
  researchStatusNote: string | null;
  overview: string | null;
  keyProperties: KeyProperty[];
  discoveryTimeline: DiscoveryEvent[];
  sources: Source[];
  media: Record<string, never>[];
  /** The topic's one published experience; the API sends an explicit null when there is none. */
  experience: ExperienceSummary | null;
}

export interface RelatedTopicsDto {
  items: {
    slug: string;
    name: string;
    relationshipType: string;
    relationshipLabel: string;
    explanation: string;
    source: Citation & { title: string };
  }[];
}
