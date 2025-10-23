package com.trabalho.crud.core.repository;

import java.util.Optional;

import com.trabalho.crud.core.entity.Order;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(Long id);
}
