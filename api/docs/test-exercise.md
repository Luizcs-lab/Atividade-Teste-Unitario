# Exercício de Testes – OrderPricingRules

Este documento descreve o enunciado do exercício de testes para a classe `OrderPricingRules` e orienta como executar a suíte de testes e analisar a cobertura (JaCoCo).

## Objetivo
- Implementar testes unitários para `OrderPricingRules` com alta cobertura (meta: 100%).
- Consolidar conceitos de validações, condicionais, loops e cobertura de branches.

## Contexto
A classe `OrderPricingRules` aplica regras de precificação em `Order` considerando:
- Segmento do cliente (`Segment`): REGULAR, PRIME, CORPORATE.
- Cupons (`CUPOM-A`, `CUPOM-B`, deduplicados, teto acumulado de 20%).
- Frete por região (SP=15, RJ=20, demais=30) e frete grátis se valor pós-desconto ≥ 500 (early return).
- Teto de valor final por segmento (REGULAR=5k, PRIME=10k, CORPORATE=50k).
- Arredondamento (2 casas) em total, desconto e frete.

## Ambiente
- Java 17
- Maven
- JaCoCo já configurado no `pom.xml`.

## Como rodar
```bash
mvn clean test
```
Abra o relatório de cobertura em:
```
target/site/jacoco/index.html
```

## Escopo dos testes (sugestão de cenários)
- [x] Cenário feliz sem cupons (ex.: REGULAR, SP → frete=15)
- [ ] Cupons acumulados com deduplicação e teto de 20%
- [x] Frete grátis (≥ 500) com early return
- [ ] Validações: itens vazios, quantidade inválida, SKU em blacklist
- [ ] Teto por segmento: REGULAR, PRIME, CORPORATE
- [ ] Desconto base por segmento e arredondamento

As marcações [x]/[ ] indicam exemplos implementados parcialmente no projeto para referência.

## Dicas e boas práticas
- Priorize testes específicos e independentes.
- Use nomes claros nos métodos de teste e mensagens de asserção.
- Cubra todos os branches: `if`, `else if`, `else`, early returns, limites (teto) e casos de erro.
- Evite mocks na classe de regras (é lógica pura). Mantenha os testes rápidos.

## Exemplo de estrutura (JUnit 5)
```java
@Test
void shouldApplyFreeShippingAboveThreshold() {
    OrderItem it = OrderItem.builder().sku("SKU-Z").quantity(6).unitPrice(100.0).build();
    Order order = Order.builder().customerId(1L).items(List.of(it)).build();
    Customer customer = Customer.builder().id(1L).segment(Segment.PRIME).build();
    rules.calculateTotals(order, customer, List.of(), "SP");
    assertEquals(0.0, order.getShipping());
}
```

## Critérios de aceitação
- Testes compilaram e passaram localmente.
- Cobertura de linhas e branches para `OrderPricingRules` ≥ 90%; meta ideal 100%.
- Asserções validam valores exatos de `total`, `discountApplied`, `shipping` e mensagens de erro.
