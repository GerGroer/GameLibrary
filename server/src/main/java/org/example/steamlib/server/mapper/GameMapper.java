package org.example.steamlib.server.mapper;

import org.example.steamlib.common.dto.GameDto;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.server.api.RawgGameDetails;
import org.example.steamlib.server.model.Game;
import org.example.steamlib.server.model.GameStatus;
import org.example.steamlib.server.model.LibraryEntry;

import java.util.Arrays;
import java.util.List;

public final class GameMapper {

    /** RAWG-детали → новая сущность (id проставит репозиторий при save). */
    public static Game toGame(RawgGameDetails d) {
        Game g = new Game(d.title());
        applyDetails(g, d);
        return g;
    }

    /** Дозаполнение деталей в существующей игре: id и steamAppId не трогаем. */
    public static void applyDetails(Game target, RawgGameDetails d) {
        target.setDescription(d.description());
        target.setCoverUrl(d.coverUrl());
        target.setRawgId(d.rawgId());
        target.setGenre(d.genres() == null ? "" : String.join(", ", d.genres()));
    }

    /** Строка из БД → список для DTO. Пустая строка даёт пустой список. */
    public static List<String> toGenreList(String genres) {
        if (genres == null || genres.isBlank()) return List.of();
        return Arrays.stream(genres.split(",\\s*"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public static GameDto toDto(Game g) {
        return new GameDto(
                g.getId(),
                g.getTitle(),
                g.getDescription(),
                toGenreList(g.getGenre()),
                g.getCoverUrl());
    }

    public static LibraryEntryDto toDto(LibraryEntry e, Game game) {
        return new LibraryEntryDto(
                e.getId(),
                game != null ? game.getTitle() : "",
                toProtocolStatus(e.getStatus()),
                e.getPersonalRating(),
                e.getNotes());
    }

    /** Домен → протокол. */
    public static LibraryStatus toProtocolStatus(GameStatus status) {
        if (status == null) throw new IllegalArgumentException("Статус записи не задан");
        return LibraryStatus.valueOf(status.name());
    }

    /** Протокол → домен. */
    public static GameStatus fromProtocolStatus(LibraryStatus status) {
        if (status == null) throw new IllegalArgumentException("Статус не задан");
        return GameStatus.valueOf(status.name());
    }

    private GameMapper() {}
}
