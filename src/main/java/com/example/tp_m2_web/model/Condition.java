package com.example.tp_m2_web.model;

public enum Condition {
    NEW("New"),
    LIKE_NEW("Like new"),
    VERY_GOOD("Very good"),
    GOOD("Good"),
    FAIR("Fair"),
    POOR("Poor");

    private final String label;

    Condition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

