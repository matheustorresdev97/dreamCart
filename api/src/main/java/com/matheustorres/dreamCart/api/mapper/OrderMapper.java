package com.matheustorres.dreamCart.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.matheustorres.dreamCart.api.dto.request.OrderRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.OrderResponseDTO;
import com.matheustorres.dreamCart.domain.model.Order;

@Mapper(componentModel = "spring", uses = { UserMapper.class, OrderItemMapper.class })
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderDate", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "orderStatus", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "user", ignore = true)
    Order toEntity(OrderRequestDTO request);

    @Mapping(target = "items", source = "orderItems")
    OrderResponseDTO toResponseDTO(Order order);
}
