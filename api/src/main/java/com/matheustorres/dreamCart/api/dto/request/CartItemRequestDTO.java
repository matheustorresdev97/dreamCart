package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemRequestDTO(
        @NotNull(message = "ID do carrinho é obrigatório") Long cartId,
        @NotNull(message = "ID do produto é obrigatório") Long productId,
        @Positive(message = "Quantidade deve ser maior que zero") int quantity) {

}
