package com.matheustorres.dreamCart.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.matheustorres.dreamCart.domain.enums.OrderStatus;

import lombok.Builder;

@Builder
public record OrderResponseDTO(
        Long id,
        LocalDate orderDate,
        BigDecimal totalAmount,
        OrderStatus orderStatus,
        UserResponseDTO user,
        List<OrderItemResponseDTO> items) {

}
