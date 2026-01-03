package com.example.tp_m2_web.model;

public enum DeliveryMethod {
    IN_PERSON("In Person"),
    SHIPPED("Shipped");

    private final String label;

    DeliveryMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}