package org.example.steamlib.database.repository;

import java.util.List;
import java.util.Optional;

public interface GenreRepository {

    int save(String genreName);

    Optional<Integer> findIdByName(String genreName);

    List<String> findAllByGameId(int gameId);

    void addGenreToGame(int gameId, int genreId);

    void removeGenreFromGame(int gameId, int genreId);
}