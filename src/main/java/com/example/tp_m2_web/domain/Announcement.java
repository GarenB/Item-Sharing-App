package com.example.tp_m2_web.domain;

import java.util.UUID;

public class Announcement {
    private UUID id;
    private String title;
    private String description;
    
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Announcement(UUID id, String title, String description) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Le title ne peut pas être vide");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description ne peut pas être vide");
        }
        this.id = id;
        this.title = title;
        this.description = description;
    }
}
