package com.raimu.pedidos.controller;

import com.raimu.pedidos.dto.PedidoRequest;
import com.raimu.pedidos.dto.PedidoResponse;
import com.raimu.pedidos.model.StatusPedido;
import com.raimu.pedidos.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Pedidos com cálculo de total, desconto e máquina de estados")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @Operation(summary = "Lista os pedidos", description = "Filtra por status, se quiser.")
    public Page<PedidoResponse> listar(
            @RequestParam(required = false) StatusPedido status,
            @PageableDefault(size = 20) Pageable pageable) {
        return pedidoService.listar(status, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um pedido pelo id")
    public PedidoResponse buscar(@PathVariable Long id) {
        return pedidoService.buscar(id);
    }

    @PostMapping
    @Operation(summary = "Cria um pedido", description = """
            Calcula o total somando os itens, aplica 10% de desconto acima de R$ 500 \
            e baixa o estoque dos produtos. Falha se não tiver estoque suficiente.""")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@Valid @RequestBody PedidoRequest requisicao) {
        return pedidoService.criar(requisicao);
    }

    @PostMapping("/{id}/pagar")
    @Operation(summary = "Paga o pedido", description = "Só aceita pedido ABERTO. Vira PAGO.")
    public PedidoResponse pagar(@PathVariable Long id) {
        return pedidoService.pagar(id);
    }

    @PostMapping("/{id}/enviar")
    @Operation(summary = "Envia o pedido", description = "Só aceita pedido PAGO. Vira ENVIADO.")
    public PedidoResponse enviar(@PathVariable Long id) {
        return pedidoService.enviar(id);
    }

    @PostMapping("/{id}/entregar")
    @Operation(summary = "Entrega o pedido", description = "Só aceita pedido ENVIADO. Vira ENTREGUE.")
    public PedidoResponse entregar(@PathVariable Long id) {
        return pedidoService.entregar(id);
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancela o pedido", description = "Vira CANCELADO e devolve o estoque dos produtos.")
    public PedidoResponse cancelar(@PathVariable Long id) {
        return pedidoService.cancelar(id);
    }
}
