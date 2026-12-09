package com.raimu.pedidos.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "usuário é obrigatório") String username,
        @NotBlank(message = "senha é obrigatória") String senha) {
}
