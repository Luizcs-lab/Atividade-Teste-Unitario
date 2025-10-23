package com.trabalho.crud.core.entity;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long customerId;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
    private double total;
    private double discountApplied;
    private double shipping;
    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.CREATED;

    public Order() {}

    private Order(Builder b) {
        this.id = b.id;
        this.customerId = b.customerId;
        if (b.items != null) this.items = b.items;
        this.total = b.total;
        this.discountApplied = b.discountApplied;
        this.shipping = b.shipping;
        if (b.status != null) this.status = b.status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getDiscountApplied() { return discountApplied; }
    public void setDiscountApplied(double discountApplied) { this.discountApplied = discountApplied; }

    public double getShipping() { return shipping; }
    public void setShipping(double shipping) { this.shipping = shipping; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private Long customerId;
        private List<OrderItem> items;
        private double total;
        private double discountApplied;
        private double shipping;
        private OrderStatus status;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder customerId(Long customerId) { this.customerId = customerId; return this; }
        public Builder items(List<OrderItem> items) { this.items = items; return this; }
        public Builder total(double total) { this.total = total; return this; }
        public Builder discountApplied(double discountApplied) { this.discountApplied = discountApplied; return this; }
        public Builder shipping(double shipping) { this.shipping = shipping; return this; }
        public Builder status(OrderStatus status) { this.status = status; return this; }
        public Order build() { return new Order(this); }
    }
}
