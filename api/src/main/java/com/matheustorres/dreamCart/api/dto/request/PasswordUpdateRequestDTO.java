package com.matheustorres.dreamCart.api.dto.request;

import jakarta.validation.constraints.NotBlank;

public record PasswordUpdateRequestDTO(
        @NotBlank(message = "Senha atual é obrigatória") String currentPassword,
        @NotBlank(message = "Nova senha é obrigatória") String newPassword) {

}
