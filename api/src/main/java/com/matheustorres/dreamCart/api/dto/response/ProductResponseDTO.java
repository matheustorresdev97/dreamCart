package com.matheustorres.dreamCart.api.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponseDTO(
        Long id,
        String name,
        String brand,
        BigDecimal price,
        int inventory,
        String description,
        CategoryResponseDTO category,
        List<Long> imageIds) {

}
