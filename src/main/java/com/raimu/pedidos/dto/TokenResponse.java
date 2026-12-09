package com.raimu.pedidos.dto;

public record TokenResponse(
        String accessToken,
        String tokenType,
        String papel,
        long expiraEmSegundos,
        String refreshToken) {
}
