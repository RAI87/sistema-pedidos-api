package com.raimu.pedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.raimu.pedidos.dto.ClienteRequest;
import com.raimu.pedidos.dto.ClienteResponse;
import com.raimu.pedidos.exception.RegraNegocioException;
import com.raimu.pedidos.model.Cliente;
import com.raimu.pedidos.repository.ClienteRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clientes;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void criaClienteComCpfValido() {
        ClienteRequest requisicao = new ClienteRequest("Ana Souza", "ana@email.com", "529.982.247-25");
        when(clientes.findByEmail("ana@email.com")).thenReturn(Optional.empty());
        when(clientes.save(any(Cliente.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        ClienteResponse resposta = clienteService.criar(requisicao);

        assertEquals("Ana Souza", resposta.nome());
        assertEquals("529.982.247-25", resposta.cpf());
    }

    @Test
    void rejeitaCpfInvalido() {
        ClienteRequest requisicao = new ClienteRequest("Ana Souza", "ana@email.com", "11111111111");

        assertThrows(RegraNegocioException.class, () -> clienteService.criar(requisicao));
    }

    @Test
    void naoPermiteDoisClientesComMesmoEmail() {
        ClienteRequest requisicao = new ClienteRequest("Ana Souza", "ana@email.com", "529.982.247-25");
        when(clientes.findByEmail("ana@email.com"))
                .thenReturn(Optional.of(new Cliente("Outra Pessoa", "ana@email.com", "11144477735")));

        assertThrows(RegraNegocioException.class, () -> clienteService.criar(requisicao));
    }
}
