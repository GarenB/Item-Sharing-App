package com.example.tp_m2_web.dto;

import java.util.List;
import java.util.UUID;

public record BundleResponseDTO(
        UUID id,
        UUID userId,
        List<AnnouncementResponseDTO> announcements) {
}