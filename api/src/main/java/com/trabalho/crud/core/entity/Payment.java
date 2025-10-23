package com.trabalho.crud.core.entity;

public class Payment {

    private PaymentMethod method;
    private double amount;
    private boolean approved;

    public Payment() {}

    private Payment(Builder b) {
        this.method = b.method;
        this.amount = b.amount;
        this.approved = b.approved;
    }

    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private PaymentMethod method;
        private double amount;
        private boolean approved;
        public Builder method(PaymentMethod method) { this.method = method; return this; }
        public Builder amount(double amount) { this.amount = amount; return this; }
        public Builder approved(boolean approved) { this.approved = approved; return this; }
        public Payment build() { return new Payment(this); }
    }
}
