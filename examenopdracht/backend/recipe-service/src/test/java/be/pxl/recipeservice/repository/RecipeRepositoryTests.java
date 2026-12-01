package be.pxl.recipeservice.repository;

import be.pxl.recipeservice.domain.Allergen;
import be.pxl.recipeservice.domain.Ingredient;
import be.pxl.recipeservice.domain.Recipe;
import be.pxl.recipeservice.domain.Unit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests the JPA mapping and the queries against a real MySQL in a container.
 * replace = NONE: use that container instead of an in-memory database.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class RecipeRepositoryTests {

    @Container
    @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Recipe recipe(String name, boolean onMenu, Ingredient ingredient) {
        Recipe recipe = Recipe.builder()
                .name(name)
                .description("Test")
                .prepTimeMinutes(20)
                .servings(2)
                .onMenu(onMenu)
                .build();
        recipe.getAllergens().addAll(Set.of(Allergen.MELK, Allergen.GLUTEN));
        recipe.addIngredient(ingredient, 150);
        return recipe;
    }

    @Test
    void savesARecipeWithItsAllergensAndIngredientLines() {
        Ingredient rice = ingredientRepository.save(Ingredient.builder().name("Arboriorijst").unit(Unit.GRAM).build());
        Long id = recipeRepository.save(recipe("Risotto", true, rice)).getId();
        // Clear the persistence context, so the next read really comes from MySQL.
        entityManager.flush();
        entityManager.clear();

        Recipe found = recipeRepository.findById(id).orElseThrow();

        assertThat(found.getName()).isEqualTo("Risotto");
        assertThat(found.getAllergens()).containsExactlyInAnyOrder(Allergen.MELK, Allergen.GLUTEN);
        assertThat(found.getIngredients()).hasSize(1);
        assertThat(found.getIngredients().getFirst().getIngredient().getName()).isEqualTo("Arboriorijst");
        assertThat(found.getIngredients().getFirst().getQuantity()).isEqualTo(150);
    }

    @Test
    void findByOnMenuTrue_onlyReturnsRecipesOnTheMenuSortedByName() {
        Ingredient rice = ingredientRepository.save(Ingredient.builder().name("Jasmijnrijst").unit(Unit.GRAM).build());
        recipeRepository.saveAll(List.of(
                recipe("Zalm", true, rice),
                recipe("Curry", true, rice),
                recipe("Lasagne", false, rice)));

        List<Recipe> menu = recipeRepository.findByOnMenuTrueOrderByNameAsc();

        assertThat(menu).extracting(Recipe::getName).containsExactly("Curry", "Zalm");
    }

    @Test
    void existsByNameIgnoreCase_ignoresUpperAndLowerCase() {
        ingredientRepository.save(Ingredient.builder().name("Kokosmelk").unit(Unit.MILLILITER).build());

        assertThat(ingredientRepository.existsByNameIgnoreCase("kokosMELK")).isTrue();
        assertThat(ingredientRepository.existsByNameIgnoreCase("Sojamelk")).isFalse();
    }
}
