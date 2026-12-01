package be.pxl.recipeservice.service;

import be.pxl.recipeservice.domain.Ingredient;
import be.pxl.recipeservice.domain.Recipe;
import be.pxl.recipeservice.domain.Role;
import be.pxl.recipeservice.domain.dto.RecipeDetailResponse;
import be.pxl.recipeservice.domain.dto.RecipeIngredientRequest;
import be.pxl.recipeservice.domain.dto.RecipeRequest;
import be.pxl.recipeservice.domain.dto.RecipeResponse;
import be.pxl.recipeservice.exception.ForbiddenException;
import be.pxl.recipeservice.exception.NotFoundException;
import be.pxl.recipeservice.repository.IngredientRepository;
import be.pxl.recipeservice.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Business logic for recipes. Knows nothing about HTTP; works with DTOs on the outside. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;

    /** US1: the recipes on this week's menu. */
    public List<RecipeResponse> findMenu() {
        return recipeRepository.findByOnMenuTrueOrderByNameAsc().stream()
                .map(RecipeResponse::from)
                .toList();
    }

    /** All recipes, also the ones that are not on the menu (medewerker). */
    public List<RecipeResponse> findAll() {
        return recipeRepository.findAllByOrderByNameAsc().stream()
                .map(RecipeResponse::from)
                .toList();
    }

    /** One recipe with its ingredients. Also used by order-service to calculate the stock it needs. */
    public RecipeDetailResponse findById(Long id) {
        return RecipeDetailResponse.from(getRecipe(id));
    }

    @Transactional
    public RecipeDetailResponse create(RecipeRequest request, Role role) {
        requireMedewerker(role);
        Recipe recipe = new Recipe();
        apply(request, recipe);
        return RecipeDetailResponse.from(recipeRepository.save(recipe));
    }

    @Transactional
    public RecipeDetailResponse update(Long id, RecipeRequest request, Role role) {
        requireMedewerker(role);
        Recipe recipe = getRecipe(id);
        apply(request, recipe);
        return RecipeDetailResponse.from(recipeRepository.save(recipe));
    }

    private void apply(RecipeRequest request, Recipe recipe) {
        recipe.setName(request.name());
        recipe.setDescription(request.description());
        recipe.setPrepTimeMinutes(request.prepTimeMinutes());
        recipe.setServings(request.servings());
        recipe.setOnMenu(request.onMenu());
        recipe.getAllergens().clear();
        recipe.getAllergens().addAll(request.allergens());

        // orphanRemoval: the old ingredient lines are deleted when they leave the list.
        recipe.getIngredients().clear();
        for (RecipeIngredientRequest line : request.ingredients()) {
            Ingredient ingredient = ingredientRepository.findById(line.ingredientId())
                    .orElseThrow(() -> new NotFoundException("Ingredient " + line.ingredientId() + " does not exist."));
            recipe.addIngredient(ingredient, line.quantity());
        }
    }

    private Recipe getRecipe(Long id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recipe " + id + " does not exist."));
    }

    private void requireMedewerker(Role role) {
        if (role != Role.MEDEWERKER) {
            throw new ForbiddenException("Only a MEDEWERKER can manage recipes.");
        }
    }
}
