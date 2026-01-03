package com.example.tp_m2_web.mapper;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.example.tp_m2_web.domain.User;
import com.example.tp_m2_web.dto.UserCreateDTO;
import com.example.tp_m2_web.dto.UserResponseDTO;
@Component
public class UserMapper {

    public User updateFromDto(UserCreateDTO dto, User existing) {
        if ( dto == null ) {
            return existing;
        }

        existing.setUsername( dto.username() );
        existing.setEmail( dto.email() );
        existing.setPassword( dto.password() );

        return existing;
    }

    public UserResponseDTO toDTO(User user) {
        if ( user == null ) {
            return null;
        }

        UUID id = null;
        String username = null;
        String email = null;
        List<UUID> favoritesIds = user.getFavoritesIds() != null 
                                  ? user.getFavoritesIds() 
                                  : List.of();

        id = user.getId();
        username = user.getUsername();
        email = user.getEmail();
        UserResponseDTO userResponseDTO = new UserResponseDTO( id, username, email, favoritesIds );

        return userResponseDTO;
    }

    public User toDomain(UserCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        String username = null;
        String email = null;
        String password = null;
        List<UUID> emptyFavorites = List.of();

        username = dto.username();
        email = dto.email();
        password = dto.password();

        User user = new User( username, email, password, emptyFavorites );

        return user;
    }
}
