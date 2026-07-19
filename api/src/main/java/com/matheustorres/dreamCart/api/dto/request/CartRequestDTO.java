package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.NotNull;

public record CartRequestDTO(
        @NotNull(message = "ID do usuário é obrigatório") Long userId) {

}
