package org.example.steamlib.server.repository;

import org.example.steamlib.server.model.Game;

import java.util.List;
import java.util.Optional;

public interface GameRepository {
    Game save(Game game);

    Game update(Game game);

    Optional<Game> findById(int id);

    Optional<Game> findByRawgId(int rawgId);

    Optional<Game> findBySteamAppId(int steamAppId);

    List<Game> findByTitle(String title);

    void delete(int id);
}
