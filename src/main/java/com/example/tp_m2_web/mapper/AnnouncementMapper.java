package com.example.tp_m2_web.mapper;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementDTO;

public class AnnouncementMapper {
    public static AnnouncementDTO toDTO(Announcement announcement) {
        return new AnnouncementDTO(
            announcement.getId(), 
            announcement.getTitle(), 
            announcement.getDescription()
        );
    }

    public static Announcement toDomain(AnnouncementDTO dto) {
        return new Announcement(
            dto.getId(),
            dto.getTitle(),
            dto.getDescription()
        );
    }
}
