package com.raimu.pedidos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String SEGURANCA_BEARER = "bearerAuth";

    @Bean
    public OpenAPI apiDocs() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Pedidos API")
                        .description("""
                                API REST de gestão de pedidos feita com Spring Boot.

                                Tem cadastro de clientes com validação de CPF, catálogo de produtos,
                                criação de pedidos com cálculo de total e desconto, controle de estoque
                                e máquina de estados do pedido (AGUARDANDO_PAGAMENTO → PAGO → ENVIADO →
                                ENTREGUE, com cancelamento devolvendo o estoque).

                                A API é protegida por JWT. Faça login em /api/auth/login e use o botão
                                Authorize do Swagger com "Bearer <token>" para testar os endpoints.

                                Os dados ficam em H2 em arquivo, então não precisa instalar banco nenhum.
                                """)
                        .version("1.0.0")
                        .license(new License().name("MIT").url("https://github.com/RAI87/sistema-pedidos-api")))
                .components(new Components().addSecuritySchemes(SEGURANCA_BEARER,
                        new SecurityScheme()
                                .name(SEGURANCA_BEARER)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Cole o accessToken devolvido por /api/auth/login")))
                .addSecurityItem(new SecurityRequirement().addList(SEGURANCA_BEARER));
    }
}
