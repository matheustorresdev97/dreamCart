package com.matheustorres.dreamCart.api.dto.response;

import lombok.Builder;

@Builder
public record UserResponseDTO(Long id, String firstName, String lastName, String email) {
}
