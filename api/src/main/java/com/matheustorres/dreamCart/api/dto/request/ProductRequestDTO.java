package com.matheustorres.dreamCart.api.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequestDTO(
        @NotBlank(message = "Nome é obrigatório") @Size(max = 100) String name,
        @Size(max = 500) String brand,
        @NotNull(message = "Preço é obrigatório") @Positive BigDecimal price,
        @PositiveOrZero(message = "Quantidade de estoque não pode ser negativa") int inventory,
        @Size(max = 500) String description,
        @NotNull(message = "ID da categoria é obrigatório") Long categoryId) {

}
