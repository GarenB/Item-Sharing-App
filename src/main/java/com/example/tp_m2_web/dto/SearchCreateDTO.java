package com.example.tp_m2_web.dto;

import java.util.List;

import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.DeliveryMethod;

public record SearchCreateDTO(
    Condition condition,
    List<String> keywords,
    String geoZone,
    DeliveryMethod deliveryMethod,
    boolean notificationEnabled
) {}