package com.matheustorres.dreamCart.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.matheustorres.dreamCart.api.dto.request.OrderItemRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.OrderItemResponseDTO;
import com.matheustorres.dreamCart.domain.model.OrderItem;

@Mapper(componentModel = "spring", uses = ProductMapper.class)
public interface OrderItemMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "price", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "order", ignore = true)
    OrderItem toEntity(OrderItemRequestDTO request);

    @Mapping(target = "orderId", source = "order.id")
    OrderItemResponseDTO toResponseDTO(OrderItem orderItem);
}
