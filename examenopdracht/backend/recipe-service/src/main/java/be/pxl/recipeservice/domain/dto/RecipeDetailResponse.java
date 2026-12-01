package be.pxl.recipeservice.domain.dto;

import be.pxl.recipeservice.domain.Allergen;
import be.pxl.recipeservice.domain.Recipe;

import java.util.List;

/**
 * A recipe with its ingredients. Used by the medewerker, and by order-service (Feign)
 * to calculate how much of each ingredient an order needs.
 */
public record RecipeDetailResponse(
        Long id,
        String name,
        String description,
        int prepTimeMinutes,
        int servings,
        boolean onMenu,
        List<Allergen> allergens,
        List<RecipeIngredientResponse> ingredients) {

    public static RecipeDetailResponse from(Recipe recipe) {
        return new RecipeDetailResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getDescription(),
                recipe.getPrepTimeMinutes(),
                recipe.getServings(),
                recipe.isOnMenu(),
                recipe.getAllergens().stream().sorted().toList(),
                recipe.getIngredients().stream().map(RecipeIngredientResponse::from).toList());
    }
}
