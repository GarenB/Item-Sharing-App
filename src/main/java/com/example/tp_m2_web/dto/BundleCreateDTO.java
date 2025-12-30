package com.example.tp_m2_web.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record BundleCreateDTO(
        @NotEmpty(message = "A bundle must contain at least one announcement") List<UUID> announcementIds) {
}
