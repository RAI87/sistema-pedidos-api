package com.raimu.pedidos.security;

import com.raimu.pedidos.model.PapelUsuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public static final String TIPO_ACESSO = "acesso";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey chave;
    private final long expiracaoAcessoMs;
    private final long expiracaoRefreshMs;

    public JwtService(
            @Value("${jwt.secret}") String segredo,
            @Value("${jwt.expiracao-minutos:15}") long minutosAcesso,
            @Value("${jwt.expiracao-refresh-horas:12}") long horasRefresh) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoAcessoMs = minutosAcesso * 60_000;
        this.expiracaoRefreshMs = horasRefresh * 3_600_000;
    }

    public String gerarTokenAcesso(String username, PapelUsuario papel) {
        return gerar(username, papel, TIPO_ACESSO, expiracaoAcessoMs);
    }

    public String gerarTokenRefresh(String username, PapelUsuario papel) {
        return gerar(username, papel, TIPO_REFRESH, expiracaoRefreshMs);
    }

    private String gerar(String username, PapelUsuario papel, String tipo, long expiracaoMs) {
        Date agora = new Date();
        return Jwts.builder()
                .subject(username)
                .claim("papel", papel.name())
                .claim("tipo", tipo)
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + expiracaoMs))
                .signWith(chave)
                .compact();
    }

    public Claims lerClaims(String token) {
        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean valido(String token, String tipoEsperado) {
        try {
            Claims claims = lerClaims(token);
            return tipoEsperado.equals(claims.get("tipo", String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String extrairUsername(String token) {
        return lerClaims(token).getSubject();
    }

    public String extrairPapel(String token) {
        return lerClaims(token).get("papel", String.class);
    }

    public long expiracaoAcessoSegundos() {
        return expiracaoAcessoMs / 1000;
    }
}
