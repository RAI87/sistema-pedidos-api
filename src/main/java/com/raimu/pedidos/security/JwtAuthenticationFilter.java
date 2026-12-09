package com.raimu.pedidos.security;

import com.raimu.pedidos.model.PapelUsuario;
import com.raimu.pedidos.model.Usuario;
import com.raimu.pedidos.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarios;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarios) {
        this.jwtService = jwtService;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta,
            FilterChain cadeia) throws ServletException, IOException {

        String cabecalho = requisicao.getHeader("Authorization");

        if (cabecalho == null || !cabecalho.startsWith("Bearer ")) {
            cadeia.doFilter(requisicao, resposta);
            return;
        }

        String token = cabecalho.substring(7);

        if (SecurityContextHolder.getContext().getAuthentication() == null
                && jwtService.valido(token, JwtService.TIPO_ACESSO)) {

            String username = jwtService.extrairUsername(token);
            usuarios.findByUsername(username)
                    .filter(Usuario::isAtivo)
                    .ifPresent(usuario -> autorizar(usuario, requisicao));
        }

        cadeia.doFilter(requisicao, resposta);
    }

    private void autorizar(Usuario usuario, HttpServletRequest requisicao) {
        var autoridades = List.of(
                new SimpleGrantedAuthority("ROLE_" + usuario.getPapel().name()),
                new SimpleGrantedAuthority("SCOPE_" + usuario.getPapel().name()));

        var autenticacao = new UsernamePasswordAuthenticationToken(
                usuario.getUsername(), null, autoridades);
        autenticacao.setDetails(new WebAuthenticationDetailsSource().buildDetails(requisicao));

        SecurityContextHolder.getContext().setAuthentication(autenticacao);
    }
}
