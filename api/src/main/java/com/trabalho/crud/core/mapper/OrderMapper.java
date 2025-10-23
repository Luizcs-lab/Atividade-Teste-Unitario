package com.trabalho.crud.core.mapper;

import java.util.ArrayList;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.trabalho.crud.core.dto.OrderItemDto;
import com.trabalho.crud.core.dto.OrderRequestDto;
import com.trabalho.crud.core.dto.OrderResponseDto;
import com.trabalho.crud.core.entity.Order;
import com.trabalho.crud.core.entity.OrderItem;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customerId", source = "customerId")
    @Mapping(target = "items", source = "items", qualifiedByName = "toItems")
    @Mapping(target = "total", ignore = true)
    @Mapping(target = "discountApplied", ignore = true)
    @Mapping(target = "shipping", ignore = true)
    @Mapping(target = "status", ignore = true)
    Order toEntity(OrderRequestDto dto);

    @Named("toItems")
    public static List<OrderItem> toItems(List<OrderItemDto> items) {
        if (items == null) return new ArrayList<>();
        List<OrderItem> list = new ArrayList<>();
        for (OrderItemDto i : items) {
            OrderItem it = OrderItem.builder()
                .sku(i.getSku())
                .quantity(i.getQuantity())
                .unitPrice(i.getUnitPrice())
                .build();
            list.add(it);
        }
        return list;
    }

    @Mapping(target = "orderId", source = "id")
    OrderResponseDto toResponse(Order order);
}
