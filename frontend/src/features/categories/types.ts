/** One collection from GET /api/v1/categories. The count includes PUBLISHED topics only. */
export interface CategorySummary {
  slug: string;
  name: string;
  publishedTopicCount: number;
}

export interface CategoriesDto {
  items: CategorySummary[];
}
