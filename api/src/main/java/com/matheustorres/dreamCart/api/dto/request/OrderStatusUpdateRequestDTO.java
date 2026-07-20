package com.matheustorres.dreamCart.api.dto.request;

import com.matheustorres.dreamCart.domain.enums.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequestDTO(
        @NotNull(message = "Status é obrigatório") OrderStatus status) {

}
