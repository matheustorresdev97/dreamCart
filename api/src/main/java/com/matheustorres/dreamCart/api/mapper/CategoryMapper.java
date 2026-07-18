package com.matheustorres.dreamCart.api.mapper;

import org.mapstruct.Mapper;

import com.matheustorres.dreamCart.api.dto.request.CategoryRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.CategoryResponseDTO;
import com.matheustorres.dreamCart.domain.model.Category;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    Category toEntity(CategoryRequestDTO request);

    CategoryResponseDTO toResponseDTO(Category category);
}
