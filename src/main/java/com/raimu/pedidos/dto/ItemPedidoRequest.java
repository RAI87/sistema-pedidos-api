package com.raimu.pedidos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemPedidoRequest(
        @NotNull(message = "produto é obrigatório") Long produtoId,
        @NotNull(message = "quantidade é obrigatórica")
        @Min(value = 1, message = "quantidade deve ser no mínimo 1") Integer quantidade) {
}
