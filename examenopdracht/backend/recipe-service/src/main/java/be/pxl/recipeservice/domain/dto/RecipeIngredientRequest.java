package be.pxl.recipeservice.domain.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RecipeIngredientRequest(
        @NotNull Long ingredientId,
        @NotNull @Positive Integer quantity) {
}
