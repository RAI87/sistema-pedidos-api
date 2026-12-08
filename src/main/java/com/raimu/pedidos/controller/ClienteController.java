package com.raimu.pedidos.controller;

import com.raimu.pedidos.dto.ClienteRequest;
import com.raimu.pedidos.dto.ClienteResponse;
import com.raimu.pedidos.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "Cadastro de clientes com validação de CPF")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    @Operation(summary = "Lista os clientes", description = "Retorna uma página de clientes, do mais recente para o mais antigo.")
    public Page<ClienteResponse> listar(@PageableDefault(size = 20) Pageable pageable) {
        return clienteService.listar(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um cliente pelo id")
    public ClienteResponse buscar(@PathVariable Long id) {
        return clienteService.buscar(id);
    }

    @PostMapping
    @Operation(summary = "Cria um cliente", description = "O CPF precisa ser válido (dígitos verificadores) e não pode estar repetido.")
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse criar(@Valid @RequestBody ClienteRequest requisicao) {
        return clienteService.criar(requisicao);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um cliente existente")
    public ClienteResponse atualizar(@PathVariable Long id,
            @Valid @RequestBody ClienteRequest requisicao) {
        return clienteService.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um cliente")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        clienteService.remover(id);
    }
}
