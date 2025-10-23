package com.trabalho.crud.core.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.trabalho.crud.core.entity.BusinessException;
import com.trabalho.crud.core.entity.OrderItem;

@Service
public class InventoryService {

    public void reserve(List<OrderItem> items) {
        if (items == null || items.isEmpty()) return;
        for (OrderItem it : items) {
            if ("FAIL-RESERVE".equalsIgnoreCase(it.getSku())) {
                throw new BusinessException("Falha ao reservar estoque para SKU: " + it.getSku(), org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
            }
            // Cenário feliz: nada a fazer (simulação)
        }
    }
}
