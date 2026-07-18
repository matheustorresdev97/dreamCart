package com.matheustorres.dreamCart.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.matheustorres.dreamCart.api.dto.response.ImageResponseDTO;
import com.matheustorres.dreamCart.domain.model.Image;

@Mapper(componentModel = "spring", uses = ProductMapper.class)
public interface ImageMapper {

    @Mapping(target = "downloadUrl", expression = "java(\"/api/images/\" + image.getId() + \"/download\")")
    ImageResponseDTO toResponseDTO(Image image);
}
