package com.matheustorres.dreamCart.api.dto.response;

import lombok.Builder;

@Builder
public record AuthResponseDTO(String token, String tokenType, long expiresIn) {
}
