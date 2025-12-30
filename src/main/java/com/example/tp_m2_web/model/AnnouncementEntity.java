package com.example.tp_m2_web.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

@Entity
public class AnnouncementEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String title;
    private String description;
    @Enumerated(EnumType.STRING)
    private Condition condition;
    @ElementCollection
    private List<String> keywords;
    private LocalDateTime publicationDate;
    private String geoZone;
    private boolean isDeliveryInPerson;
    @Column(nullable = false)
    private UUID userId;

    @ManyToOne
    // bundle id is saved in each announcement
    @JoinColumn(name = "bundle_id")
    private BundleEntity bundle;

    @PrePersist
    protected void onCreate() {
        this.publicationDate = LocalDateTime.now();
    }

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

    public boolean isDeliveryInPerson() {
        return isDeliveryInPerson;
    }

    public void setDeliveryInPerson(boolean isDeliveryInPerson) {
        this.isDeliveryInPerson = isDeliveryInPerson;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public BundleEntity getBundle() {
        return bundle;
    }

    public void setBundle(BundleEntity bundle) {
        this.bundle = bundle;
    }
}
