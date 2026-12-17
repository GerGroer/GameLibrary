package org.example.steamlib.server.mapper;

import org.example.steamlib.common.dto.GameDto;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.database.model.Game;
import org.example.steamlib.database.model.GameStatus;
import org.example.steamlib.database.model.LibraryEntry;
import org.example.steamlib.server.api.RawgGameDetails;

import java.util.ArrayList;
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
        target.setGenres(d.genres() == null ? new ArrayList<>() : d.genres());
    }

    public static GameDto toDto(Game g) {
        List<String> genres = g.getGenres() == null ? List.of() : List.copyOf(g.getGenres());
        return new GameDto(g.getId(), g.getTitle(), g.getDescription(), genres, g.getCoverUrl());
    }

    public static LibraryEntryDto toDto(LibraryEntry e, Game game) {
        return new LibraryEntryDto(
                e.getGameId(),
                game != null ? game.getTitle() : "",
                toProtocolStatus(e.getStatus()),
                e.getPersonalRating(),
                e.getNotes(),
                game != null ? toDto(game) : null);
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
