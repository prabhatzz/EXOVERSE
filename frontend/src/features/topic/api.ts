import { apiGet } from "../../lib/apiClient";
import type { RelatedTopicsDto, TopicDetail } from "./types";

export const isValidSlug = (slug: string) => /^[a-z0-9-]{1,120}$/.test(slug);
/** The most the API returns (Blueprint v0.3 section 7). Its default of 10 would leave the others out silently. */
const RELATED_LIMIT = 25;
const topicPath = (slug: string) => `/topics/${encodeURIComponent(slug)}`;

export const getTopic = (slug: string, signal?: AbortSignal) =>
  apiGet<TopicDetail>(topicPath(slug), {}, signal);
export const getRelatedTopics = (slug: string, signal?: AbortSignal) =>
  apiGet<RelatedTopicsDto>(`${topicPath(slug)}/related`, { limit: RELATED_LIMIT }, signal);
