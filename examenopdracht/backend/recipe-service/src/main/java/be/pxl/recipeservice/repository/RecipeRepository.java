package be.pxl.recipeservice.repository;

import be.pxl.recipeservice.domain.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByOnMenuTrueOrderByNameAsc();

    List<Recipe> findAllByOrderByNameAsc();
}
