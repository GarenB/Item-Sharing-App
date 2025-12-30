package com.example.tp_m2_web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.dto.AnnouncementResponseDTO;

@Mapper(componentModel = "spring")
public interface AnnouncementMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "publicationDate", ignore = true)
    Announcement updateFromDto(AnnouncementCreateDTO dto, @MappingTarget Announcement existing);

    AnnouncementResponseDTO toDTO(Announcement announcement);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    Announcement toDomain(AnnouncementCreateDTO dto);
}
