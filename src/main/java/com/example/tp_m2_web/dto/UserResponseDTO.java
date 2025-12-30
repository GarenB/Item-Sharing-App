package com.example.tp_m2_web.dto;

import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String username,
        String email
) {}

