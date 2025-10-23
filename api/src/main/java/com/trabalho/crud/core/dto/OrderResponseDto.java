package com.trabalho.crud.core.dto;

import com.trabalho.crud.core.entity.OrderStatus;

public class OrderResponseDto {
    private Long orderId;
    private double total;
    private double discountApplied;
    private double shipping;
    private OrderStatus status;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public double getDiscountApplied() { return discountApplied; }
    public void setDiscountApplied(double discountApplied) { this.discountApplied = discountApplied; }
    public double getShipping() { return shipping; }
    public void setShipping(double shipping) { this.shipping = shipping; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
}
