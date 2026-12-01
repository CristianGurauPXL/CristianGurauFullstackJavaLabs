package be.pxl.recipeservice.repository;

import be.pxl.recipeservice.domain.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<Ingredient> findAllByOrderByNameAsc();
}
