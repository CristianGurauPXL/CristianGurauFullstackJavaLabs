/** A recipe on this week's menu, as returned by GET /api/recipes (US1). */
export interface Recipe {
  id: number;
  name: string;
  description: string;
  prepTimeMinutes: number;
  /** Number of persons the recipe is meant for. */
  servings: number;
  allergens: string[];
}
