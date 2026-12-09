package com.raimu.pedidos.controller;

import com.raimu.pedidos.dto.LoginRequest;
import com.raimu.pedidos.dto.RefreshRequest;
import com.raimu.pedidos.dto.TokenResponse;
import com.raimu.pedidos.exception.NaoAutorizadoException;
import com.raimu.pedidos.model.Usuario;
import com.raimu.pedidos.repository.UsuarioRepository;
import com.raimu.pedidos.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Login com usuário e senha, geração e renovação do token JWT")
public class AuthController {

    private final UsuarioRepository usuarios;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;

    public AuthController(UsuarioRepository usuarios, AuthenticationManager authenticationManager,
            JwtService jwt) {
        this.usuarios = usuarios;
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    @Operation(summary = "Faz login", description = """
            Devolve um accessToken de uso temporário e um refreshToken para renová-lo. \
            Senha errada e usuário desconhecido respondem 401 com a mesma mensagem, \
            para não revelar quem existe no sistema.""")
    public TokenResponse login(@Valid @RequestBody LoginRequest requisicao) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    requisicao.username(), requisicao.senha()));
        } catch (AuthenticationException e) {
            throw new NaoAutorizadoException("usuário ou senha inválidos");
        }

        Usuario usuario = usuarios.findByUsername(requisicao.username())
                .orElseThrow(() -> new NaoAutorizadoException("usuário ou senha inválidos"));

        return montar(usuario);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renova o token de acesso", description = """
            Recebe o refreshToken devolvido no login e emite um novo accessToken, \
            sem precisar digitar usuário e senha de novo. Um token de acesso não serve \
            aqui, e vice-versa, porque cada um carrega o campo tipo.""")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest requisicao) {
        String token = requisicao.refreshToken();

        if (!jwt.valido(token, JwtService.TIPO_REFRESH)) {
            throw new NaoAutorizadoException("refresh token inválido ou expirado");
        }

        Usuario usuario = usuarios.findByUsername(jwt.extrairUsername(token))
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new NaoAutorizadoException("usuário não encontrado"));

        return new TokenResponse(
                jwt.gerarTokenAcesso(usuario.getUsername(), usuario.getPapel()),
                "Bearer",
                usuario.getPapel().name(),
                jwt.expiracaoAcessoSegundos(),
                requisicao.refreshToken());
    }

    private TokenResponse montar(Usuario usuario) {
        return new TokenResponse(
                jwt.gerarTokenAcesso(usuario.getUsername(), usuario.getPapel()),
                "Bearer",
                usuario.getPapel().name(),
                jwt.expiracaoAcessoSegundos(),
                jwt.gerarTokenRefresh(usuario.getUsername(), usuario.getPapel()));
    }
}
