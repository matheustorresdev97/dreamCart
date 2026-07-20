package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.NotNull;

public record OrderRequestDTO(
        @NotNull(message = "ID do usuário é obrigatório") Long userId) {

}
