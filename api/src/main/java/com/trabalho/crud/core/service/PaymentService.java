package com.trabalho.crud.core.service;

import org.springframework.stereotype.Service;

import com.trabalho.crud.core.entity.BusinessException;
import com.trabalho.crud.core.entity.Payment;
import com.trabalho.crud.core.entity.PaymentMethod;

@Service
public class PaymentService {

    public void charge(Payment payment) {
        if (payment == null) {
            throw new BusinessException("Pagamento é obrigatório", org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        if (payment.getAmount() <= 0) {
            throw new BusinessException("Valor de pagamento inválido", org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        if (payment.getMethod() == PaymentMethod.CARTAO && payment.getAmount() > 20000) {
            throw new BusinessException("Limite do cartão excedido", org.springframework.http.HttpStatus.PAYMENT_REQUIRED);
        }
        // Simula aprovação
        payment.setApproved(true);
    }
}
