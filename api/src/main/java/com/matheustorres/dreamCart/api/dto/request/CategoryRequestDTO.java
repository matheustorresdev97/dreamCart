package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequestDTO(
        @NotBlank(message = "Nome da Categoria é Obrigatório") String name) {

}
