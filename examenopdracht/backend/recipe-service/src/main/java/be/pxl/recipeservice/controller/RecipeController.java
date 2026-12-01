package be.pxl.recipeservice.controller;

import be.pxl.recipeservice.domain.Role;
import be.pxl.recipeservice.domain.dto.RecipeDetailResponse;
import be.pxl.recipeservice.domain.dto.RecipeRequest;
import be.pxl.recipeservice.domain.dto.RecipeResponse;
import be.pxl.recipeservice.service.RecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** HTTP only: validates the input and returns the right status code. The logic lives in RecipeService. */
@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    /** US1: GET /api/recipes gives the week menu; ?all=true also the recipes that are not on the menu. */
    @GetMapping
    public List<RecipeResponse> findRecipes(@RequestParam(defaultValue = "false") boolean all) {
        return all ? recipeService.findAll() : recipeService.findMenu();
    }

    @GetMapping("/{id}")
    public RecipeDetailResponse findById(@PathVariable Long id) {
        return recipeService.findById(id);
    }

    @PostMapping
    public ResponseEntity<RecipeDetailResponse> create(
            @RequestHeader(value = Role.HEADER, required = false) Role role,
            @Valid @RequestBody RecipeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recipeService.create(request, role));
    }

    @PutMapping("/{id}")
    public RecipeDetailResponse update(
            @PathVariable Long id,
            @RequestHeader(value = Role.HEADER, required = false) Role role,
            @Valid @RequestBody RecipeRequest request) {
        return recipeService.update(id, request, role);
    }
}
