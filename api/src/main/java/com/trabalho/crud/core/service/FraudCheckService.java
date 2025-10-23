package com.trabalho.crud.core.service;

import org.springframework.stereotype.Service;

import com.trabalho.crud.core.entity.BusinessException;
import com.trabalho.crud.core.entity.Customer;
import com.trabalho.crud.core.entity.Order;

@Service
public class FraudCheckService {

    public void validate(Customer customer, Order order) {
        if (customer.getId() == null) {
            throw new BusinessException("Cliente inválido", org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        // Regra simples: se cliente é muito pequeno e pedido tem muitos itens, suspeito
        if (order.getItems() != null && order.getItems().size() > 50) {
            throw new BusinessException("Pedido suspeito: itens em excesso", org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }
}
