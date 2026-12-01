package be.pxl.recipeservice.service;

import be.pxl.recipeservice.domain.Ingredient;
import be.pxl.recipeservice.domain.Role;
import be.pxl.recipeservice.domain.dto.IngredientRequest;
import be.pxl.recipeservice.domain.dto.IngredientResponse;
import be.pxl.recipeservice.exception.ConflictException;
import be.pxl.recipeservice.exception.ForbiddenException;
import be.pxl.recipeservice.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngredientService {

    private final IngredientRepository ingredientRepository;

    public List<IngredientResponse> findAll() {
        return ingredientRepository.findAllByOrderByNameAsc().stream()
                .map(IngredientResponse::from)
                .toList();
    }

    @Transactional
    public IngredientResponse create(IngredientRequest request, Role role) {
        if (role != Role.MEDEWERKER) {
            throw new ForbiddenException("Only a MEDEWERKER can manage ingredients.");
        }
        String name = request.name().trim();
        if (ingredientRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("An ingredient called '" + name + "' already exists.");
        }
        Ingredient saved = ingredientRepository.save(Ingredient.builder()
                .name(name)
                .unit(request.unit())
                .build());
        return IngredientResponse.from(saved);
    }
}
