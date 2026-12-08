package com.raimu.pedidos.controller;

import com.raimu.pedidos.dto.ProdutoRequest;
import com.raimu.pedidos.dto.ProdutoResponse;
import com.raimu.pedidos.service.ProdutoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Catálogo de produtos com estoque")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping
    @Operation(summary = "Lista os produtos", description = "Filtra por nome (parcial, sem diferenciar maiúscula de minúscula).")
    public Page<ProdutoResponse> listar(
            @RequestParam(required = false) String nome,
            @PageableDefault(size = 20) Pageable pageable) {
        return produtoService.listar(nome, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um produto pelo id")
    public ProdutoResponse buscar(@PathVariable Long id) {
        return produtoService.buscar(id);
    }

    @PostMapping
    @Operation(summary = "Cria um produto", description = "Preço e estoque precisam ser maiores ou iguais a zero.")
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponse criar(@Valid @RequestBody ProdutoRequest requisicao) {
        return produtoService.criar(requisicao);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um produto existente")
    public ProdutoResponse atualizar(@PathVariable Long id,
            @Valid @RequestBody ProdutoRequest requisicao) {
        return produtoService.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um produto")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        produtoService.remover(id);
    }
}
