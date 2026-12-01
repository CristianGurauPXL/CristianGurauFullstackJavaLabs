package be.pxl.recipeservice.domain;

import jakarta.persistence.*;
import lombok.*;

/**
 * An ingredient that can be used in recipes. recipe-service is the owner of ingredients;
 * inventory-service refers to them by id.
 */
@Entity
@Table(name = "ingredients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Unit unit;
}
