package be.pxl.recipeservice.domain.dto;

import be.pxl.recipeservice.domain.Ingredient;
import be.pxl.recipeservice.domain.Unit;

public record IngredientResponse(Long id, String name, Unit unit) {

    public static IngredientResponse from(Ingredient ingredient) {
        return new IngredientResponse(ingredient.getId(), ingredient.getName(), ingredient.getUnit());
    }
}
