package com.example.tp_m2_web.domain;

import java.util.UUID;

public class Annonce {
    private UUID id;
    private String titre;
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
        return titre;
    }

    public void setTitle(String titre) {
        this.titre = titre;
    }

    public Annonce(String titre, String description) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description ne peut pas être vide");
        }
        this.titre = titre;
        this.description = description;
    }
}
