package com.matheustorres.dreamCart.api.dto.response;

import lombok.Builder;

@Builder
public record ImageResponseDTO(
        Long id,
        ProductResponseDTO product,
        String fileName,
        String fileType,
        String downloadUrl) {

}
