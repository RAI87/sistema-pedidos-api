package com.raimu.pedidos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @BeforeEach
    void limparSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loginValidoDevolveAcessoERefresh() throws Exception {
        JsonNode resposta = login("admin", "admin123");

        assertTrue(resposta.has("accessToken"));
        assertTrue(resposta.has("refreshToken"));
        assertEquals("Bearer", resposta.get("tokenType").asText());
        assertEquals("ADMIN", resposta.get("papel").asText());
        assertTrue(resposta.get("expiraEmSegundos").asLong() > 0);
    }

    @Test
    void loginComSenhaErradaRetorna401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"admin\", \"senha\": \"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("usuário ou senha inválidos"));
    }

    @Test
    void loginComUsuarioDesconhecidoRetornaAMesmaMensagem() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"ninguem\", \"senha\": \"qualquer\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("usuário ou senha inválidos"));
    }

    @Test
    void acessoSemTokenRetorna401() throws Exception {
        mvc.perform(get("/api/produtos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void acessoComTokenValidoRetorna200() throws Exception {
        String token = login("admin", "admin123").get("accessToken").asText();

        mvc.perform(get("/api/produtos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void acessoComTokenFalsoRetorna401() throws Exception {
        mvc.perform(get("/api/produtos")
                        .header("Authorization", "Bearer token-de-mentira"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshComTokenDeRefreshDevolveNovoAcesso() throws Exception {
        JsonNode login = login("operador", "operador123");
        String refresh = login.get("refreshToken").asText();

        MvcResult renovado = mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.papel").value("USER"))
                .andReturn();

        String novoAcesso = ler(renovado).get("accessToken").asText();
        assertFalse(novoAcesso.isEmpty());

        mvc.perform(get("/api/produtos")
                        .header("Authorization", "Bearer " + novoAcesso))
                .andExpect(status().isOk());
    }

    @Test
    void refreshComTokenDeAcessoRetorna401() throws Exception {
        String acesso = login("admin", "admin123").get("accessToken").asText();

        mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"" + acesso + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenComPayloadAlteradoRetorna401() throws Exception {
        String token = login("operador", "operador123").get("accessToken").asText();
        String hackeado = trocarPapel(token, "USER", "ADMIN");

        mvc.perform(get("/api/produtos")
                        .header("Authorization", "Bearer " + hackeado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteSemTokenRetorna401() throws Exception {
        mvc.perform(delete("/api/produtos/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteComPapelUserRetorna403() throws Exception {
        long produtoId = criarProdutoComAdmin();
        String token = login("operador", "operador123").get("accessToken").asText();

        mvc.perform(delete("/api/produtos/" + produtoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void deleteComPapelAdminRetorna204() throws Exception {
        long produtoId = criarProdutoComAdmin();
        String token = login("admin", "admin123").get("accessToken").asText();

        mvc.perform(delete("/api/produtos/" + produtoId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    private long criarProdutoComAdmin() throws Exception {
        String token = login("admin", "admin123").get("accessToken").asText();
        MvcResult criado = mvc.perform(post("/api/produtos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Teclado\", \"preco\": 120.00, \"estoque\": 3}"))
                .andExpect(status().isCreated())
                .andReturn();
        return ler(criado).get("id").asLong();
    }

    private JsonNode login(String username, String senha) throws Exception {
        MvcResult resultado = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"" + username + "\", \"senha\": \"" + senha
                                + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return ler(resultado);
    }

    private String trocarPapel(String token, String de, String para) {
        String[] partes = token.split("\\.");
        String payload = new String(
                java.util.Base64.getUrlDecoder().decode(partes[1]),
                java.nio.charset.StandardCharsets.UTF_8);
        String alterado = payload.replace(de, para);
        String novoPayload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(alterado.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return partes[0] + "." + novoPayload + "." + partes[2];
    }

    private JsonNode ler(MvcResult resultado) throws Exception {
        return mapper.readTree(resultado.getResponse().getContentAsString(
                java.nio.charset.StandardCharsets.UTF_8));
    }
}
