import { http, HttpResponse } from "msw";
import type { RelatedTopicsDto, Source, TopicDetail } from "../features/topic/types";
import { makeItem } from "./searchFixtures";

export function makeTopic(overrides: Partial<TopicDetail> = {}): TopicDetail {
  return {
    ...makeItem(), researchStatusNote: null, overview: null,
    keyProperties: [], discoveryTimeline: [], sources: [], media: [], experience: null, ...overrides,
  };
}

export const source: Source = {
  referenceLabel: "Synthetic citation", title: "Synthetic study", doi: "10.test/synthetic", arxivId: "test-id",
  url: "https://example.invalid/study", publishedOn: "2020-02", publishedOnPrecision: "MONTH",
  sourceType: "DATASET", publisher: "Synthetic publisher", retrievedOn: "2024-01-02", verificationStatus: "UNVERIFIED",
};
const { referenceLabel, doi, arxivId, url, publishedOn, publishedOnPrecision } = source;
const reference = { referenceLabel, doi, arxivId, url, publishedOn, publishedOnPrecision };
export const fullTopic = makeTopic({
  researchStatus: "UNDER_INVESTIGATION", researchStatusNote: "Synthetic research note.",
  overview: "Synthetic introduction.\n\nSecond paragraph.",
  keyProperties: [{
    key: "synthetic-property", label: "Synthetic property", unit: "m", value: 0.125, valueText: null,
    uncertainty: { plus: 0.01, minus: 0.02 }, limit: "NONE", valueKind: "MODEL_PREDICTED", evidenceLabel: "THEORETICAL",
    reference, measurementCount: 2, agreement: null,
  }, {
    key: "synthetic-text", label: "Synthetic classification", unit: null, value: null, valueText: "Synthetic class",
    uncertainty: null, limit: "NONE", valueKind: "ESTIMATED", evidenceLabel: "HYPOTHESIS",
    reference, measurementCount: 1, agreement: "SINGLE",
  }],
  discoveryTimeline: [
    { year: 2019, date: null, type: "PROPOSAL", description: "Synthetic proposal.", source: null },
    { year: 2020, date: "2020-02-01", type: "DETECTION", description: "Synthetic detection.", source: reference },
  ],
  sources: [source],
});
export const related: RelatedTopicsDto = { items: [{
  slug: "next-world", name: "Synthetic neighbor", relationshipType: "SYNTHETIC", relationshipLabel: "Synthetic relation",
  explanation: "Synthetic explanation.", source: { title: source.title, referenceLabel, doi, arxivId, url },
}] };
export const detailUrl = "*/api/v1/topics/:slug";
export const relatedUrl = "*/api/v1/topics/:slug/related";
export const emptyRelated = http.get(relatedUrl, () => HttpResponse.json({ items: [] }));
