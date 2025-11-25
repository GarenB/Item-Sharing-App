package com.example.tp_m2_web.mapper;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.dto.AnnouncementResponseDTO;

public class AnnouncementMapper {
    public static AnnouncementResponseDTO toDTO(Announcement announcement) {
        return new AnnouncementResponseDTO(
            announcement.getId(), 
            announcement.getTitle(), 
            announcement.getDescription()
        );
    }

    public static Announcement toDomain(AnnouncementCreateDTO dto) {
        return new Announcement(
            dto.title(),
            dto.description()
        );
    }
}
