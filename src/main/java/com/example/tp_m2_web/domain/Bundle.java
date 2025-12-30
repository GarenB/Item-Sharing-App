package com.example.tp_m2_web.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Bundle {
    private UUID id;
    private UUID userId;
    private List<Announcement> announcements;

    public Bundle() {

    }

    public Bundle(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required to create a bundle");
        }

        this.id = UUID.randomUUID();
        this.userId = userId;
        this.announcements = new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public List<Announcement> getAnnouncements() {
        return announcements;
    }

    public void addAnnouncement(Announcement announcement) {
        if (!announcement.getUserId().equals(this.userId)) {
            throw new IllegalArgumentException("Cannot add an announcement from a different user");
        }
        this.announcements.add(announcement);
    }
}
