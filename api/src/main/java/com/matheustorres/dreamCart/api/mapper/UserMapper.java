package com.matheustorres.dreamCart.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.matheustorres.dreamCart.api.dto.request.UserRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.UserResponseDTO;
import com.matheustorres.dreamCart.domain.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cart", ignore = true)
    User toEntity(UserRequestDTO request);

    UserResponseDTO toResponseDTO(User user);
}
