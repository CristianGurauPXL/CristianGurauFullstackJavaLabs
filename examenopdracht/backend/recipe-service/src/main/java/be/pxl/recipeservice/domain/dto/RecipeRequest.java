package be.pxl.recipeservice.domain.dto;

import be.pxl.recipeservice.domain.Allergen;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.Set;

/**
 * Body to create or change a recipe (medewerker).
 * Integer/Boolean instead of int/boolean: a missing field then becomes a validation error
 * ("must not be null") instead of a body that cannot be read at all.
 */
public record RecipeRequest(
        @NotBlank String name,
        @NotBlank String description,
        @NotNull @Positive Integer prepTimeMinutes,
        @NotNull @Positive Integer servings,
        @NotNull Boolean onMenu,
        @NotNull Set<Allergen> allergens,
        @NotEmpty List<@Valid RecipeIngredientRequest> ingredients) {
}
