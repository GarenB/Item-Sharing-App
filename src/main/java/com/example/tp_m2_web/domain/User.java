package com.example.tp_m2_web.domain;

import java.util.List;
import java.util.UUID;

public class User {
    private UUID id;
    private String username;
    private String email;
    private String password;
    private List<UUID> favoritesIds;

    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public List<UUID> getFavoritesIds() {
        return favoritesIds;
    }

    public void setFavoritesIds(List<UUID> favoritesIds) {
        this.favoritesIds = favoritesIds;
    }

    public User(String username, String email, String password, List<UUID> favoritesIds) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.favoritesIds = favoritesIds;
    }
}
