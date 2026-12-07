package com.raimu.pedidos.service;

import com.raimu.pedidos.dto.ProdutoRequest;
import com.raimu.pedidos.dto.ProdutoResponse;
import com.raimu.pedidos.exception.NaoEncontradoException;
import com.raimu.pedidos.model.Produto;
import com.raimu.pedidos.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoService {

    private final ProdutoRepository produtos;

    public ProdutoService(ProdutoRepository produtos) {
        this.produtos = produtos;
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResponse> listar(String nome, Pageable pageable) {
        Page<Produto> pagina = (nome == null || nome.isBlank())
                ? produtos.findAll(pageable)
                : produtos.findByNomeContainingIgnoreCase(nome, pageable);
        return pagina.map(ProdutoResponse::de);
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscar(Long id) {
        return ProdutoResponse.de(carregar(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest requisicao) {
        Produto produto = new Produto(requisicao.nome(), requisicao.preco(), requisicao.estoque());
        return ProdutoResponse.de(produtos.save(produto));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest requisicao) {
        Produto produto = carregar(id);
        produto.setNome(requisicao.nome());
        produto.setPreco(requisicao.preco());
        produto.setEstoque(requisicao.estoque());
        return ProdutoResponse.de(produtos.save(produto));
    }

    @Transactional
    public void remover(Long id) {
        Produto produto = carregar(id);
        produtos.delete(produto);
    }

    private Produto carregar(Long id) {
        return produtos.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("produto não encontrado: " + id));
    }
}
