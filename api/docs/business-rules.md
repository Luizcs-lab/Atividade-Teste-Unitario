# Regras de Negócio – Orders API

## 1. Visão Geral
A Orders API processa pedidos de e-commerce com foco em regras de precificação, validações e persistência. O fluxo principal ocorre em `OrderService.placeOrder()` aplicando validações de fraude, reserva de estoque, regras de preço (`OrderPricingRules`) e pagamento, persistindo a entidade `Order` e seus `OrderItem` via JPA/Hibernate.

Principais componentes citados neste documento:
- `core/entity/Order`, `OrderItem`, `OrderStatus`
- `core/rules/OrderPricingRules`
- `core/service/OrderService`, `FraudCheckService`, `InventoryService`, `PaymentService`
- `core/repository/OrderRepository` e `outbound/repository/JpaOrderRepository`
- `inbound/controller/OrderController`

## 2. Modelo de Domínio (resumo)
- **Order** (`orders`): `id`, `customerId`, `items`, `total`, `discountApplied`, `shipping`, `status` (`OrderStatus` armazenado como `STRING`).
- **OrderItem** (`order_items`): `id`, `sku` (NOT NULL), `quantity`, `unitPrice`, `order_id` (FK).
- **Enums**:
  - `OrderStatus`: `CREATED`, `PAID`, `REJECTED`, `CANCELED`.
  - `Segment`: `REGULAR`, `PRIME`, `CORPORATE`.
  - `PaymentMethod`: `PIX`, `CARTAO`, `BOLETO`.

Relação: `Order` 1–N `OrderItem` com `cascade = ALL` e `orphanRemoval = true`.

## 3. Ciclo de Vida do Pedido
1. Recebimento do payload (`POST /orders`).
2. Mapeamento `OrderRequestDto` → `Order` (`OrderMapper`).
3. Validação de fraude básica (`FraudCheckService.validate`).
4. Reserva de estoque por item (`InventoryService.reserve`).
5. Aplicação das regras de preço (`OrderPricingRules.calculateTotals`).
6. Cobrança do pagamento (`PaymentService.charge`).
7. Persistência (`OrderRepository.save`) após setar relação item → pedido.
8. Retorno de `OrderResponseDto` com `id`, `total`, `discountApplied`, `shipping`, `status`.

## 4. Regras de Precificação (OrderPricingRules)
Entrada: `Order`, `Customer` (segmento e blacklist de SKUs), `coupons` (`List<String>`), `region` (`String`).
Saída: atualização em `Order` de `total`, `discountApplied` e `shipping` (com arredondamento em 2 casas decimais).

### 4.1 Validações
- Pedido e cliente obrigatórios. Ausência → `BusinessException 400`.
- Lista de itens obrigatória e não vazia. Vazios → `BusinessException 400`.
- `quantity` de cada item deve ser `> 0`. Caso contrário → `BusinessException 400`.
- SKU em blacklist do cliente → `BusinessException 422`.

### 4.2 Cálculo do Subtotal
- Subtotal = soma de `unitPrice * quantity` de todos os itens válidos.

### 4.3 Desconto Base por Segmento
- `REGULAR`: 0% do subtotal.
- `PRIME`: 5% do subtotal.
- `CORPORATE`: 10% do subtotal.

### 4.4 Cupons
- Reconhecidos: `CUPOM-A` (5%), `CUPOM-B` (10%).
- Deduplicação: cupons repetidos são ignorados após a primeira ocorrência.
- Teto de desconto acumulado por cupons: `20%` do subtotal (além do desconto base por segmento).
- Ordem de aplicação não altera o teto final: resultado mínimo entre soma das porcentagens e `20%`.
- Cupom `FRETEGRATIS`: tratado indiretamente no frete (se aplicável em extensões futuras).

### 4.5 Frete
- Regra por região (após desconto):
  - `SP`: 15
  - `RJ`: 20
  - Demais: 30
- Frete grátis quando `valor pós-desconto >= 500` (early return da função de frete).

### 4.6 Teto por Segmento (valor final)
- `REGULAR`: máximo `5.000`.
- `PRIME`: máximo `10.000`.
- `CORPORATE`: máximo `50.000`.
- Estouro → `BusinessException 422`.

### 4.7 Arredondamento
- `total`, `discountApplied`, `shipping` arredondados com 2 casas (`Math.round(v*100)/100.0`).

## 5. Validações e Regras Complementares
- `OrderItem.sku` é obrigatório (`@Column(nullable=false)`). Caso `null`, viola constraint de banco e gera erro de persistência.
- `OrderService.placeOrder` assegura que cada `OrderItem` referencie o `Order` antes de salvar (relação bidirecional).
- `PaymentService.charge` valida `amount > 0` e limitações (ex.: `CARTAO` com limite). Ajustes específicos podem ser estendidos.
- `FraudCheckService` pode rejeitar pedidos com número atípico de itens (excesso).
- `InventoryService.reserve` pode lançar erro de indisponibilidade.

## 6. Tratamento de Erros
- `BusinessException` → mapeada pelo `RequestHandler` com o `HttpStatus` definido na exceção.
- Demais exceções (ex.: persistência/infra) → HTTP `500` com mensagem resumida no corpo e stack trace no log.

## 7. Exemplos de Cálculo
### 7.1 Sem cupons, REGULAR (SP)
- Itens: `SKU-1 (1 x 200)`, `SKU-2 (2 x 50)` → Subtotal = `300`.
- Desconto base REGULAR = `0`.
- Pós-desconto = `300` (< 500) → Frete SP = `15`.
- Total = `315`; `discountApplied = 0`; `shipping = 15`.

### 7.2 PRIME com frete grátis
- Itens: `SKU-Z (6 x 100)` → Subtotal = `600`.
- Desconto base PRIME = `600 * 5% = 30`.
- Pós-desconto = `570` (>= 500) → Frete = `0`.
- Total = `570`; `discountApplied = 30`; `shipping = 0`.

### 7.3 Cupons com teto 20%
- Subtotal = `1000`; Segmento REGULAR.
- Cupons: `CUPOM-A` (5%), `CUPOM-B` (10%), repetição `CUPOM-A` ignorada.
- Acúmulo desejado = `15%` → `150`; Teto máximo por cupons = `200` (20% de 1000) → aplicar `150`.
- Desconto base por segmento = `0`; total antes do frete = `850`; frete conforme região.

## 8. Contratos de API
- `POST /orders`
  - Request: `OrderRequestDto` com `customerId`, `items[] { sku, quantity, unitPrice }`, `coupons[]`, `region`, `payment { method }`.
  - Response: `OrderResponseDto` com `orderId`, `total`, `discountApplied`, `shipping`, `status`.
- `GET /orders/{id}`
  - Response: `200` com `OrderResponseDto` ou `404` se não encontrado.

## 9. Edge Cases Conhecidos
- Lista de itens com valores de `quantity` muito altos pode acionar `FraudCheckService`.
- `sku` nulo ou vazio → falha de validação/persistência.
- Valores que levem o total acima do teto por segmento geram `BusinessException 422`.
- Combinações de cupons acima do teto de 20% são limitadas automaticamente.

## 10. Extensões Futuras (sinalização)
- Nova política de cupons (ex.: cumulatividade condicionada a categorias).
- Frete dinâmico por CEP/faixa de peso.
- Regras de pagamento com parcelamento e antifraude aprimorado.
- Status de pedido integrando com workflow (ex.: `PAID`, `REJECTED`).

---
Este documento cobre as regras vigentes implementadas em `OrderPricingRules` e o fluxo associado em `OrderService`. Atualizações futuras devem manter estes princípios:
- Validações explícitas e mensagens claras.
- Cálculo determinístico com arredondamento padronizado.
- Teto por segmento e frete aplicados após descontos.
