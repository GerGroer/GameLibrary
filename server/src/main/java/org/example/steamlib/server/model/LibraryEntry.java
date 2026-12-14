package org.example.steamlib.server.model;

import java.time.LocalDateTime;

public class LibraryEntry {
    private Integer id;
    private Integer userId;
    private Game game;
    private GameStatus status;
    private Integer playtimeMinutes;
    private Integer personalRating;
    private String notes;
    private LocalDateTime addedAt;

    public LibraryEntry() {
        // пустой конструктор — для Gson/мапперов
    }

    public LibraryEntry(int userId, Game game, GameStatus status) {
        this.userId = userId;
        this.game = game;
        this.status = status;
        this.addedAt = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }

    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) { this.status = status; }

    public Integer getPlaytimeMinutes() { return playtimeMinutes; }
    public void setPlaytimeMinutes(Integer playtimeMinutes) { this.playtimeMinutes = playtimeMinutes; }

    public Integer getPersonalRating() { return personalRating; }
    public void setPersonalRating(Integer personalRating) { this.personalRating = personalRating; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }
}

