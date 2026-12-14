package org.example.steamlib.database.model;

import java.time.LocalDateTime;

public class User {

    private int id;
    private String username;
    private String steamId;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(int id, String username, String steamId,
                LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.steamId = steamId;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSteamId() {
        return steamId;
    }

    public void setSteamId(String steamId) {
        this.steamId = steamId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}