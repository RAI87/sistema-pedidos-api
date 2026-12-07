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
class RaizApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void raizMostraNomeEEndpoints() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("sistema-pedidos-api"))
                .andExpect(jsonPath("$.versao").value("1.0.0"))
                .andExpect(jsonPath("$.endpoints").isArray())
                .andExpect(jsonPath("$.endpoints.length()").value(10))
                .andExpect(jsonPath("$.repositorio")
                        .value("https://github.com/RAI87/sistema-pedidos-api"));
    }

    @Test
    void raizNaoCaiNaWhitelabel() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.erro").doesNotExist());
    }
}
