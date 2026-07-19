package com.matheustorres.dreamCart.api.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;

@Builder
public record CartResponseDTO(
        Long id,
        BigDecimal totalAmount,
        UserResponseDTO user,
        List<CartItemResponseDTO> items) {

}
