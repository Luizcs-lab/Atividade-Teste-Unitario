package com.trabalho.crud.core.rules;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.trabalho.crud.core.entity.BusinessException;
import com.trabalho.crud.core.entity.Customer;
import com.trabalho.crud.core.entity.Order;
import com.trabalho.crud.core.entity.OrderItem;
import com.trabalho.crud.core.entity.Segment;

@Component
public class OrderPricingRules {

    public void calculateTotals(Order order, Customer customer, List<String> coupons, String region) {
        if (order == null || customer == null) {
            throw new BusinessException("Pedido e cliente são obrigatórios");
        }
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new BusinessException("Pedido sem itens", org.springframework.http.HttpStatus.BAD_REQUEST);
        }

        double subtotal = 0.0;
        for (OrderItem it : order.getItems()) {
            if (it.getQuantity() <= 0) {
                throw new BusinessException("Quantidade inválida para SKU: " + it.getSku(), org.springframework.http.HttpStatus.BAD_REQUEST);
            }
            if (customer.getBlacklistedSkus() != null && customer.getBlacklistedSkus().contains(it.getSku())) {
                throw new BusinessException("SKU bloqueado: " + it.getSku(), org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY);
            }
            subtotal += it.getUnitPrice() * it.getQuantity();
        }

        double discount = baseDiscountBySegment(customer.getSegment(), subtotal);

        if (coupons != null && !coupons.isEmpty()) {
            discount += applyCoupons(coupons, subtotal);
        }

        double shipping = computeShipping(region, subtotal - discount);

        enforceSegmentCeil(customer.getSegment(), subtotal - discount + shipping);

        order.setTotal(round2(subtotal - discount + shipping));
        order.setDiscountApplied(round2(discount));
        order.setShipping(round2(shipping));
    }
//----------------------------------------------------------------------------------
    private double baseDiscountBySegment(Segment segment, double subtotal) {
        if (segment == null) return 0.0;
        switch (segment) {
            case PRIME: return subtotal * 0.05;
            case CORPORATE: return subtotal * 0.1;
            default: return 0.0;
        }
    }

    private double applyCoupons(List<String> coupons, double subtotal) {
        Set<String> seen = new HashSet<>();
        double acc = 0.0;
        for (String c : coupons) {
            if (c == null) continue;
            String code = c.trim().toUpperCase();
            if (!seen.add(code)) continue; // evita duplicados
            if (code.equals("CUPOM-A") && acc < subtotal * 0.2) acc += subtotal * 0.05;
            else if (code.equals("CUPOM-B") && acc < subtotal * 0.2) acc += subtotal * 0.1;
            else if (code.equals("FRETEGRATIS")) { /* tratado em frete */ }
        }
        return Math.min(acc, subtotal * 0.2); // teto de 20%
    }

    private double computeShipping(String region, double valueAfterDiscount) {
        if (valueAfterDiscount >= 500.0) return 0.0; // early return frete grátis
        if (region == null) return 30.0;
        String r = region.trim().toUpperCase();
        if ("SP".equals(r)) return 15.0;
        if ("RJ".equals(r)) return 20.0;
        return 30.0;
    }

    private void enforceSegmentCeil(Segment segment, double total) {
        double ceil;
        if (segment == Segment.CORPORATE) ceil = 50000.0;
        else if (segment == Segment.PRIME) ceil = 10000.0;
        else ceil = 5000.0;
        if (total > ceil) {
            throw new BusinessException("Total acima do limite do segmento", org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
