package com.example.tp_m2_web.dto;

import java.util.List;
import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String username,
        String email,
        List<UUID> favoritesIds
) {}

