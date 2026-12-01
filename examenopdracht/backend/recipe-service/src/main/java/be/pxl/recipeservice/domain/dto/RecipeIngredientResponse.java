package be.pxl.recipeservice.domain.dto;

import be.pxl.recipeservice.domain.RecipeIngredient;
import be.pxl.recipeservice.domain.Unit;

public record RecipeIngredientResponse(Long ingredientId, String name, Unit unit, int quantity) {

    public static RecipeIngredientResponse from(RecipeIngredient recipeIngredient) {
        return new RecipeIngredientResponse(
                recipeIngredient.getIngredient().getId(),
                recipeIngredient.getIngredient().getName(),
                recipeIngredient.getIngredient().getUnit(),
                recipeIngredient.getQuantity());
    }
}
