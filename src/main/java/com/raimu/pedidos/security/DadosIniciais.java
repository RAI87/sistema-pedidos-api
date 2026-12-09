package com.raimu.pedidos.security;

import com.raimu.pedidos.model.PapelUsuario;
import com.raimu.pedidos.model.Usuario;
import com.raimu.pedidos.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DadosIniciais {

    @Bean
    CommandLineRunner semearUsuarios(UsuarioRepository usuarios, PasswordEncoder encoder) {
        return args -> {
            if (!usuarios.existsByUsername("admin")) {
                usuarios.save(new Usuario("admin", encoder.encode("admin123"),
                        PapelUsuario.ADMIN));
            }
            if (!usuarios.existsByUsername("operador")) {
                usuarios.save(new Usuario("operador", encoder.encode("operador123"),
                        PapelUsuario.USER));
            }
        };
    }
}
