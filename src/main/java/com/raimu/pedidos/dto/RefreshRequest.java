package com.raimu.pedidos.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = "token é obrigatório") String refreshToken) {
}
