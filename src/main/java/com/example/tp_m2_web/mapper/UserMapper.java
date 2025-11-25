package com.example.tp_m2_web.mapper;

import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.dto.UserCreateDTO;
import com.example.tp_m2_web.dto.UserResponseDTO;

public class UserMapper {
    public static UserResponseDTO toDTO(User user) {
        return new UserResponseDTO(
            user.getUsername(),
            user.getEmail()
        );
    }

    public static User toDomain(UserCreateDTO dto) {
        return new User(
            dto.username(),
            dto.email(),
            dto.password()
        );
    }
}
