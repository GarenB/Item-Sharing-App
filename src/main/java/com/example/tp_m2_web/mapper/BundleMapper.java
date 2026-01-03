package com.example.tp_m2_web.mapper;

import org.mapstruct.Mapper;

import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.dto.BundleResponseDTO;

@Mapper(componentModel = "spring", uses = AnnouncementMapper.class)
public interface BundleMapper {

    BundleResponseDTO toDTO(Bundle bundle);
}
