package com.example.tp_m2_web.model;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class AnnonceEntity {
    @Id private UUID id =  UUID.randomUUID();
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
}
