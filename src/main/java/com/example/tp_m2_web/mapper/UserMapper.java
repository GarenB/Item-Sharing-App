package com.example.tp_m2_web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.dto.UserCreateDTO;
import com.example.tp_m2_web.dto.UserResponseDTO;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    User updateFromDto(UserCreateDTO dto, @MappingTarget User existing);

    UserResponseDTO toDTO(User user);

    @Mapping(target = "id", ignore = true)
    User toDomain(UserCreateDTO dto);
}
