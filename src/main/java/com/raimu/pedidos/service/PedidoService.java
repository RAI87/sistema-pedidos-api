package com.raimu.pedidos.service;

import com.raimu.pedidos.dto.ItemPedidoRequest;
import com.raimu.pedidos.dto.PedidoRequest;
import com.raimu.pedidos.dto.PedidoResponse;
import com.raimu.pedidos.exception.NaoEncontradoException;
import com.raimu.pedidos.exception.RegraNegocioException;
import com.raimu.pedidos.model.Cliente;
import com.raimu.pedidos.model.ItemPedido;
import com.raimu.pedidos.model.Pedido;
import com.raimu.pedidos.model.Produto;
import com.raimu.pedidos.model.StatusPedido;
import com.raimu.pedidos.repository.ClienteRepository;
import com.raimu.pedidos.repository.PedidoRepository;
import com.raimu.pedidos.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private static final BigDecimal LIMITE_DESCONTO = new BigDecimal("500.00");
    private static final BigDecimal TAXA_DESCONTO = new BigDecimal("0.90");

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProdutoRepository produtos;

    public PedidoService(PedidoRepository pedidos, ClienteRepository clientes, ProdutoRepository produtos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.produtos = produtos;
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponse> listar(StatusPedido status, Pageable pageable) {
        Page<Pedido> pagina = (status == null)
                ? pedidos.findAll(pageable)
                : pedidos.findByStatus(status, pageable);
        return pagina.map(PedidoResponse::de);
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscar(Long id) {
        return PedidoResponse.de(carregar(id));
    }

    @Transactional
    public PedidoResponse criar(PedidoRequest requisicao) {
        Cliente cliente = clientes.findById(requisicao.clienteId())
                .orElseThrow(() -> new NaoEncontradoException(
                        "cliente não encontrado: " + requisicao.clienteId()));

        Pedido pedido = new Pedido(cliente);
        BigDecimal soma = BigDecimal.ZERO;

        for (ItemPedidoRequest itemRequisicao : requisicao.itens()) {
            Produto produto = produtos.findById(itemRequisicao.produtoId())
                    .orElseThrow(() -> new NaoEncontradoException(
                            "produto não encontrado: " + itemRequisicao.produtoId()));
            if (produto.getEstoque() < itemRequisicao.quantidade()) {
                throw new RegraNegocioException(
                        "estoque insuficiente para o produto " + produto.getNome()
                                + " (disponível: " + produto.getEstoque() + ")");
            }
            produto.baixarEstoque(itemRequisicao.quantidade());
            produtos.save(produto);
            ItemPedido item = new ItemPedido(produto, itemRequisicao.quantidade());
            pedido.adicionarItem(item);
            soma = soma.add(item.getSubtotal());
        }

        BigDecimal total = soma;
        if (total.compareTo(LIMITE_DESCONTO) > 0) {
            total = total.multiply(TAXA_DESCONTO).setScale(2, RoundingMode.HALF_UP);
        }
        pedido.definirTotal(total);

        return PedidoResponse.de(pedidos.save(pedido));
    }

    @Transactional
    public PedidoResponse pagar(Long id) {
        Pedido pedido = carregar(id);
        exigirStatus(pedido, StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.mudarStatus(StatusPedido.PAGO);
        return PedidoResponse.de(pedidos.save(pedido));
    }

    @Transactional
    public PedidoResponse enviar(Long id) {
        Pedido pedido = carregar(id);
        exigirStatus(pedido, StatusPedido.PAGO);
        pedido.mudarStatus(StatusPedido.ENVIADO);
        return PedidoResponse.de(pedidos.save(pedido));
    }

    @Transactional
    public PedidoResponse entregar(Long id) {
        Pedido pedido = carregar(id);
        exigirStatus(pedido, StatusPedido.ENVIADO);
        pedido.mudarStatus(StatusPedido.ENTREGUE);
        return PedidoResponse.de(pedidos.save(pedido));
    }

    @Transactional
    public PedidoResponse cancelar(Long id) {
        Pedido pedido = carregar(id);
        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO
                && pedido.getStatus() != StatusPedido.PAGO) {
            throw new RegraNegocioException(
                    "não é possível cancelar um pedido " + pedido.getStatus());
        }
        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();
            produto.reporEstoque(item.getQuantidade());
            produtos.save(produto);
        }
        pedido.mudarStatus(StatusPedido.CANCELADO);
        return PedidoResponse.de(pedidos.save(pedido));
    }

    private void exigirStatus(Pedido pedido, StatusPedido esperado) {
        if (pedido.getStatus() != esperado) {
            throw new RegraNegocioException(
                    "pedido " + pedido.getId() + " está " + pedido.getStatus()
                            + ", esperado " + esperado);
        }
    }

    private Pedido carregar(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("pedido não encontrado: " + id));
    }
}
