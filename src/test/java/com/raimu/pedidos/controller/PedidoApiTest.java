package com.raimu.pedidos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.raimu.pedidos.model.StatusPedido;
import com.raimu.pedidos.repository.ClienteRepository;
import com.raimu.pedidos.repository.PedidoRepository;
import com.raimu.pedidos.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class PedidoApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private ProdutoRepository produtos;

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private PedidoRepository pedidos;

    @BeforeEach
    void limparBanco() {
        pedidos.deleteAll();
        clientes.deleteAll();
        produtos.deleteAll();
    }

    @Test
    void fluxoCompletoDoPedido() throws Exception {
        long produtoId = criarProduto("Notebook", "2500.00", 5);
        long clienteId = criarCliente("Ana Souza", "ana@email.com");

        String corpo = """
                {"clienteId": %d, "itens": [{"produtoId": %d, "quantidade": 1}]}
                """.formatted(clienteId, produtoId);

        MvcResult criado = mvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("AGUARDANDO_PAGAMENTO"))
                .andReturn();

        JsonNode resposta = ler(criado);
        long pedidoId = resposta.get("id").asLong();
        assertEquals(0, resposta.get("total").decimalValue().compareTo(new BigDecimal("2250.00")));

        mvc.perform(get("/api/produtos/" + produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estoque").value(4));

        mvc.perform(post("/api/pedidos/" + pedidoId + "/pagar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGO"));

        mvc.perform(post("/api/pedidos/" + pedidoId + "/enviar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENVIADO"));

        mvc.perform(post("/api/pedidos/" + pedidoId + "/entregar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"));

        MvcResult buscado = mvc.perform(get("/api/pedidos/" + pedidoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].produto").value("Notebook"))
                .andReturn();
        assertEquals("ENTREGUE", ler(buscado).get("status").asText());
    }

    @Test
    void cancelarPedidoDevolveEstoque() throws Exception {
        long produtoId = criarProduto("Mouse", "80.00", 5);
        long clienteId = criarCliente("Bruno Lima", "bruno@email.com");

        String corpo = """
                {"clienteId": %d, "itens": [{"produtoId": %d, "quantidade": 2}]}
                """.formatted(clienteId, produtoId);
        MvcResult criado = mvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn();
        long pedidoId = ler(criado).get("id").asLong();

        mvc.perform(get("/api/produtos/" + produtoId))
                .andExpect(jsonPath("$.estoque").value(3));

        mvc.perform(post("/api/pedidos/" + pedidoId + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));

        mvc.perform(get("/api/produtos/" + produtoId))
                .andExpect(jsonPath("$.estoque").value(5));
    }

    @Test
    void pedidoSemEstoqueRetorna409() throws Exception {
        long produtoId = criarProduto("Webcam", "150.00", 0);
        long clienteId = criarCliente("Ana Souza", "ana@email.com");

        String corpo = """
                {"clienteId": %d, "itens": [{"produtoId": %d, "quantidade": 1}]}
                """.formatted(clienteId, produtoId);

        mvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void camposInvalidosRetornam400ComDetalhes() throws Exception {
        mvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"\", \"preco\": -1, \"estoque\": -5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.preco").exists())
                .andExpect(jsonPath("$.campos.estoque").exists());
    }

    @Test
    void pedidoInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/pedidos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void transicaoInvalidaRetorna409() throws Exception {
        long produtoId = criarProduto("Cadeira", "450.00", 2);
        long clienteId = criarCliente("Ana Souza", "ana@email.com");

        String corpo = """
                {"clienteId": %d, "itens": [{"produtoId": %d, "quantidade": 1}]}
                """.formatted(clienteId, produtoId);
        MvcResult criado = mvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn();
        long pedidoId = ler(criado).get("id").asLong();

        mvc.perform(post("/api/pedidos/" + pedidoId + "/entregar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void filtroPorStatusInvalidoRetorna400() throws Exception {
        mvc.perform(get("/api/pedidos?status=QUALQUER"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void listaPedidosFiltrandoPorStatus() throws Exception {
        long produtoId = criarProduto("Headset", "300.00", 10);
        long clienteId = criarCliente("Ana Souza", "ana@email.com");

        String corpo = """
                {"clienteId": %d, "itens": [{"produtoId": %d, "quantidade": 1}]}
                """.formatted(clienteId, produtoId);
        MvcResult criado = mvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn();
        long pedidoId = ler(criado).get("id").asLong();
        mvc.perform(post("/api/pedidos/" + pedidoId + "/pagar"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/pedidos?status=PAGO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("PAGO"));

        mvc.perform(get("/api/pedidos?status=CANCELADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void listaPedidosComStatusDeclaradoNoEnum() throws Exception {
        long produtoId = criarProduto("Mousepad", "40.00", 10);
        long clienteId = criarCliente("Ana Souza", "ana@email.com");

        String corpo = """
                {"clienteId": %d, "itens": [{"produtoId": %d, "quantidade": 1}]}
                """.formatted(clienteId, produtoId);
        mvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status")
                        .value(StatusPedido.AGUARDANDO_PAGAMENTO.name()));
    }

    @Test
    void clienteComCpfInvalidoRetorna409() throws Exception {
        String corpo = """
                {"nome": "Carlos", "email": "carlos@email.com", "cpf": "11111111111"}
                """;
        mvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());
    }

    private long criarProduto(String nome, String preco, int estoque) throws Exception {
        String corpo = """
                {"nome": "%s", "preco": %s, "estoque": %d}
                """.formatted(nome, preco, estoque);
        MvcResult resultado = mvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn();
        return ler(resultado).get("id").asLong();
    }

    private long criarCliente(String nome, String email) throws Exception {
        String corpo = """
                {"nome": "%s", "email": "%s", "cpf": "529.982.247-25"}
                """.formatted(nome, email);
        MvcResult resultado = mvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn();
        return ler(resultado).get("id").asLong();
    }

    private JsonNode ler(MvcResult resultado) throws Exception {
        String conteudo = resultado.getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode no = mapper.readTree(conteudo);
        assertTrue(no.has("id"), "resposta deveria ter id: " + conteudo);
        return no;
    }
}
