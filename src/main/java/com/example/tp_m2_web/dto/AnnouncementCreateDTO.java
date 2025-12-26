package com.example.tp_m2_web.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.example.tp_m2_web.model.Condition;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnnouncementCreateDTO(
        @NotBlank(message = "Title is required")
        String title,
        @NotBlank(message = "Description is required")
        String description,
        @NotNull(message = "Condition is required")
        Condition condition,
        List<String> keywords,
        LocalDateTime publicationDate,
        String geoZone,
        boolean isDeliveryInPersonOnly
) {}
