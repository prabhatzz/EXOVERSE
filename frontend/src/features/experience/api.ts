import { apiGet } from "../../lib/apiClient";
import type { ExperienceDetail } from "./types";

export const EXPERIENCE_NOT_FOUND = "urn:exoverse:error:experience-not-found";

export const getExperience = (slug: string, signal?: AbortSignal) =>
  apiGet<ExperienceDetail>(`/experiences/${encodeURIComponent(slug)}`, {}, signal);
