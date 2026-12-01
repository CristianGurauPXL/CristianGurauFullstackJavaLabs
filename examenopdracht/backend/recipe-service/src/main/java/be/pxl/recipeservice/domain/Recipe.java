package be.pxl.recipeservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A recipe. Only recipes with onMenu = true are on this week's menu (US1).
 * No @Data on purpose: its equals/hashCode/toString would follow the recipe <-> ingredient relation.
 */
@Entity
@Table(name = "recipes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    private int prepTimeMinutes;

    /** Number of persons the quantities of this recipe are meant for. */
    private int servings;

    private boolean onMenu;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_allergens", joinColumns = @JoinColumn(name = "recipe_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "allergen")
    @Builder.Default
    private Set<Allergen> allergens = new HashSet<>();

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    public void addIngredient(Ingredient ingredient, int quantity) {
        ingredients.add(RecipeIngredient.builder()
                .recipe(this)
                .ingredient(ingredient)
                .quantity(quantity)
                .build());
    }
}
