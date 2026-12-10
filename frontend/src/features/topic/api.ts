import { apiGet } from "../../lib/apiClient";
import type { RelatedTopicsDto, TopicDetail } from "./types";

export const isValidSlug = (slug: string) => /^[a-z0-9-]{1,120}$/.test(slug);
const topicPath = (slug: string) => `/topics/${encodeURIComponent(slug)}`;

export const getTopic = (slug: string, signal?: AbortSignal) =>
  apiGet<TopicDetail>(topicPath(slug), {}, signal);
export const getRelatedTopics = (slug: string, signal?: AbortSignal) =>
  apiGet<RelatedTopicsDto>(`${topicPath(slug)}/related`, {}, signal);
