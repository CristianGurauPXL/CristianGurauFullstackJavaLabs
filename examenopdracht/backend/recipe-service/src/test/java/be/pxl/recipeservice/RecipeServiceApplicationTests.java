package be.pxl.recipeservice;

import be.pxl.recipeservice.repository.IngredientRepository;
import be.pxl.recipeservice.repository.RecipeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

/** Starts the whole application against a real MySQL in a container (Docker must be running). */
@SpringBootTest
@Testcontainers
class RecipeServiceApplicationTests {

    @Container
    @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Test
    void startsAndSeedsTheWeekMenuIntoAnEmptyDatabase() {
        assertThat(recipeRepository.findByOnMenuTrueOrderByNameAsc()).hasSize(8);
        assertThat(ingredientRepository.count()).isEqualTo(30);
        // inventory-service relies on these ids, so the first ingredient must get id 1.
        assertThat(ingredientRepository.findById(1L).orElseThrow().getName()).isEqualTo("Arboriorijst");
    }
}
