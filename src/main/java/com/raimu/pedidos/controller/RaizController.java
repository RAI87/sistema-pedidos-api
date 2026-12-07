package com.raimu.pedidos.controller;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RaizController {

    @GetMapping("/")
    public Map<String, Object> index() {
        return Map.of(
                "nome", "sistema-pedidos-api",
                "descricao", "API REST de gestão de pedidos em Java com Spring Boot",
                "versao", "1.0.0",
                "endpoints", List.of(
                        Map.of("metodo", "GET", "rota", "/api/produtos", "descricao", "lista produtos"),
                        Map.of("metodo", "POST", "rota", "/api/produtos", "descricao", "cria produto"),
                        Map.of("metodo", "GET", "rota", "/api/clientes", "descricao", "lista clientes"),
                        Map.of("metodo", "POST", "rota", "/api/clientes", "descricao", "cria cliente"),
                        Map.of("metodo", "GET", "rota", "/api/pedidos", "descricao", "lista pedidos"),
                        Map.of("metodo", "POST", "rota", "/api/pedidos", "descricao", "cria pedido"),
                        Map.of("metodo", "POST", "rota", "/api/pedidos/{id}/pagar", "descricao", "paga o pedido"),
                        Map.of("metodo", "POST", "rota", "/api/pedidos/{id}/enviar", "descricao", "envia o pedido"),
                        Map.of("metodo", "POST", "rota", "/api/pedidos/{id}/entregar", "descricao", "entrega o pedido"),
                        Map.of("metodo", "POST", "rota", "/api/pedidos/{id}/cancelar", "descricao", "cancela e devolve estoque")),
                "repositorio", "https://github.com/RAI87/sistema-pedidos-api");
    }
}
