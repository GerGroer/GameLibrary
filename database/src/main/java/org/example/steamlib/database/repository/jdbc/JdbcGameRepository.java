package org.example.steamlib.database.repository.jdbc;

import org.example.steamlib.database.db.Database;
import org.example.steamlib.database.exception.DatabaseStorageException;
import org.example.steamlib.database.model.Game;
import org.example.steamlib.database.repository.GameRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Игры + их жанры (таблицы games, genres, game_genres). Запись игры и жанров идёт в одной транзакции. */
public class JdbcGameRepository implements GameRepository {
    private static final String COLUMNS =
            "id, rawg_id, steam_app_id, title, description, cover_url, metacritic_rating";
    private static final int SEARCH_LIMIT = 50;

    private final Database db;

    public JdbcGameRepository(Database db) {
        this.db = db;
    }

    @Override
    public Game save(Game game) {
        String sql = "INSERT INTO games (rawg_id, steam_app_id, title, description, cover_url, "
                + "metacritic_rating) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = c.prepareStatement(sql, new String[]{"ID"})) {
                    bind(ps, game);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("БД не вернула id игры");
                        id = keys.getInt(1);
                    }
                }
                replaceGenres(c, id, game.getGenres());
                c.commit();
                game.setId(id);
                return game;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось сохранить игру " + game.getTitle(), e);
        }
    }

    @Override
    public Game update(Game game) {
        String sql = "UPDATE games SET rawg_id = ?, steam_app_id = ?, title = ?, description = ?, "
                + "cover_url = ?, metacritic_rating = ? WHERE id = ?";
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    bind(ps, game);
                    ps.setInt(7, game.getId());
                    ps.executeUpdate();
                }
                replaceGenres(c, game.getId(), game.getGenres());
                c.commit();
                return game;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось обновить игру id=" + game.getId(), e);
        }
    }

    @Override
    public Optional<Game> findById(int id) {
        return findOne("id = ?", ps -> ps.setInt(1, id));
    }

    @Override
    public Optional<Game> findByRawgId(int rawgId) {
        return findOne("rawg_id = ?", ps -> ps.setInt(1, rawgId));
    }

    @Override
    public Optional<Game> findBySteamAppId(int steamAppId) {
        return findOne("steam_app_id = ?", ps -> ps.setInt(1, steamAppId));
    }

    @Override
    public List<Game> findByTitle(String title) {
        String sql = "SELECT " + COLUMNS + " FROM games WHERE LOWER(title) LIKE ? ESCAPE '\\' "
                + "ORDER BY title LIMIT " + SEARCH_LIMIT;
        String pattern = "%" + JdbcUtil.escapeLike(title == null ? "" : title.trim().toLowerCase(Locale.ROOT)) + "%";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pattern);
            List<Game> result = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(map(rs));
            }
            for (Game g : result) g.setGenres(JdbcGenreRepository.namesOfGame(c, g.getId()));
            return result;
        } catch (SQLException e) {
            throw new DatabaseStorageException("Ошибка поиска игр по названию", e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM games WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось удалить игру id=" + id
                    + " (возможно, она есть в чьей-то библиотеке)", e);
        }
    }

    private Optional<Game> findOne(String where, JdbcUtil.Binder binder) {
        String sql = "SELECT " + COLUMNS + " FROM games WHERE " + where;
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Game g = map(rs);
                g.setGenres(JdbcGenreRepository.namesOfGame(c, g.getId()));
                return Optional.of(g);
            }
        } catch (SQLException e) {
            throw new DatabaseStorageException("Ошибка чтения игры", e);
        }
    }

    private static void replaceGenres(Connection c, int gameId, List<String> genres) throws SQLException {
        try (PreparedStatement del = c.prepareStatement("DELETE FROM game_genres WHERE game_id = ?")) {
            del.setInt(1, gameId);
            del.executeUpdate();
        }
        if (genres == null) return;
        Set<String> unique = new LinkedHashSet<>();
        for (String g : genres) {
            if (g != null && !g.isBlank()) unique.add(g.trim());
        }
        for (String name : unique) {
            int genreId = JdbcGenreRepository.getOrCreateId(c, name);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO game_genres (game_id, genre_id) VALUES (?, ?)")) {
                ps.setInt(1, gameId);
                ps.setInt(2, genreId);
                ps.executeUpdate();
            }
        }
    }

    private static void bind(PreparedStatement ps, Game g) throws SQLException {
        JdbcUtil.setInteger(ps, 1, g.getRawgId());
        JdbcUtil.setInteger(ps, 2, g.getSteamAppId());
        ps.setString(3, g.getTitle());
        ps.setString(4, g.getDescription());
        ps.setString(5, g.getCoverUrl());
        JdbcUtil.setDouble(ps, 6, g.getMetacriticRating());
    }

    private static Game map(ResultSet rs) throws SQLException {
        return new Game(rs.getInt("id"),
                JdbcUtil.getInteger(rs, "rawg_id"),
                JdbcUtil.getInteger(rs, "steam_app_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("cover_url"),
                JdbcUtil.getDouble(rs, "metacritic_rating"));
    }
}
