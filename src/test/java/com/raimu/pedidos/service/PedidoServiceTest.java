package com.raimu.pedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidos;

    @Mock
    private ClienteRepository clientes;

    @Mock
    private ProdutoRepository produtos;

    @InjectMocks
    private PedidoService pedidoService;

    private final Cliente cliente = new Cliente("Ana Souza", "ana@email.com", "529.982.247-25");

    @Test
    void criaPedidoBaixandoEstoque() {
        Produto produto = new Produto("Teclado", new BigDecimal("100.00"), 10);
        PedidoRequest requisicao = novaRequisicao(produto.getId(), 3);
        quandoAcheCliente();
        quandoAcheProduto(produto);
        quandoSalvar();

        pedidoService.criar(requisicao);

        assertEquals(7, produto.getEstoque());
    }

    @Test
    void rejeitaPedidoSemEstoqueSuficiente() {
        Produto produto = new Produto("Teclado", new BigDecimal("100.00"), 2);
        PedidoRequest requisicao = novaRequisicao(produto.getId(), 3);
        quandoAcheCliente();
        quandoAcheProduto(produto);

        assertThrows(RegraNegocioException.class, () -> pedidoService.criar(requisicao));
        assertEquals(2, produto.getEstoque());
    }

    @Test
    void rejeitaPedidoComProdutoInexistente() {
        PedidoRequest requisicao = novaRequisicao(999L, 1);
        quandoAcheCliente();
        when(produtos.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NaoEncontradoException.class, () -> pedidoService.criar(requisicao));
    }

    @Test
    void aplicaDescontoDeDezPorCentoAcimaDeQuinhentos() {
        Produto produto = new Produto("Monitor", new BigDecimal("600.00"), 5);
        PedidoRequest requisicao = novaRequisicao(produto.getId(), 1);
        quandoAcheCliente();
        quandoAcheProduto(produto);
        when(pedidos.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        PedidoResponse resposta = pedidoService.criar(requisicao);

        assertEquals(0, resposta.total().compareTo(new BigDecimal("540.00")));
    }

    @Test
    void naoAplicaDescontoAbaixoDeQuinhentos() {
        Produto produto = new Produto("Mouse", new BigDecimal("100.00"), 5);
        PedidoRequest requisicao = novaRequisicao(produto.getId(), 1);
        quandoAcheCliente();
        quandoAcheProduto(produto);
        when(pedidos.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        PedidoResponse resposta = pedidoService.criar(requisicao);

        assertEquals(0, resposta.total().compareTo(new BigDecimal("100.00")));
    }

    @Test
    void pagaPedidoAguardandoPagamento() {
        Pedido pedido = new Pedido(cliente);
        quandoAchePedido(pedido);
        when(pedidos.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        PedidoResponse resposta = pedidoService.pagar(1L);

        assertEquals("PAGO", resposta.status());
    }

    @Test
    void naoEntregaPedidoQueNaoFoiEnviado() {
        Pedido pedido = new Pedido(cliente);
        quandoAchePedido(pedido);

        assertThrows(RegraNegocioException.class, () -> pedidoService.entregar(1L));
    }

    @Test
    void cancelarDevolveEstoqueDosItens() {
        Produto produto = new Produto("Teclado", new BigDecimal("100.00"), 8);
        Pedido pedido = new Pedido(cliente);
        pedido.adicionarItem(new ItemPedido(produto, 2));
        quandoAchePedido(pedido);
        when(pedidos.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
        when(produtos.save(any(Produto.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        PedidoResponse resposta = pedidoService.cancelar(1L);

        assertEquals("CANCELADO", resposta.status());
        assertEquals(10, produto.getEstoque());
    }

    @Test
    void naoCancelaPedidoJaEntregue() {
        Pedido pedido = new Pedido(cliente);
        pedido.mudarStatus(StatusPedido.ENTREGUE);
        quandoAchePedido(pedido);

        assertThrows(RegraNegocioException.class, () -> pedidoService.cancelar(1L));
    }

    private PedidoRequest novaRequisicao(Long produtoId, int quantidade) {
        return new PedidoRequest(cliente.getId(),
                List.of(new ItemPedidoRequest(produtoId, quantidade)));
    }

    private void quandoAcheCliente() {
        when(clientes.findById(any())).thenReturn(Optional.of(cliente));
    }

    private void quandoAcheProduto(Produto produto) {
        when(produtos.findById(any())).thenReturn(Optional.of(produto));
    }

    private void quandoAchePedido(Pedido pedido) {
        when(pedidos.findById(any())).thenReturn(Optional.of(pedido));
    }

    private void quandoSalvar() {
        when(pedidos.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
        when(produtos.save(any(Produto.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }
}
