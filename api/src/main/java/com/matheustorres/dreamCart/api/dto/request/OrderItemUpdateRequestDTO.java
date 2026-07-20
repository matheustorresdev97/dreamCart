package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.Positive;

public record OrderItemUpdateRequestDTO(
        @Positive(message = "Quantidade deve ser maior que zero") int quantity) {

}
