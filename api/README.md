# trabalho-api – Orders API

## Visão Geral
API REST para processamento de pedidos em um contexto de e-commerce. Abrange criação de pedidos com cálculo de preços, regras de negócio de cupons e frete, validações e persistência em banco H2 com JPA.

## Arquitetura
- **inbound/**: controllers REST e tratamento global de exceções.
- **core/**: entidades, DTOs, mappers, serviços, repositórios (portas) e regras de negócio.
- **outbound/**: adaptadores de repositório baseados em Spring Data JPA.

## Domínio
- `Order`: id, customerId, items, total, discountApplied, shipping, status.
- `OrderItem`: sku, quantity, unitPrice, relação com `Order`.
- Enums: `Segment`, `PaymentMethod`, `OrderStatus`.

## Endpoints
- `POST /orders` – cria e processa pedido (validação, reserva, precificação e pagamento).
- `GET /orders/{id}` – consulta pedido por id.

## Persistência
- Banco: H2 (arquivo) configurado em `application.yaml`.
- JPA/Hibernate (`ddl-auto: update`).
- Repositório: `outbound/repository/JpaOrderRepository` (extende `JpaRepository` + porta `OrderRepository`).

## Execução
- Requisitos: Java 17, Maven.
- Porta padrão configurada em `application.yaml` (ex.: `server.port: 8081`).
- Subir aplicação:
```
mvn spring-boot:run
```
- Executar via JAR:
```
mvn clean package
java -jar target/crud-0.0.1-SNAPSHOT.jar
```

## Swagger/OpenAPI
- UI disponível em `/swagger-ui.html`.

## H2 Console
- Habilitado em `/h2-console`.
- Credenciais configuradas em `spring.datasource.*` no `application.yaml`.

## Testes
- Executar:
```
mvn clean test
```
- Cobertura JaCoCo: `target/site/jacoco/index.html`.