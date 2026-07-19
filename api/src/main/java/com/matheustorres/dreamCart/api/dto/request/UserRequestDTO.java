package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequestDTO(
        @NotBlank(message = "Primeiro nome é obrigatório") String firstName,
        @NotBlank(message = "Sobrenome é obrigatório") String lastName,
        @NotBlank(message = "Email é obrigatório") @Email(message = "Email inválido") String email,
        @NotBlank(message = "Senha é obrigatória") String password) {

}
