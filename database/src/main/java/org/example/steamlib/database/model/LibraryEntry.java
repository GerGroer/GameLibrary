package org.example.steamlib.database.model;

import java.time.LocalDateTime;

public class LibraryEntry {

    private int id;
    private int userId;
    private int gameId;
    private GameStatus status;
    private int playtimeMinutes;
    private Integer personalRating;
    private String notes;
    private LocalDateTime addedAt;

    public LibraryEntry() {
    }

    public LibraryEntry(int id, int userId, int gameId,
                        GameStatus status, int playtimeMinutes,
                        Integer personalRating, String notes,
                        LocalDateTime addedAt) {
        this.id = id;
        this.userId = userId;
        this.gameId = gameId;
        this.status = status;
        this.playtimeMinutes = playtimeMinutes;
        this.personalRating = personalRating;
        this.notes = notes;
        this.addedAt = addedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public int getPlaytimeMinutes() {
        return playtimeMinutes;
    }

    public void setPlaytimeMinutes(int playtimeMinutes) {
        this.playtimeMinutes = playtimeMinutes;
    }

    public Integer getPersonalRating() {
        return personalRating;
    }

    public void setPersonalRating(Integer personalRating) {
        this.personalRating = personalRating;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }
}
