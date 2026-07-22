package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequestDTO(
        @NotBlank(message = "Primeiro nome é obrigatório") String firstName,
        @NotBlank(message = "Sobrenome é obrigatório") String lastName,
        @NotBlank(message = "Email é obrigatório") @Email(message = "Email inválido") String email) {

}
