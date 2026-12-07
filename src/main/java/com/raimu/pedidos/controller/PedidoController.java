package com.raimu.pedidos.controller;

import com.raimu.pedidos.dto.PedidoRequest;
import com.raimu.pedidos.dto.PedidoResponse;
import com.raimu.pedidos.model.StatusPedido;
import com.raimu.pedidos.service.PedidoService;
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
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public Page<PedidoResponse> listar(
            @RequestParam(required = false) StatusPedido status,
            @PageableDefault(size = 20) Pageable pageable) {
        return pedidoService.listar(status, pageable);
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable Long id) {
        return pedidoService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@Valid @RequestBody PedidoRequest requisicao) {
        return pedidoService.criar(requisicao);
    }

    @PostMapping("/{id}/pagar")
    public PedidoResponse pagar(@PathVariable Long id) {
        return pedidoService.pagar(id);
    }

    @PostMapping("/{id}/enviar")
    public PedidoResponse enviar(@PathVariable Long id) {
        return pedidoService.enviar(id);
    }

    @PostMapping("/{id}/entregar")
    public PedidoResponse entregar(@PathVariable Long id) {
        return pedidoService.entregar(id);
    }

    @PostMapping("/{id}/cancelar")
    public PedidoResponse cancelar(@PathVariable Long id) {
        return pedidoService.cancelar(id);
    }
}
