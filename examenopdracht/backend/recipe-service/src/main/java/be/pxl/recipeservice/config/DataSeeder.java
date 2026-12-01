package be.pxl.recipeservice.config;

import be.pxl.recipeservice.domain.Allergen;
import be.pxl.recipeservice.domain.Ingredient;
import be.pxl.recipeservice.domain.Recipe;
import be.pxl.recipeservice.domain.Unit;
import be.pxl.recipeservice.repository.IngredientRepository;
import be.pxl.recipeservice.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Fills an empty database with this week's menu, so US1 works right after starting.
 * Does nothing when there are already recipes.
 *
 * The ingredients are always inserted in the same order, so on a fresh database they get
 * ids 1..30. inventory-service seeds its stock with those same ids.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;

    private final Map<String, Ingredient> ingredients = new LinkedHashMap<>();

    @Override
    @Transactional
    public void run(String... args) {
        if (recipeRepository.count() > 0) {
            return;
        }

        ingredient("Arboriorijst", Unit.GRAM);
        ingredient("Kastanjechampignons", Unit.GRAM);
        ingredient("Parmezaan", Unit.GRAM);
        ingredient("Groentebouillon", Unit.MILLILITER);
        ingredient("Ui", Unit.STUK);
        ingredient("Kipfilet", Unit.GRAM);
        ingredient("Groene currypasta", Unit.GRAM);
        ingredient("Kokosmelk", Unit.MILLILITER);
        ingredient("Jasmijnrijst", Unit.GRAM);
        ingredient("Sperziebonen", Unit.GRAM);
        ingredient("Zalmfilet", Unit.STUK);
        ingredient("Krieltjes", Unit.GRAM);
        ingredient("Zure room", Unit.MILLILITER);
        ingredient("Rode linzen", Unit.GRAM);
        ingredient("Volkoren spaghetti", Unit.GRAM);
        ingredient("Tomatenblokjes", Unit.GRAM);
        ingredient("Wortel", Unit.STUK);
        ingredient("Eieren", Unit.STUK);
        ingredient("Feta", Unit.GRAM);
        ingredient("Pitabrood", Unit.STUK);
        ingredient("Couscous", Unit.GRAM);
        ingredient("Courgette", Unit.STUK);
        ingredient("Aubergine", Unit.STUK);
        ingredient("Kikkererwten", Unit.GRAM);
        ingredient("Rundvlees", Unit.GRAM);
        ingredient("Donker bier", Unit.MILLILITER);
        ingredient("Tofu", Unit.GRAM);
        ingredient("Sushirijst", Unit.GRAM);
        ingredient("Edamame", Unit.GRAM);
        ingredient("Komkommer", Unit.STUK);

        Recipe risotto = recipe("Romige paddenstoelenrisotto",
                "Arborio met kastanjechampignons, Parmezaan en verse tijm.", 35, 2,
                Set.of(Allergen.MELK, Allergen.SELDERIJ, Allergen.SULFIET));
        line(risotto, "Arboriorijst", 160);
        line(risotto, "Kastanjechampignons", 250);
        line(risotto, "Parmezaan", 40);
        line(risotto, "Groentebouillon", 600);
        line(risotto, "Ui", 1);

        Recipe curry = recipe("Thaise groene curry met kip",
                "Kip, sperziebonen en paprika in kokosmelk, met jasmijnrijst.", 30, 2,
                Set.of(Allergen.VIS, Allergen.SCHAALDIEREN));
        line(curry, "Kipfilet", 300);
        line(curry, "Groene currypasta", 50);
        line(curry, "Kokosmelk", 400);
        line(curry, "Jasmijnrijst", 150);
        line(curry, "Sperziebonen", 200);

        Recipe zalm = recipe("Zalm met krieltjes en dillesaus",
                "Ovengebakken zalm, geroosterde krieltjes en een frisse dillesaus.", 25, 2,
                Set.of(Allergen.VIS, Allergen.MELK, Allergen.MOSTERD));
        line(zalm, "Zalmfilet", 2);
        line(zalm, "Krieltjes", 400);
        line(zalm, "Zure room", 100);

        Recipe bolognese = recipe("Vegetarische linzenbolognese",
                "Rode linzen, wortel en tomaat met volkoren spaghetti.", 30, 4,
                Set.of(Allergen.GLUTEN, Allergen.SELDERIJ));
        line(bolognese, "Rode linzen", 250);
        line(bolognese, "Volkoren spaghetti", 350);
        line(bolognese, "Tomatenblokjes", 800);
        line(bolognese, "Wortel", 2);
        line(bolognese, "Ui", 1);

        Recipe shakshuka = recipe("Shakshuka met feta",
                "Eieren gepocheerd in een pittige tomatensaus, met feta en pitabrood.", 20, 2,
                Set.of(Allergen.EIEREN, Allergen.MELK, Allergen.GLUTEN));
        line(shakshuka, "Eieren", 4);
        line(shakshuka, "Tomatenblokjes", 400);
        line(shakshuka, "Feta", 100);
        line(shakshuka, "Pitabrood", 2);
        line(shakshuka, "Ui", 1);

        Recipe couscous = recipe("Ovengeroosterde groenten met couscous",
                "Courgette, aubergine en kikkererwten met citroen en munt.", 40, 4,
                Set.of(Allergen.GLUTEN, Allergen.SESAMZAAD));
        line(couscous, "Couscous", 300);
        line(couscous, "Courgette", 2);
        line(couscous, "Aubergine", 1);
        line(couscous, "Kikkererwten", 400);

        Recipe stoofvlees = recipe("Stoofvlees op grootmoeders wijze",
                "Rundvlees gestoofd in donker bier, met frietjes en appelmoes.", 60, 4,
                Set.of(Allergen.GLUTEN, Allergen.MOSTERD, Allergen.SELDERIJ));
        line(stoofvlees, "Rundvlees", 800);
        line(stoofvlees, "Donker bier", 330);
        line(stoofvlees, "Ui", 2);

        Recipe poke = recipe("Poké bowl met tofu",
                "Gemarineerde tofu, edamame, komkommer en sushirijst.", 20, 2,
                Set.of());
        line(poke, "Tofu", 300);
        line(poke, "Sushirijst", 150);
        line(poke, "Edamame", 150);
        line(poke, "Komkommer", 1);

        recipeRepository.saveAll(List.of(risotto, curry, zalm, bolognese, shakshuka, couscous, stoofvlees, poke));
        log.info("Seeded {} ingredients and {} recipes", ingredients.size(), recipeRepository.count());
    }

    private void ingredient(String name, Unit unit) {
        ingredients.put(name, ingredientRepository.save(Ingredient.builder().name(name).unit(unit).build()));
    }

    private Recipe recipe(String name, String description, int prepTimeMinutes, int servings, Set<Allergen> allergens) {
        Recipe recipe = Recipe.builder()
                .name(name)
                .description(description)
                .prepTimeMinutes(prepTimeMinutes)
                .servings(servings)
                .onMenu(true)
                .build();
        recipe.getAllergens().addAll(allergens);
        return recipe;
    }

    private void line(Recipe recipe, String ingredientName, int quantity) {
        recipe.addIngredient(ingredients.get(ingredientName), quantity);
    }
}
