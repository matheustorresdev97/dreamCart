package com.matheustorres.dreamCart.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.matheustorres.dreamCart.api.dto.request.ProductRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.ProductResponseDTO;
import com.matheustorres.dreamCart.domain.model.Product;

@Mapper(componentModel = "spring", uses = CategoryMapper.class)
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "images", ignore = true)
    Product toEntity(ProductRequestDTO request);

    ProductResponseDTO toResponseDTO(Product product);
}
