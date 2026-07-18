package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.NotNull;

public record ImageRequestDTO(
        @NotNull(message = "ID do produto é obrigatório") Long productId) {

}
