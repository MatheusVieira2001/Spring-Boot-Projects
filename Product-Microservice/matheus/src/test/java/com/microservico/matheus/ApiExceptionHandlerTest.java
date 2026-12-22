package com.microservico.matheus;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.controller.ApiExceptionHandler;
import com.microservico.matheus.controller.CatalogoAdminController;
import com.microservico.matheus.service.GerenciamentoCatalogoService;

class ApiExceptionHandlerTest {
    @Test
    void linkedCategoryDeleteReturnsConflictProblemDetail() throws Exception {
        GerenciamentoCatalogoService catalogoService = mock(GerenciamentoCatalogoService.class);
        doThrow(new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Mova ou remova os produtos antes de excluir esta categoria."))
                .when(catalogoService).removerCategoria(42L);
        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new CatalogoAdminController(catalogoService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();

        mvc.perform(delete("/api/admin/categories/42"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail")
                        .value("Mova ou remova os produtos antes de excluir esta categoria."));
    }
}
