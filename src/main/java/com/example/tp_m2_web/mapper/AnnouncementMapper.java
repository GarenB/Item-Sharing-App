package com.example.tp_m2_web.mapper;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.dto.AnnouncementResponseDTO;

public class AnnouncementMapper {
    public static AnnouncementResponseDTO toDTO(Announcement announcement) {
        return new AnnouncementResponseDTO(
            announcement.getId(), 
            announcement.getTitle(), 
            announcement.getDescription(),
            announcement.getCondition(),
            announcement.getKeywords(),
            announcement.getPublicationDate(),
            announcement.getGeoZone(),
            announcement.isDeliveryInPersonOnly(),
            announcement.getUserId()
        );
    }

    public static Announcement toDomain(AnnouncementCreateDTO dto) {
        return new Announcement(
            dto.title(),
            dto.description(),
            dto.condition(),
            dto.keywords(),
            dto.publicationDate(),
            dto.geoZone(),
            dto.isDeliveryInPersonOnly(),
            null
        );
    }
}
