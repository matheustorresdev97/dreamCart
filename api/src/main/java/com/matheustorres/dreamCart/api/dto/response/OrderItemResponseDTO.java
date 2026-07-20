package com.matheustorres.dreamCart.api.dto.response;

import java.math.BigDecimal;

import lombok.Builder;

@Builder
public record OrderItemResponseDTO(
        Long id,
        int quantity,
        BigDecimal price,
        ProductResponseDTO product,
        Long orderId) {

}
