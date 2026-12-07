package com.raimu.pedidos.dto;

import com.raimu.pedidos.model.ItemPedido;
import com.raimu.pedidos.model.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        String cliente,
        String status,
        BigDecimal total,
        LocalDateTime criadoEm,
        List<ItemResponse> itens) {

    public record ItemResponse(String produto, int quantidade, BigDecimal precoUnitario, BigDecimal subtotal) {
    }

    public static PedidoResponse de(Pedido pedido) {
        List<ItemResponse> itens = pedido.getItens().stream()
                .map(item -> new ItemResponse(
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()))
                .toList();
        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente().getNome(),
                pedido.getStatus().name(),
                pedido.getTotal(),
                pedido.getCriadoEm(),
                itens);
    }
}
