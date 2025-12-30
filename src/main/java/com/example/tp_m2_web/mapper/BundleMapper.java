package com.example.tp_m2_web.mapper;

import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.dto.BundleResponseDTO;

import java.util.stream.Collectors;

public class BundleMapper {

    public static BundleResponseDTO toDTO(Bundle bundle) {
        if (bundle == null)
            return null;

        return new BundleResponseDTO(
                bundle.getId(),
                bundle.getUserId(),
                bundle.getAnnouncements().stream()
                        .map(AnnouncementMapper::toDTO)
                        .collect(Collectors.toList()));
    }
}