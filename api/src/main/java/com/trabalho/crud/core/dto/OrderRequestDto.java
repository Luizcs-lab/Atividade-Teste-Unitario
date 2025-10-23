package com.trabalho.crud.core.dto;

import java.util.List;

public class OrderRequestDto {
    private Long customerId;
    private java.util.List<OrderItemDto> items;
    private java.util.List<String> coupons;
    private String region;
    private PaymentDto payment;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public List<OrderItemDto> getItems() { return items; }
    public void setItems(List<OrderItemDto> items) { this.items = items; }
    public List<String> getCoupons() { return coupons; }
    public void setCoupons(List<String> coupons) { this.coupons = coupons; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public PaymentDto getPayment() { return payment; }
    public void setPayment(PaymentDto payment) { this.payment = payment; }
}
