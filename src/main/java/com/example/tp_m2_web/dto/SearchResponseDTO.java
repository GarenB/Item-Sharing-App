package com.example.tp_m2_web.dto;

import java.util.List;
import java.util.UUID;

import com.example.tp_m2_web.model.Condition;

public record SearchResponseDTO(
    UUID id,
    Condition condition,
    List<String> keywords,
    String geoZone,
    boolean deliveryInPerson,
    boolean notificationEnabled,
    UUID userId
) {}
