package be.pxl.recipeservice.controller;

import be.pxl.recipeservice.domain.Allergen;
import be.pxl.recipeservice.domain.Role;
import be.pxl.recipeservice.domain.Unit;
import be.pxl.recipeservice.domain.dto.RecipeDetailResponse;
import be.pxl.recipeservice.domain.dto.RecipeIngredientResponse;
import be.pxl.recipeservice.domain.dto.RecipeRequest;
import be.pxl.recipeservice.domain.dto.RecipeResponse;
import be.pxl.recipeservice.exception.ForbiddenException;
import be.pxl.recipeservice.exception.NotFoundException;
import be.pxl.recipeservice.service.RecipeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
class RecipeControllerTests {

    private static final String VALID_BODY = """
            {
              "name": "Risotto",
              "description": "Romig",
              "prepTimeMinutes": 35,
              "servings": 2,
              "onMenu": true,
              "allergens": ["MELK"],
              "ingredients": [{ "ingredientId": 1, "quantity": 160 }]
            }
            """;

    private static final RecipeDetailResponse DETAIL = new RecipeDetailResponse(
            10L, "Risotto", "Romig", 35, 2, true, List.of(Allergen.MELK),
            List.of(new RecipeIngredientResponse(1L, "Arboriorijst", Unit.GRAM, 160)));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @Test
    void getRecipes_returnsTheWeekMenuInTheAgreedShape() throws Exception {
        when(recipeService.findMenu()).thenReturn(List.of(
                new RecipeResponse(10L, "Risotto", "Romig", 35, 2, true, List.of(Allergen.MELK, Allergen.SULFIET))));

        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Risotto"))
                .andExpect(jsonPath("$[0].prepTimeMinutes").value(35))
                .andExpect(jsonPath("$[0].servings").value(2))
                .andExpect(jsonPath("$[0].allergens[0]").value("MELK"))
                .andExpect(jsonPath("$[0].allergens[1]").value("SULFIET"));

        verify(recipeService, never()).findAll();
    }

    @Test
    void getRecipes_withAllTrue_returnsAllRecipes() throws Exception {
        when(recipeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/recipes").param("all", "true"))
                .andExpect(status().isOk());

        verify(recipeService).findAll();
        verify(recipeService, never()).findMenu();
    }

    @Test
    void getRecipe_returnsTheRecipeWithIngredients() throws Exception {
        when(recipeService.findById(10L)).thenReturn(DETAIL);

        mockMvc.perform(get("/api/recipes/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredients[0].ingredientId").value(1))
                .andExpect(jsonPath("$.ingredients[0].unit").value("GRAM"))
                .andExpect(jsonPath("$.ingredients[0].quantity").value(160));
    }

    @Test
    void getRecipe_returns404WithTheErrorObjectForAnUnknownRecipe() throws Exception {
        when(recipeService.findById(99L)).thenThrow(new NotFoundException("Recipe 99 does not exist."));

        mockMvc.perform(get("/api/recipes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Recipe 99 does not exist."))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/recipes/99"));
    }

    @Test
    void createRecipe_returns201AndPassesTheRoleFromTheHeader() throws Exception {
        when(recipeService.create(any(RecipeRequest.class), eq(Role.MEDEWERKER))).thenReturn(DETAIL);

        mockMvc.perform(post("/api/recipes")
                        .header("X-ROLE", "MEDEWERKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));

        verify(recipeService).create(any(RecipeRequest.class), eq(Role.MEDEWERKER));
    }

    @Test
    void createRecipe_returns400WithFieldErrorsForAnInvalidBodyAndDoesNotCallTheService() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .header("X-ROLE", "MEDEWERKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "description": "Romig",
                                  "prepTimeMinutes": 0,
                                  "servings": 2,
                                  "onMenu": true,
                                  "allergens": [],
                                  "ingredients": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.length()").value(3));

        verify(recipeService, never()).create(any(), any());
    }

    @Test
    void createRecipe_returns400WithFieldErrorsWhenFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .header("X-ROLE", "MEDEWERKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"name\": \"Risotto\", \"description\": \"Romig\", \"allergens\": [], \"ingredients\": [{ \"ingredientId\": 1 }] }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                // prepTimeMinutes, servings, onMenu and ingredients[0].quantity are missing.
                .andExpect(jsonPath("$.details.length()").value(4));

        verify(recipeService, never()).create(any(), any());
    }

    @Test
    void createRecipe_returns400ForAnUnknownRole() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .header("X-ROLE", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));

        verify(recipeService, never()).create(any(), any());
    }

    @Test
    void createRecipe_returns400ForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .header("X-ROLE", "MEDEWERKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"));

        verify(recipeService, never()).create(any(), any());
    }

    @Test
    void createRecipe_returns403WhenTheServiceRefusesTheRole() throws Exception {
        when(recipeService.create(any(RecipeRequest.class), eq(Role.KLANT)))
                .thenThrow(new ForbiddenException("Only a MEDEWERKER can manage recipes."));

        mockMvc.perform(post("/api/recipes")
                        .header("X-ROLE", "KLANT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void updateRecipe_returns200() throws Exception {
        when(recipeService.update(eq(10L), any(RecipeRequest.class), eq(Role.MEDEWERKER))).thenReturn(DETAIL);

        mockMvc.perform(put("/api/recipes/10")
                        .header("X-ROLE", "MEDEWERKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Risotto"));
    }
}
