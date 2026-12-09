package com.raimu.pedidos.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.raimu.pedidos.model.PapelUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private JwtService jwt;

    @BeforeEach
    void configurar() {
        jwt = new JwtService("segredo-de-teste-suficientemente-longo-para-hs256-0123456789",
                15, 12);
    }

    @Test
    void tokenValidoERecuperado() {
        String token = jwt.gerarTokenAcesso("admin", PapelUsuario.ADMIN);

        assertTrue(jwt.valido(token, JwtService.TIPO_ACESSO));
        assertEquals("admin", jwt.extrairUsername(token));
        assertEquals("ADMIN", jwt.extrairPapel(token));
    }

    @Test
    void tokenDeRefreshNaoServeParaAcesso() {
        String refresh = jwt.gerarTokenRefresh("admin", PapelUsuario.ADMIN);

        assertTrue(jwt.valido(refresh, JwtService.TIPO_REFRESH));
        assertFalse(jwt.valido(refresh, JwtService.TIPO_ACESSO));
    }

    @Test
    void tokenAssinadoPorOutraChaveERejeitado() {
        JwtService intruso = new JwtService(
                "outra-chave-completamente-diferente-0987654321-abcdef", 15, 12);

        String token = intruso.gerarTokenAcesso("admin", PapelUsuario.ADMIN);

        assertFalse(jwt.valido(token, JwtService.TIPO_ACESSO));
    }

    @Test
    void tentativaDeEscaladaDePapelERejeitado() {
        String token = jwt.gerarTokenAcesso("operador", PapelUsuario.USER);
        String hackeado = trocarPapel(token, "USER", "ADMIN");

        assertFalse(jwt.valido(hackeado, JwtService.TIPO_ACESSO),
                "token com papel alterado no payload deveria ser rejeitado");
    }

    @Test
    void tokenComUmCaractereRemovidoERejeitado() {
        String token = jwt.gerarTokenAcesso("admin", PapelUsuario.ADMIN);
        String semUltimo = token.substring(0, token.length() - 1);

        assertFalse(jwt.valido(semUltimo, JwtService.TIPO_ACESSO),
                "token com assinatura cortada deveria ser rejeitado");
    }

    @Test
    void tokenDeAcessoFalsoERejeitado() {
        assertFalse(jwt.valido("token-de-mentira", JwtService.TIPO_ACESSO));
        assertFalse(jwt.valido("", JwtService.TIPO_ACESSO));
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
}
