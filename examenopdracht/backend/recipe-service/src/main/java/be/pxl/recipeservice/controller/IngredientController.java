package be.pxl.recipeservice.controller;

import be.pxl.recipeservice.domain.Role;
import be.pxl.recipeservice.domain.dto.IngredientRequest;
import be.pxl.recipeservice.domain.dto.IngredientResponse;
import be.pxl.recipeservice.service.IngredientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public List<IngredientResponse> findAll() {
        return ingredientService.findAll();
    }

    @PostMapping
    public ResponseEntity<IngredientResponse> create(
            @RequestHeader(value = Role.HEADER, required = false) Role role,
            @Valid @RequestBody IngredientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredientService.create(request, role));
    }
}
