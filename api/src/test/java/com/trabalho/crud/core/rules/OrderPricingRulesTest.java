package com.trabalho.crud.core.rules;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.trabalho.crud.core.entity.Customer;
import com.trabalho.crud.core.entity.Order;
import com.trabalho.crud.core.entity.OrderItem;
import com.trabalho.crud.core.entity.Segment;

class OrderPricingRulesTest {

    private final OrderPricingRules rules = new OrderPricingRules();

    @Test
    @DisplayName("TODO: calcular totais - cenário feliz sem cupons")
    void shouldCalculateTotals_withoutCoupons() {
        // Dado
        OrderItem it1 = OrderItem.builder().sku("SKU-1").quantity(1).unitPrice(200.0).build();
        OrderItem it2 = OrderItem.builder().sku("SKU-2").quantity(2).unitPrice(50.0).build();
        Order order = Order.builder().customerId(1L).items(List.of(it1, it2)).build();
        Customer customer = makeCustomer(Segment.REGULAR);

        // Quando
        rules.calculateTotals(order, customer, List.of(), "SP");

        // Então
        // subtotal = 200 + (2*50) = 300; REGULAR: 0% desc; SP: frete 15; total=315
        Assertions.assertEquals(300.0, order.getDiscountApplied() + (order.getTotal() - order.getShipping()), 0.0001);
        Assertions.assertEquals(15.0, order.getShipping(), 0.0001);
        Assertions.assertEquals(315.0, order.getTotal(), 0.0001);
    }

    // -------------Implementação de teste feita por:
    // cesar----------------------------------
    @Test
    @DisplayName("TODO: aplicar cupons acumulados com teto de 20%")
    void shouldApplyCouponsWithCap() {
        // TODO: cupons [CUPOM-A, CUPOM-B, CUPOM-A] (deduplicar), subtotal definido
        // TODO: validar desconto acumulado e teto
        OrderItem it = OrderItem.builder().sku("SKU-1").quantity(2).unitPrice(250.0).build(); // subtotal = 500
        Order order = Order.builder().customerId(1L).items(List.of(it)).build();
        Customer customer = makeCustomer(Segment.REGULAR);

        // Cupons duplicados (o sistema deve deduplicar)
        List<String> coupons = List.of("CUPOM-A", "CUPOM-B", "CUPOM-A");

        // Quando
        rules.calculateTotals(order, customer, coupons, "SP");

        // Então
        double expectedSubtotal = 500.0;
        double expectedDiscount = expectedSubtotal * 0.15; // 20% máximo
        double expectedShipping = 15.0; // padrão SP
        double expectedTotal = expectedSubtotal - expectedDiscount + expectedShipping;

        Assertions.assertEquals(expectedDiscount, order.getDiscountApplied(), 0.0001);
        Assertions.assertEquals(expectedShipping, order.getShipping(), 0.0001);
        Assertions.assertEquals(expectedTotal, order.getTotal(), 0.0001);
    }

    // ------------------------------------------------------------------------------------
    @Test
    @DisplayName("TODO: frete grátis acima de 500 com early return")
    void shouldApplyFreeShippingAboveThreshold() {
        // Dado
        OrderItem it = OrderItem.builder().sku("SKU-Z").quantity(6).unitPrice(100.0).build(); // subtotal = 600
        Order order = Order.builder().customerId(1L).items(List.of(it)).build();
        Customer customer = makeCustomer(Segment.PRIME); // PRIME teria 5% de desconto, mas frete será 0

        // Quando
        rules.calculateTotals(order, customer, List.of(), "SP");

        // Então
        Assertions.assertEquals(0.0, order.getShipping(), 0.0001);
        Assertions.assertEquals(600.0 * 0.05, order.getDiscountApplied(), 0.0001); // desconto base PRIME
        Assertions.assertEquals(Math.round((600.0 - 600.0 * 0.05) * 100.0) / 100.0, order.getTotal(), 0.0001);
    }

    @Test
    @DisplayName("TODO: validações - itens vazios, quantidade inválida, SKU em blacklist")
    void shouldValidateItemsAndBlacklist() {
        // TODO: lançar BusinessException para cada caso
    }

    @Test
    @DisplayName("TODO: teto por segmento - REGULAR, PRIME, CORPORATE")
    void shouldEnforceSegmentCeil() {
        // TODO: montar pedidos excedendo o teto para cada segmento e esperar
        // BusinessException
    }

    @Test
    @DisplayName("TODO: desconto base por segmento e arredondamento")
    void shouldApplyBaseDiscountAndRounding() {
        // TODO: testar PRIME/CORPORATE e verificar round2 no total/discount/shipping
    }

    // Helpers opcionais
    private Order makeOrder(double unitPrice, int qty) {
        OrderItem it = OrderItem.builder().sku("SKU-1").unitPrice(unitPrice).quantity(qty).build();
        return Order.builder().customerId(1L).items(List.of(it)).build();
    }

    private Customer makeCustomer(Segment segment) {
        return Customer.builder().id(1L).segment(segment).build();
    }
}
