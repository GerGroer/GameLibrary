package org.example.steamlib.server.mapper;

import org.example.steamlib.common.dto.GameDto;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.server.api.RawgGameDetails;
import org.example.steamlib.server.model.Game;
import org.example.steamlib.server.model.GameStatus;
import org.example.steamlib.server.model.LibraryEntry;

public final class GameMapper {

    /** RAWG-детали → новая сущность (id проставит репозиторий при save). */
    public static Game toGame(RawgGameDetails d) {
        Game g = new Game(d.title());
        g.setDescription(d.description());
        g.setCoverUrl(d.coverUrl());
        g.setRawgId(d.rawgId());
        g.setGenre(d.genres() == null ? "" : String.join(", ", d.genres()));
        return g;
    }

    /** Дозаполнение деталей в существующей игре: id и steamAppId не трогаем. */
    public static void applyDetails(Game target, RawgGameDetails d) {
        target.setDescription(d.description());
        target.setCoverUrl(d.coverUrl());
        target.setRawgId(d.rawgId());
        target.setGenre(d.genres() == null ? "" : String.join(", ", d.genres()));
    }

    public static GameDto toDto(Game g) {
        return new GameDto(
                g.getId(),
                g.getTitle(),
                g.getDescription(),
                g.getGenre(),
                g.getCoverUrl());
    }

    public static LibraryEntryDto toDto(LibraryEntry e) {
        Game game = e.getGame();
        return new LibraryEntryDto(
                game != null ? game.getId() : 0,
                game != null ? game.getTitle() : "",
                toProtocolStatus(e.getStatus()),
                e.getPersonalRating(),
                e.getNotes());
    }

    /** Серверный доменный enum → транспортный из common. */
    public static LibraryStatus toProtocolStatus(GameStatus status) {
        if (status == null) return LibraryStatus.BACKLOG;
        return LibraryStatus.valueOf(status.name());
    }

    /** Транспортный enum из common → серверный доменный. */
    public static GameStatus fromProtocolStatus(LibraryStatus status) {
        if (status == null) throw new IllegalArgumentException("Статус не задан");
        return GameStatus.valueOf(status.name());
    }

    private GameMapper() {}
}
