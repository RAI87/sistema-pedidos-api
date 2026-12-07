package com.raimu.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PedidoRequest(
        @NotNull(message = "cliente é obrigatório") Long clienteId,
        @NotEmpty(message = "pedido precisa de pelo menos um item")
        List<@Valid @NotNull ItemPedidoRequest> itens) {
}
