package com.matheustorres.dreamCart.api.dto.response;

import lombok.Builder;

@Builder
public record CategoryResponseDTO(Long id, String name) {

}
