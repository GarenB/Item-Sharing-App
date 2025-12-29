package com.example.tp_m2_web.domain;

import java.util.List;
import java.util.UUID;

import com.example.tp_m2_web.model.Condition;

public class Search {
    private UUID id;
    private Condition condition;
    private List<String> keywords;
    private String geoZone;
    private boolean isDeliveryInPerson;
    private UUID userId;
    private boolean isNotificationEnabled;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public boolean isNotificationEnabled() {
        return isNotificationEnabled;
    }

    public void setNotificationEnabled(boolean isNotificationEnabled) {
        this.isNotificationEnabled = isNotificationEnabled;
    }

    public Search() {}   

    public Search(Condition condition, List<String> keywords, String geoZone, boolean isDeliveryInPerson, UUID userId, boolean isNotificationEnabled) {
        this.condition = condition;
        this.keywords = keywords;
        this.geoZone = geoZone;
        this.isDeliveryInPerson = isDeliveryInPerson;
        this.userId = userId;
        this.isNotificationEnabled = isNotificationEnabled;
    }
}
