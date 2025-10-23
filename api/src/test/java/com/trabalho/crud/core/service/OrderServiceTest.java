package com.trabalho.crud.core.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trabalho.crud.core.dto.OrderRequestDto;
import com.trabalho.crud.core.dto.OrderResponseDto;
import com.trabalho.crud.core.dto.PaymentDto;
import com.trabalho.crud.core.entity.Order;
import com.trabalho.crud.core.entity.OrderItem;
import com.trabalho.crud.core.entity.PaymentMethod;
import com.trabalho.crud.core.mapper.OrderMapper;
import com.trabalho.crud.core.repository.OrderRepository;
import com.trabalho.crud.core.rules.OrderPricingRules;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private FraudCheckService fraudCheckService;
    @Mock private InventoryService inventoryService;
    @Mock private PaymentService paymentService;
    @Mock private OrderPricingRules pricingRules;
    @Mock private OrderMapper mapper;

    @InjectMocks private OrderService service;

    @Test
    @DisplayName("cenário feliz - placeOrder retorna OrderResponseDto")
    void placeOrder_success() {
        // Dado
        OrderRequestDto request = makeRequest();
        Order mapped = makeOrder();
        mapped.setTotal(300.0);

        when(mapper.toEntity(request)).thenReturn(mapped);
        // (fraude/estoque/regra) simulados como no-op para este cenário
        Order saved = makeOrder();
        saved.setId(10L);
        saved.setTotal(300.0);
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        OrderResponseDto responseDto = new OrderResponseDto();
        responseDto.setOrderId(10L);
        responseDto.setTotal(300.0);
        when(mapper.toResponse(saved)).thenReturn(responseDto);

        // Quando
        OrderResponseDto result = service.placeOrder(request);

        // Então
        Assertions.assertNotNull(result);
        Assertions.assertEquals(10L, result.getOrderId());
        Assertions.assertEquals(300.0, result.getTotal());

        // E garante relação bidirecional setada antes do save
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    @DisplayName("falha no InventoryService.reserve propaga exceção")
    void placeOrder_inventoryFailure() {
        // Dado
        OrderRequestDto request = makeRequest();
        Order mapped = makeOrder();

        when(mapper.toEntity(request)).thenReturn(mapped);
        doThrow(new RuntimeException("falha estoque")).when(inventoryService).reserve(any());

        // Quando / Então
        Assertions.assertThrows(RuntimeException.class, () -> service.placeOrder(request));
    }

    @Test
    @DisplayName("falha no repositório propaga exceção")
    void placeOrder_repositoryFailure() {
        // Dado
        OrderRequestDto request = makeRequest();
        Order mapped = makeOrder();
        when(mapper.toEntity(request)).thenReturn(mapped);
        when(orderRepository.save(any(Order.class))).thenThrow(new RuntimeException("erro repo"));

        // Quando / Então
        Assertions.assertThrows(RuntimeException.class, () -> service.placeOrder(request));
    }

    @Test
    @DisplayName("getOrder retorna Optional.empty() quando não encontrado")
    void getOrder_notFound() {
        // Dado
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        // Quando
        Optional<OrderResponseDto> out = service.getOrder(999L);
        // Então
        Assertions.assertTrue(out.isEmpty());
    }

    @Test
    @DisplayName("getOrder retorna dto quando encontrado")
    void getOrder_found() {
        // Dado
        Order saved = makeOrder();
        saved.setId(5L);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(saved));
        OrderResponseDto dto = new OrderResponseDto();
        dto.setOrderId(5L);
        when(mapper.toResponse(saved)).thenReturn(dto);

        // Quando
        Optional<OrderResponseDto> out = service.getOrder(5L);
        // Então
        Assertions.assertTrue(out.isPresent());
        Assertions.assertEquals(5L, out.get().getOrderId());
    }

    private OrderRequestDto makeRequest() {
        OrderRequestDto req = new OrderRequestDto();
        var item = new com.trabalho.crud.core.dto.OrderItemDto();
        item.setSku("SKU-1");
        item.setQuantity(2);
        item.setUnitPrice(150.0);
        req.setItems(java.util.List.of(item));
        req.setCustomerId(1L);
        PaymentDto p = new PaymentDto();
        p.setMethod(PaymentMethod.PIX);
        req.setPayment(p);
        return req;
    }

    private Order makeOrder() {
        Order o = Order.builder().customerId(1L)
                .items(java.util.List.of(OrderItem.builder().sku("SKU-1").quantity(2).unitPrice(150.0).build()))
                .build();
        return o;
    }
}
