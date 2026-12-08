package com.raimu.pedidos.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SwaggerApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void apiDocsAbreComTituloEVersao() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value("3.1.0"))
                .andExpect(jsonPath("$.info.title").value("Sistema de Pedidos API"))
                .andExpect(jsonPath("$.info.version").value("1.0.0"));
    }

    @Test
    void apiDocsTemOsTresGruposDeEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths./api/clientes.get").exists())
                .andExpect(jsonPath("$.paths./api/produtos.get").exists())
                .andExpect(jsonPath("$.paths./api/pedidos.post").exists())
                .andExpect(jsonPath("$.paths./api/pedidos/{id}/pagar.post").exists());
    }

    @Test
    void swaggerUiRedireciona() throws Exception {
        mvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void docsDescrevemMaquinaDeEstados() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags[?(@.name == 'Pedidos')].description")
                        .value(org.hamcrest.Matchers.hasItem(
                                org.hamcrest.Matchers.containsString("máquina de estados"))));
    }
}
