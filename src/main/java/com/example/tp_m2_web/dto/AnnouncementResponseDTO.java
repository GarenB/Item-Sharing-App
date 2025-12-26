package com.example.tp_m2_web.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.example.tp_m2_web.model.Condition;

public record AnnouncementResponseDTO(
    UUID id,
    String title,
    String description,
    Condition condition,
    List<String> keywords,
    LocalDateTime publicationDate,
    String geoZone,
    boolean isDeliveryInPersonOnly,
    UUID userId
) {}
