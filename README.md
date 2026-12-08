# sistema-pedidos-api

[![CI](https://github.com/RAI87/sistema-pedidos-api/actions/workflows/ci.yml/badge.svg)](https://github.com/RAI87/sistema-pedidos-api/actions/workflows/ci.yml)

API REST de gestão de pedidos em Java com Spring Boot. Projeto pessoal para estudar Spring, JPA e teste de software, com regras de negócio de verdade em vez de só CRUD.

## API no ar

https://sistema-pedidos-api-svjo.onrender.com

Docker no Render (plano gratuito, região Virginia). Como o plano é gratuito, o serviço dorme depois de 15 minutos sem uso: a primeira chamada leva cerca de 1 minuto pra acordar, depois responde normal.

```bash
# acorda o serviço e lista os produtos
curl https://sistema-pedidos-api-svjo.onrender.com/api/produtos
```

## Documentação

A documentação fica no ar junto com a API:

- **Swagger UI:** https://sistema-pedidos-api-svjo.onrender.com/swagger-ui.html
- **OpenAPI (JSON):** https://sistema-pedidos-api-svjo.onrender.com/v3/api-docs

No Swagger dá pra ver todos os endpoints, os bodies de entrada e as respostas, e testar direto no navegador com o botão "Try it out". As descrições estão nas anotações `@Tag` e `@Operation` dos controllers.

Localmente a mesma documentação sobe em `http://localhost:8080/swagger-ui.html`.

## Stack

- Java 17
- Spring Boot 3.5 (Web, Data JPA, Validation)
- springdoc-openapi (Swagger UI + OpenAPI 3)
- H2 (banco em arquivo, roda sem instalar nada)
- Maven
- JUnit 5 + Mockito + MockMvc
- Docker (imagem multi-estágio)
- GitHub Actions rodando os testes a cada push

## Como rodar

Precisa de JDK 17 ou superior e Maven instalado.

```bash
cd sistema-pedidos-api
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. O console do H2 fica em `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/pedidos`, usuário `sa`, sem senha).

Para rodar os testes:

```bash
mvn test
```

Também dá pra gerar o jar e rodar direto:

```bash
mvn package -DskipTests
java -jar target/sistema-pedidos-api-1.0.0.jar
```

Ou com Docker:

```bash
docker build -t sistema-pedidos-api .
docker run -p 8080:8080 sistema-pedidos-api
```

Com Docker o banco H2 fica dentro do container, então os dados são perdidos quando o container é removido. Fora do Docker o arquivo `./data/pedidos` persiste.

## Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/api/produtos?nome=` | Lista produtos (paginado, filtro por nome opcional) |
| GET | `/api/produtos/{id}` | Busca produto |
| POST | `/api/produtos` | Cria produto |
| PUT | `/api/produtos/{id}` | Atualiza produto |
| DELETE | `/api/produtos/{id}` | Remove produto |
| GET | `/api/clientes` | Lista clientes (paginado) |
| GET | `/api/clientes/{id}` | Busca cliente |
| POST | `/api/clientes` | Cria cliente |
| PUT | `/api/clientes/{id}` | Atualiza cliente |
| DELETE | `/api/clientes/{id}` | Remove cliente |
| GET | `/api/pedidos?status=` | Lista pedidos (paginado, filtro por status opcional) |
| GET | `/api/pedidos/{id}` | Busca pedido com itens |
| POST | `/api/pedidos` | Cria pedido |
| POST | `/api/pedidos/{id}/pagar` | AGUARDANDO_PAGAMENTO → PAGO |
| POST | `/api/pedidos/{id}/enviar` | PAGO → ENVIADO |
| POST | `/api/pedidos/{id}/entregar` | ENVIADO → ENTREGUE |
| POST | `/api/pedidos/{id}/cancelar` | Cancela (só antes de enviar) e devolve estoque |

## Exemplo de fluxo

```bash
# cria produto
curl -X POST http://localhost:8080/api/produtos -H "Content-Type: application/json" \
  -d '{"nome":"Notebook","preco":2500.00,"estoque":5}'

# cria cliente
curl -X POST http://localhost:8080/api/clientes -H "Content-Type: application/json" \
  -d '{"nome":"Ana Souza","email":"ana@email.com","cpf":"529.982.247-25"}'

# cria pedido (usando os ids que voltaram acima)
curl -X POST http://localhost:8080/api/pedidos -H "Content-Type: application/json" \
  -d '{"clienteId":1,"itens":[{"produtoId":1,"quantidade":1}]}'

# paga, envia e entrega
curl -X POST http://localhost:8080/api/pedidos/1/pagar
curl -X POST http://localhost:8080/api/pedidos/1/enviar
curl -X POST http://localhost:8080/api/pedidos/1/entregar
```

## Regras de negócio

- **Estoque:** baixa na criação do pedido e volta se o pedido for cancelado. Se não tiver estoque, retorna 409.
- **Status:** é uma máquina de estados, só anda pra frente. Tentar entregar um pedido que não foi enviado dá 409 com a mensagem do que estava errado.
- **Desconto:** total acima de R$ 500 ganha 10% de desconto.
- **Preço congelado:** o preço unitário fica guardado no item do pedido, então se o produto mudar de preço depois, pedido antigo não muda.
- **CPF:** validado com o algoritmo do dígito verificador (aceita com ou sem máscara).
- **E-mail único:** dois clientes não podem ter o mesmo e-mail.
- **Paginação:** os listamentos usam `Pageable` do Spring, dá pra pedir `?page=0&size=10`.

## Arquitetura

```mermaid
graph TD
    C[Controller] --> S[Service]
    S --> R[Repository]
    R --> B[(H2)]
    C -- DTO de entrada --> S
    S -- DTO de resposta --> C
    E[ManipuladorDeErros] -- @RestControllerAdvice --> C
```

- **Controller:** só recebe, valida (`@Valid`) e devolve. Não tem regra.
- **Service:** regra de negócio e `@Transactional`. É onde o DTO é montado, dentro da transação, pra não estourar `LazyInitializationException` (o `spring.jpa.open-in-view` tá desativado de propósito).
- **Repository:** interface do Spring Data JPA, sem implementação manual.
- **DTO:** record pra entrada e pra saída. A entidade JPA não vaza pra resposta.
- **Erros:** um `@RestControllerAdvice` só, transformando exceção em JSON com o status certo (404 não encontrado, 409 regra de negócio, 400 dados inválidos com o campo errado).

## Testes

```bash
mvn test
```

A cada push o GitHub Actions roda essa mesma suíte no Ubuntu e ainda faz o build da imagem do Docker, então o verde do badge lá em cima significa que tá tudo passando.

```
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 -- in com.raimu.pedidos.controller.PedidoApiTest
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- in com.raimu.pedidos.controller.RaizApiTest
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in com.raimu.pedidos.controller.SwaggerApiTest
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in com.raimu.pedidos.service.ClienteServiceTest
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0 -- in com.raimu.pedidos.service.PedidoServiceTest
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in com.raimu.pedidos.util.CpfTest
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

São 34 testes em 6 classes:

- `CpfTest`: dígito verificador com e sem máscara, dígito errado, CPF repetido, tamanho errado.
- `ClienteServiceTest`: cria cliente válido, rejeita CPF inválido, bloqueia e-mail repetido (Mockito puro, sem subir o Spring).
- `PedidoServiceTest`: baixa de estoque, estoque insuficiente, produto inexistente, desconto de 10%, transição de status, cancelamento devolvendo estoque.
- `PedidoApiTest`: teste de integração subindo a aplicação inteira com MockMvc e H2 em memória. Cobrem o fluxo completo (criar → pagar → enviar → entregar), cancelamento devolvendo estoque, 409 sem estoque, 400 com detalhe dos campos, 404, transição inválida e filtro por status.
- `RaizApiTest`: raiz da API respondendo com nome, versão e lista de endpoints.
- `SwaggerApiTest`: garante que o `/v3/api-docs` abre com título e versão certos, que os endpoints dos três grupos estão documentados e que o `/swagger-ui.html` redireciona.

## Próximos passos

- Spring Security com JWT
- Flyway pra versionar o banco em vez de `ddl-auto`
- Trocar H2 por PostgreSQL (já dá pra fazer só mudando o `application.properties` e a dependência)
- Docker Compose pra subir o banco
- Cobertura de código com JaCoCo
