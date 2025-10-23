package com.trabalho.crud.core.mapper;

import com.trabalho.crud.core.dto.OrderRequestDto;
import com.trabalho.crud.core.dto.OrderResponseDto;
import com.trabalho.crud.core.entity.Order;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-23T18:35:23-0300",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.44.0.v20251001-1143, environment: Java 21.0.8 (Eclipse Adoptium)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public Order toEntity(OrderRequestDto dto) {
        if ( dto == null ) {
            return null;
        }

        Order.Builder order = Order.builder();

        order.customerId( dto.getCustomerId() );
        order.items( OrderMapper.toItems( dto.getItems() ) );

        return order.build();
    }

    @Override
    public OrderResponseDto toResponse(Order order) {
        if ( order == null ) {
            return null;
        }

        OrderResponseDto orderResponseDto = new OrderResponseDto();

        orderResponseDto.setOrderId( order.getId() );
        orderResponseDto.setTotal( order.getTotal() );
        orderResponseDto.setDiscountApplied( order.getDiscountApplied() );
        orderResponseDto.setShipping( order.getShipping() );
        orderResponseDto.setStatus( order.getStatus() );

        return orderResponseDto;
    }
}
