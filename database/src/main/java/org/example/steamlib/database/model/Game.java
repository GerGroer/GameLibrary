package org.example.steamlib.database.model;

public class Game {

    private int id;
    private Integer rawgId;
    private Integer steamAppId;
    private String title;
    private String description;
    private String coverUrl;
    private Double metacriticRating;

    public Game() {
    }

    public Game(int id, Integer rawgId, Integer steamAppId,
                String title, String description,
                String coverUrl, Double metacriticRating) {
        this.id = id;
        this.rawgId = rawgId;
        this.steamAppId = steamAppId;
        this.title = title;
        this.description = description;
        this.coverUrl = coverUrl;
        this.metacriticRating = metacriticRating;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getRawgId() {
        return rawgId;
    }

    public void setRawgId(Integer rawgId) {
        this.rawgId = rawgId;
    }

    public Integer getSteamAppId() {
        return steamAppId;
    }

    public void setSteamAppId(Integer steamAppId) {
        this.steamAppId = steamAppId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public Double getMetacriticRating() {
        return metacriticRating;
    }

    public void setMetacriticRating(Double metacriticRating) {
        this.metacriticRating = metacriticRating;
    }
}