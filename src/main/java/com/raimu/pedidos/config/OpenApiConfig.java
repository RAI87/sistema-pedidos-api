package com.raimu.pedidos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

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

                                Os dados ficam em H2 em arquivo, então não precisa instalar banco nenhum.
                                """)
                        .version("1.0.0")
                        .license(new License().name("MIT").url("https://github.com/RAI87/sistema-pedidos-api")));
    }
}
