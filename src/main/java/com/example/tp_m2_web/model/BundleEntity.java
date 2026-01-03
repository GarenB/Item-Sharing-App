package com.example.tp_m2_web.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class BundleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @OneToMany(mappedBy = "bundle", cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    private List<AnnouncementEntity> announcements = new ArrayList<>();

    public BundleEntity() {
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

    public List<AnnouncementEntity> getAnnouncements() {
        return announcements;
    }

    public void setAnnouncements(List<AnnouncementEntity> announcements) {
        this.announcements = announcements;
    }

    public void addAnnouncement(AnnouncementEntity announcement) {
        announcements.add(announcement);
        announcement.setBundle(this);
    }
}