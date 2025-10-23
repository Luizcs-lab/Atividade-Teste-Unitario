package com.trabalho.crud.core.dto;

import com.trabalho.crud.core.entity.PaymentMethod;

public class PaymentDto {
    private PaymentMethod method;
    private double amount;

    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
