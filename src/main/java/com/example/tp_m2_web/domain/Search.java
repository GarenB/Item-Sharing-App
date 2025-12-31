package com.example.tp_m2_web.domain;

import java.util.List;
import java.util.UUID;

import com.example.tp_m2_web.model.Condition;

public class Search {
    private UUID id;
    private Condition condition;
    private List<String> keywords;
    private String geoZone;
    private boolean deliveryInPerson;
    private UUID userId;
    private boolean notificationEnabled;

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

    public boolean getDeliveryInPerson() {
        return deliveryInPerson;
    }

    public void setDeliveryInPerson(boolean deliveryInPerson) {
        this.deliveryInPerson = deliveryInPerson;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public boolean getNotificationEnabled() {
        return notificationEnabled;
    }

    public void setNotificationEnabled(boolean notificationEnabled) {
        this.notificationEnabled = notificationEnabled;
    }

    public Search() {}   

    public Search(Condition condition, List<String> keywords, String geoZone, boolean deliveryInPerson, UUID userId, boolean notificationEnabled) {
        this.condition = condition;
        this.keywords = keywords;
        this.geoZone = geoZone;
        this.deliveryInPerson = deliveryInPerson;
        this.userId = userId;
        this.notificationEnabled = notificationEnabled;
    }
}
