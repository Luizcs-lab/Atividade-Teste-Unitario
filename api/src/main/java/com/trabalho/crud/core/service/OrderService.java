package com.trabalho.crud.core.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.trabalho.crud.core.dto.OrderRequestDto;
import com.trabalho.crud.core.dto.OrderResponseDto;
import com.trabalho.crud.core.dto.PaymentDto;
import com.trabalho.crud.core.entity.Customer;
import com.trabalho.crud.core.entity.Order;
import com.trabalho.crud.core.entity.Payment;
import com.trabalho.crud.core.entity.PaymentMethod;
import com.trabalho.crud.core.entity.Segment;
import com.trabalho.crud.core.mapper.OrderMapper;
import com.trabalho.crud.core.repository.OrderRepository;
import com.trabalho.crud.core.rules.OrderPricingRules;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final FraudCheckService fraudCheckService;
    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final OrderPricingRules pricingRules;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository,
                        FraudCheckService fraudCheckService,
                        InventoryService inventoryService,
                        PaymentService paymentService,
                        OrderPricingRules pricingRules,
                        OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.fraudCheckService = fraudCheckService;
        this.inventoryService = inventoryService;
        this.paymentService = paymentService;
        this.pricingRules = pricingRules;
        this.orderMapper = orderMapper;
    }

    public OrderResponseDto placeOrder(OrderRequestDto request) {
        Order order = orderMapper.toEntity(request);

        Customer customer = Customer.builder()
                .id(request.getCustomerId())
                .segment(Segment.REGULAR) // simplificação inicial
                .build();

        fraudCheckService.validate(customer, order);
        inventoryService.reserve(order.getItems());
        pricingRules.calculateTotals(order, customer, request.getCoupons(), request.getRegion());

        Payment payment = buildPayment(request.getPayment(), order);
        paymentService.charge(payment);

        // relação bidirecional: cada item aponta para o pedido
        if (order.getItems() != null) {
            for (var it : order.getItems()) {
                it.setOrder(order);
            }
        }

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    public Optional<OrderResponseDto> getOrder(Long id) {
        return orderRepository.findById(id).map(orderMapper::toResponse);
    }

    private Payment buildPayment(PaymentDto paymentDto, Order order) {
        double amount = order.getTotal();
        PaymentMethod method = paymentDto != null ? paymentDto.getMethod() : PaymentMethod.PIX;
        return Payment.builder().amount(amount).method(method).approved(false).build();
    }
}
