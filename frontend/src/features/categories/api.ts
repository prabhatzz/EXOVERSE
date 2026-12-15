import { apiGet } from "../../lib/apiClient";
import type { CategoriesDto } from "./types";

export const getCategories = (signal?: AbortSignal) => apiGet<CategoriesDto>("/categories", {}, signal);
