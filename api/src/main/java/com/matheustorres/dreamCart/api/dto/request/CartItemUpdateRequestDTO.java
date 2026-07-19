package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.Positive;

public record CartItemUpdateRequestDTO(
        @Positive(message = "Quantidade deve ser maior que zero") int quantity) {

}
