package com.example.tp_m2_web.dto;

import jakarta.validation.constraints.NotBlank;

public record AnnouncementCreateDTO(
        @NotBlank(message = "Title is required")
        String title,
        @NotBlank(message = "Description is required")
        String description
) {}
