package com.example.tp_m2_web.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.example.tp_m2_web.model.Condition;

public class Announcement {
    private UUID id;
    private String title;
    private String description;
    private Condition condition;
    private List<String> keywords;
    private LocalDateTime publicationDate;
    private String geoZone;
    private boolean isDeliveryInPersonOnly;
    private UUID userId;
    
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

    public Condition getCondition() {
        return condition;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public LocalDateTime getPublicationDate() {
        return publicationDate;
    }

    public void setPublicationDate(LocalDateTime publicationDate) {
        this.publicationDate = publicationDate;
    }

    public String getGeoZone() {
        return geoZone;
    }

    public void setGeoZone(String geoZone) {
        this.geoZone = geoZone;
    }

    public boolean isDeliveryInPersonOnly() {
        return isDeliveryInPersonOnly;
    }

    public void setDeliveryInPersonOnly(boolean isDeliveryInPersonOnly) {
        this.isDeliveryInPersonOnly = isDeliveryInPersonOnly;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Announcement() {
    }

    public Announcement(String title, String description, Condition condition, List<String> keywords, LocalDateTime publicationDate, String geoZone, boolean isDeliveryInPersonOnly, UUID userId) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title cannot be null or blank");
        }
        this.title = title;
        this.description = description;
        this.condition = condition;
        this.keywords = keywords;
        this.publicationDate = publicationDate;
        this.geoZone = geoZone;
        this.isDeliveryInPersonOnly = isDeliveryInPersonOnly;
        this.userId = userId;
    }

    public Announcement(UUID id, String title, String description, Condition condition, List<String> keywords, LocalDateTime publicationDate, String geoZone, boolean isDeliveryInPersonOnly, UUID userId) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title cannot be null or blank");
        }
        this.id = id;
        this.title = title;
        this.description = description;
        this.condition = condition;
        this.keywords = keywords;
        this.publicationDate = publicationDate;
        this.geoZone = geoZone;
        this.isDeliveryInPersonOnly = isDeliveryInPersonOnly;
        this.userId = userId;
    }
}
