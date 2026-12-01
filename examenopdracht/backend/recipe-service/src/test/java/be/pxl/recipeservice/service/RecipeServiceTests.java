package be.pxl.recipeservice.service;

import be.pxl.recipeservice.domain.Allergen;
import be.pxl.recipeservice.domain.Ingredient;
import be.pxl.recipeservice.domain.Recipe;
import be.pxl.recipeservice.domain.Role;
import be.pxl.recipeservice.domain.Unit;
import be.pxl.recipeservice.domain.dto.RecipeDetailResponse;
import be.pxl.recipeservice.domain.dto.RecipeIngredientRequest;
import be.pxl.recipeservice.domain.dto.RecipeRequest;
import be.pxl.recipeservice.domain.dto.RecipeResponse;
import be.pxl.recipeservice.exception.ForbiddenException;
import be.pxl.recipeservice.exception.NotFoundException;
import be.pxl.recipeservice.repository.IngredientRepository;
import be.pxl.recipeservice.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTests {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private RecipeService recipeService;

    private Ingredient arborio;
    private Recipe risotto;

    @BeforeEach
    void setUp() {
        arborio = Ingredient.builder().id(1L).name("Arboriorijst").unit(Unit.GRAM).build();
        risotto = Recipe.builder()
                .id(10L)
                .name("Risotto")
                .description("Romig")
                .prepTimeMinutes(35)
                .servings(2)
                .onMenu(true)
                .build();
        risotto.getAllergens().addAll(Set.of(Allergen.SULFIET, Allergen.MELK));
        risotto.addIngredient(arborio, 160);
    }

    private RecipeRequest request(Long ingredientId, int quantity) {
        return new RecipeRequest("Risotto", "Romig", 35, 2, true,
                Set.of(Allergen.MELK), List.of(new RecipeIngredientRequest(ingredientId, quantity)));
    }

    @Test
    void findMenu_returnsTheRecipesOnTheMenuWithSortedAllergens() {
        when(recipeRepository.findByOnMenuTrueOrderByNameAsc()).thenReturn(List.of(risotto));

        List<RecipeResponse> menu = recipeService.findMenu();

        assertThat(menu).hasSize(1);
        RecipeResponse response = menu.getFirst();
        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.name()).isEqualTo("Risotto");
        assertThat(response.prepTimeMinutes()).isEqualTo(35);
        assertThat(response.servings()).isEqualTo(2);
        // Sorted in the order of the enum, so the frontend always gets the same order.
        assertThat(response.allergens()).containsExactly(Allergen.MELK, Allergen.SULFIET);
    }

    @Test
    void findAll_alsoAsksForRecipesThatAreNotOnTheMenu() {
        Recipe offMenu = Recipe.builder().id(11L).name("Lasagne").onMenu(false).build();
        when(recipeRepository.findAllByOrderByNameAsc()).thenReturn(List.of(offMenu, risotto));

        List<RecipeResponse> all = recipeService.findAll();

        assertThat(all).extracting(RecipeResponse::name).containsExactly("Lasagne", "Risotto");
        assertThat(all.getFirst().onMenu()).isFalse();
    }

    @Test
    void findById_returnsTheRecipeWithItsIngredients() {
        when(recipeRepository.findById(10L)).thenReturn(Optional.of(risotto));

        RecipeDetailResponse detail = recipeService.findById(10L);

        assertThat(detail.ingredients()).hasSize(1);
        assertThat(detail.ingredients().getFirst().ingredientId()).isEqualTo(1L);
        assertThat(detail.ingredients().getFirst().name()).isEqualTo("Arboriorijst");
        assertThat(detail.ingredients().getFirst().unit()).isEqualTo(Unit.GRAM);
        assertThat(detail.ingredients().getFirst().quantity()).isEqualTo(160);
    }

    @Test
    void findById_throwsNotFoundForAnUnknownRecipe() {
        when(recipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> recipeService.findById(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_savesTheRecipeWithItsIngredients() {
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(arborio));
        when(recipeRepository.save(any(Recipe.class))).thenAnswer(invocation -> invocation.getArgument(0));

        recipeService.create(request(1L, 200), Role.MEDEWERKER);

        ArgumentCaptor<Recipe> captor = ArgumentCaptor.forClass(Recipe.class);
        verify(recipeRepository).save(captor.capture());
        Recipe saved = captor.getValue();
        assertThat(saved.getName()).isEqualTo("Risotto");
        assertThat(saved.getServings()).isEqualTo(2);
        assertThat(saved.isOnMenu()).isTrue();
        assertThat(saved.getAllergens()).containsExactly(Allergen.MELK);
        assertThat(saved.getIngredients()).hasSize(1);
        assertThat(saved.getIngredients().getFirst().getIngredient()).isSameAs(arborio);
        assertThat(saved.getIngredients().getFirst().getQuantity()).isEqualTo(200);
        // The line must point back to its recipe, otherwise JPA cannot store the relation.
        assertThat(saved.getIngredients().getFirst().getRecipe()).isSameAs(saved);
    }

    @Test
    void create_isForbiddenForAKlantAndSavesNothing() {
        assertThatThrownBy(() -> recipeService.create(request(1L, 200), Role.KLANT))
                .isInstanceOf(ForbiddenException.class);

        verify(recipeRepository, never()).save(any());
    }

    @Test
    void create_isForbiddenWithoutARole() {
        assertThatThrownBy(() -> recipeService.create(request(1L, 200), null))
                .isInstanceOf(ForbiddenException.class);

        verify(recipeRepository, never()).save(any());
    }

    @Test
    void create_throwsNotFoundForAnUnknownIngredientAndSavesNothing() {
        when(ingredientRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> recipeService.create(request(42L, 100), Role.MEDEWERKER))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("42");

        verify(recipeRepository, never()).save(any());
    }

    @Test
    void update_replacesTheFieldsAndTheIngredientLines() {
        Ingredient rice = Ingredient.builder().id(2L).name("Jasmijnrijst").unit(Unit.GRAM).build();
        when(recipeRepository.findById(10L)).thenReturn(Optional.of(risotto));
        when(ingredientRepository.findById(2L)).thenReturn(Optional.of(rice));
        when(recipeRepository.save(any(Recipe.class))).thenAnswer(invocation -> invocation.getArgument(0));
        RecipeRequest changed = new RecipeRequest("Risotto deluxe", "Nog romiger", 40, 4, false,
                Set.of(), List.of(new RecipeIngredientRequest(2L, 300)));

        recipeService.update(10L, changed, Role.MEDEWERKER);

        ArgumentCaptor<Recipe> captor = ArgumentCaptor.forClass(Recipe.class);
        verify(recipeRepository).save(captor.capture());
        Recipe saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(10L);
        assertThat(saved.getName()).isEqualTo("Risotto deluxe");
        assertThat(saved.getServings()).isEqualTo(4);
        assertThat(saved.isOnMenu()).isFalse();
        assertThat(saved.getAllergens()).isEmpty();
        // The old arborio line is gone, only the new line is left.
        assertThat(saved.getIngredients()).hasSize(1);
        assertThat(saved.getIngredients().getFirst().getIngredient()).isSameAs(rice);
        assertThat(saved.getIngredients().getFirst().getQuantity()).isEqualTo(300);
    }

    @Test
    void update_throwsNotFoundForAnUnknownRecipe() {
        when(recipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> recipeService.update(99L, request(1L, 100), Role.MEDEWERKER))
                .isInstanceOf(NotFoundException.class);

        verify(recipeRepository, never()).save(any());
    }

    @Test
    void update_isForbiddenForAChauffeur() {
        assertThatThrownBy(() -> recipeService.update(10L, request(1L, 100), Role.CHAUFFEUR))
                .isInstanceOf(ForbiddenException.class);

        verify(recipeRepository, never()).findById(any());
        verify(recipeRepository, never()).save(any());
    }
}
