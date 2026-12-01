package be.pxl.recipeservice.service;

import be.pxl.recipeservice.domain.Ingredient;
import be.pxl.recipeservice.domain.Role;
import be.pxl.recipeservice.domain.Unit;
import be.pxl.recipeservice.domain.dto.IngredientRequest;
import be.pxl.recipeservice.domain.dto.IngredientResponse;
import be.pxl.recipeservice.exception.ConflictException;
import be.pxl.recipeservice.exception.ForbiddenException;
import be.pxl.recipeservice.repository.IngredientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngredientServiceTests {

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private IngredientService ingredientService;

    @Test
    void findAll_mapsTheIngredientsToResponses() {
        when(ingredientRepository.findAllByOrderByNameAsc()).thenReturn(List.of(
                Ingredient.builder().id(1L).name("Arboriorijst").unit(Unit.GRAM).build(),
                Ingredient.builder().id(2L).name("Ui").unit(Unit.STUK).build()));

        List<IngredientResponse> all = ingredientService.findAll();

        assertThat(all).containsExactly(
                new IngredientResponse(1L, "Arboriorijst", Unit.GRAM),
                new IngredientResponse(2L, "Ui", Unit.STUK));
    }

    @Test
    void create_savesTheTrimmedNameAndTheUnit() {
        when(ingredientRepository.existsByNameIgnoreCase("Basmatirijst")).thenReturn(false);
        when(ingredientRepository.save(any(Ingredient.class))).thenAnswer(invocation -> {
            Ingredient ingredient = invocation.getArgument(0);
            ingredient.setId(31L);
            return ingredient;
        });

        IngredientResponse response = ingredientService.create(new IngredientRequest("  Basmatirijst ", Unit.GRAM), Role.MEDEWERKER);

        ArgumentCaptor<Ingredient> captor = ArgumentCaptor.forClass(Ingredient.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Basmatirijst");
        assertThat(captor.getValue().getUnit()).isEqualTo(Unit.GRAM);
        assertThat(response).isEqualTo(new IngredientResponse(31L, "Basmatirijst", Unit.GRAM));
    }

    @Test
    void create_throwsConflictWhenTheNameAlreadyExists() {
        when(ingredientRepository.existsByNameIgnoreCase("Ui")).thenReturn(true);

        assertThatThrownBy(() -> ingredientService.create(new IngredientRequest("Ui", Unit.STUK), Role.MEDEWERKER))
                .isInstanceOf(ConflictException.class);

        verify(ingredientRepository, never()).save(any());
    }

    @Test
    void create_isForbiddenForAKlant() {
        assertThatThrownBy(() -> ingredientService.create(new IngredientRequest("Ui", Unit.STUK), Role.KLANT))
                .isInstanceOf(ForbiddenException.class);

        verify(ingredientRepository, never()).save(any());
    }
}
