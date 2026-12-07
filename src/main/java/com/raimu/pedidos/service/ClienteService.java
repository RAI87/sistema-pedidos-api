package com.raimu.pedidos.service;

import com.raimu.pedidos.dto.ClienteRequest;
import com.raimu.pedidos.dto.ClienteResponse;
import com.raimu.pedidos.exception.NaoEncontradoException;
import com.raimu.pedidos.exception.RegraNegocioException;
import com.raimu.pedidos.model.Cliente;
import com.raimu.pedidos.repository.ClienteRepository;
import com.raimu.pedidos.util.Cpf;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository clientes;

    public ClienteService(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponse> listar(Pageable pageable) {
        return clientes.findAll(pageable).map(ClienteResponse::de);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscar(Long id) {
        return ClienteResponse.de(carregar(id));
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest requisicao) {
        validar(requisicao);
        Cliente cliente = new Cliente(requisicao.nome(), requisicao.email(), requisicao.cpf());
        return ClienteResponse.de(clientes.save(cliente));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest requisicao) {
        validar(requisicao);
        Cliente cliente = carregar(id);
        cliente.setNome(requisicao.nome());
        cliente.setEmail(requisicao.email());
        cliente.setCpf(requisicao.cpf());
        return ClienteResponse.de(clientes.save(cliente));
    }

    @Transactional
    public void remover(Long id) {
        Cliente cliente = carregar(id);
        clientes.delete(cliente);
    }

    private void validar(ClienteRequest requisicao) {
        if (!Cpf.valido(requisicao.cpf())) {
            throw new RegraNegocioException("cpf inválido: " + requisicao.cpf());
        }
        clientes.findByEmail(requisicao.email()).ifPresent(existente -> {
            throw new RegraNegocioException("já existe cliente com esse e-mail: " + requisicao.email());
        });
    }

    private Cliente carregar(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("cliente não encontrado: " + id));
    }
}
