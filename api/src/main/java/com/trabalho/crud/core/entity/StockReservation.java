package com.trabalho.crud.core.entity;

public class StockReservation {

    private String sku;
    private int quantity;
    private boolean reserved;

    public StockReservation() {}

    private StockReservation(Builder b) {
        this.sku = b.sku;
        this.quantity = b.quantity;
        this.reserved = b.reserved;
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public boolean isReserved() { return reserved; }
    public void setReserved(boolean reserved) { this.reserved = reserved; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String sku;
        private int quantity;
        private boolean reserved;
        public Builder sku(String sku) { this.sku = sku; return this; }
        public Builder quantity(int quantity) { this.quantity = quantity; return this; }
        public Builder reserved(boolean reserved) { this.reserved = reserved; return this; }
        public StockReservation build() { return new StockReservation(this); }
    }
}
