package com.raimu.pedidos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClienteRequest(
        @NotBlank(message = "nome é obrigatório") String nome,
        @NotBlank(message = "e-mail é obrigatório")
        @Email(message = "e-mail inválido") String email,
        @NotBlank(message = "cpf é obrigatório") String cpf) {
}
