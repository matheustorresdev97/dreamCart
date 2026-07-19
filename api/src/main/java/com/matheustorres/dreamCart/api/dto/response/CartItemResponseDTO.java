package com.matheustorres.dreamCart.api.dto.response;

import java.math.BigDecimal;

import lombok.Builder;

@Builder
public record CartItemResponseDTO(
        Long id,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice,
        ProductResponseDTO product,
        Long cartId) {

}
