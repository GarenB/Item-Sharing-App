package com.example.tp_m2_web.dto;

import java.util.UUID;

public class AnnouncementDTO {
    private UUID id;
    private String title;
    private String description;

    public AnnouncementDTO() {}

    public AnnouncementDTO(UUID id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitre(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
