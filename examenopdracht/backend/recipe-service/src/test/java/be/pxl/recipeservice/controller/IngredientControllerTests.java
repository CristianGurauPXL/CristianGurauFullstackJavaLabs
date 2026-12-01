package be.pxl.recipeservice.controller;

import be.pxl.recipeservice.domain.Role;
import be.pxl.recipeservice.domain.Unit;
import be.pxl.recipeservice.domain.dto.IngredientRequest;
import be.pxl.recipeservice.domain.dto.IngredientResponse;
import be.pxl.recipeservice.exception.ConflictException;
import be.pxl.recipeservice.service.IngredientService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngredientController.class)
class IngredientControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredientService ingredientService;

    @Test
    void getIngredients_returns200WithTheList() throws Exception {
        when(ingredientService.findAll()).thenReturn(List.of(new IngredientResponse(1L, "Arboriorijst", Unit.GRAM)));

        mockMvc.perform(get("/api/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Arboriorijst"))
                .andExpect(jsonPath("$[0].unit").value("GRAM"));
    }

    @Test
    void createIngredient_returns201() throws Exception {
        when(ingredientService.create(any(IngredientRequest.class), eq(Role.MEDEWERKER)))
                .thenReturn(new IngredientResponse(31L, "Basmatirijst", Unit.GRAM));

        mockMvc.perform(post("/api/ingredients")
                        .header("X-ROLE", "MEDEWERKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"name\": \"Basmatirijst\", \"unit\": \"GRAM\" }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(31));
    }

    @Test
    void createIngredient_returns400WithoutUnitAndDoesNotCallTheService() throws Exception {
        mockMvc.perform(post("/api/ingredients")
                        .header("X-ROLE", "MEDEWERKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"name\": \"Basmatirijst\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("unit"));

        verify(ingredientService, never()).create(any(), any());
    }

    @Test
    void createIngredient_returns409ForADuplicateName() throws Exception {
        when(ingredientService.create(any(IngredientRequest.class), eq(Role.MEDEWERKER)))
                .thenThrow(new ConflictException("An ingredient called 'Ui' already exists."));

        mockMvc.perform(post("/api/ingredients")
                        .header("X-ROLE", "MEDEWERKER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"name\": \"Ui\", \"unit\": \"STUK\" }"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }
}
