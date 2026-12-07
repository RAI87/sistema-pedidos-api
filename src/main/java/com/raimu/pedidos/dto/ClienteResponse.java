package com.raimu.pedidos.dto;

import com.raimu.pedidos.model.Cliente;

public record ClienteResponse(Long id, String nome, String email, String cpf) {

    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNome(), cliente.getEmail(), cliente.getCpf());
    }
}
