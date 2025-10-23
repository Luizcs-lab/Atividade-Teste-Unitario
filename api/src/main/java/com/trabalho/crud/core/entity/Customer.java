package com.trabalho.crud.core.entity;

import java.util.HashSet;
import java.util.Set;

public class Customer {

    private Long id;
    private Segment segment;
    private Set<String> blacklistedSkus = new HashSet<>();

    public Customer() {}

    private Customer(Builder b) {
        this.id = b.id;
        this.segment = b.segment;
        if (b.blacklistedSkus != null) this.blacklistedSkus = b.blacklistedSkus;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Segment getSegment() { return segment; }
    public void setSegment(Segment segment) { this.segment = segment; }

    public Set<String> getBlacklistedSkus() { return blacklistedSkus; }
    public void setBlacklistedSkus(Set<String> blacklistedSkus) { this.blacklistedSkus = blacklistedSkus; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private Segment segment;
        private Set<String> blacklistedSkus;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder segment(Segment segment) { this.segment = segment; return this; }
        public Builder blacklistedSkus(Set<String> skus) { this.blacklistedSkus = skus; return this; }
        public Customer build() { return new Customer(this); }
    }
}
