package com.matheustorres.dreamCart.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.matheustorres.dreamCart.api.dto.request.CartItemRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.CartItemResponseDTO;
import com.matheustorres.dreamCart.domain.model.CartItem;

@Mapper(componentModel = "spring", uses = ProductMapper.class)
public interface CartItemMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unitPrice", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "cart", ignore = true)
    CartItem toEntity(CartItemRequestDTO request);

    @Mapping(target = "cartId", source = "cart.id")
    CartItemResponseDTO toResponseDTO(CartItem cartItem);
}
