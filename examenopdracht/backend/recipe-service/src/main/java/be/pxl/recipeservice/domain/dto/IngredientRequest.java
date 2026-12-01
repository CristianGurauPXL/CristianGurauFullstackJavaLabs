package be.pxl.recipeservice.domain.dto;

import be.pxl.recipeservice.domain.Unit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record IngredientRequest(
        @NotBlank String name,
        @NotNull Unit unit) {
}
