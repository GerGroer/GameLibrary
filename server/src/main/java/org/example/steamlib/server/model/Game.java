package org.example.steamlib.server.model;

public class Game {
    private Integer id;
    private Integer rawgId;
    private Integer steamAppId;
    private String title;
    private String description;
    private String genre;
    private String coverUrl;
    private Double metacriticRating;

    public Game() {
        // пустой конструктор — нужен Gson и репозиториям
    }

    public Game(String title) {
        this.title = title;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getRawgId() { return rawgId; }
    public void setRawgId(Integer rawgId) { this.rawgId = rawgId; }

    public Integer getSteamAppId() { return steamAppId; }
    public void setSteamAppId(Integer steamAppId) { this.steamAppId = steamAppId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public Double getMetacriticRating() { return metacriticRating; }
    public void setMetacriticRating(Double metacriticRating) { this.metacriticRating = metacriticRating; }
}
