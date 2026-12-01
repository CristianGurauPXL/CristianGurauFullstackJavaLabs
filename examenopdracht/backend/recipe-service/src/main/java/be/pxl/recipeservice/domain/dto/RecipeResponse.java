package be.pxl.recipeservice.domain.dto;

import be.pxl.recipeservice.domain.Allergen;
import be.pxl.recipeservice.domain.Recipe;

import java.util.List;

/** A recipe as shown on the week menu (US1). The ingredients are left out on purpose. */
public record RecipeResponse(
        Long id,
        String name,
        String description,
        int prepTimeMinutes,
        int servings,
        boolean onMenu,
        List<Allergen> allergens) {

    public static RecipeResponse from(Recipe recipe) {
        return new RecipeResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getDescription(),
                recipe.getPrepTimeMinutes(),
                recipe.getServings(),
                recipe.isOnMenu(),
                recipe.getAllergens().stream().sorted().toList());
    }
}
