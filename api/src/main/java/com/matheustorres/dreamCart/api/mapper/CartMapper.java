package com.matheustorres.dreamCart.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.matheustorres.dreamCart.api.dto.request.CartRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.CartResponseDTO;
import com.matheustorres.dreamCart.domain.model.Cart;

@Mapper(componentModel = "spring", uses = { UserMapper.class, CartItemMapper.class })
public interface CartMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "user", ignore = true)
    Cart toEntity(CartRequestDTO request);

    CartResponseDTO toResponseDTO(Cart cart);
}
