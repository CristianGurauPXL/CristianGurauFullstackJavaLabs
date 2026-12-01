package be.pxl.recipeservice.domain;

import jakarta.persistence.*;
import lombok.*;

/** How much of one ingredient a recipe needs, for the recipe's own number of servings. */
@Entity
@Table(name = "recipe_ingredients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Recipe recipe;

    @ManyToOne(optional = false)
    private Ingredient ingredient;

    /** Quantity in the unit of the ingredient, for {@link Recipe#getServings()} persons. */
    private int quantity;
}
