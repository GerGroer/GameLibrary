package org.example.steamlib.database.repository.jdbc;

import org.example.steamlib.database.db.Database;
import org.example.steamlib.database.exception.DatabaseStorageException;
import org.example.steamlib.database.repository.GenreRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcGenreRepository implements GenreRepository {
    private final Database db;

    public JdbcGenreRepository(Database db) {
        this.db = db;
    }

    @Override
    public int save(String genreName) {
        try (Connection c = db.getConnection()) {
            return getOrCreateId(c, genreName);
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось сохранить жанр " + genreName, e);
        }
    }

    @Override
    public Optional<Integer> findIdByName(String genreName) {
        try (Connection c = db.getConnection()) {
            return findId(c, genreName);
        } catch (SQLException e) {
            throw new DatabaseStorageException("Ошибка чтения жанра " + genreName, e);
        }
    }

    @Override
    public List<String> findAllByGameId(int gameId) {
        try (Connection c = db.getConnection()) {
            return namesOfGame(c, gameId);
        } catch (SQLException e) {
            throw new DatabaseStorageException("Ошибка чтения жанров игры id=" + gameId, e);
        }
    }

    @Override
    public void addGenreToGame(int gameId, int genreId) {
        String sql = "MERGE INTO game_genres (game_id, genre_id) KEY (game_id, genre_id) VALUES (?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            ps.setInt(2, genreId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось добавить жанр игре id=" + gameId, e);
        }
    }

    @Override
    public void removeGenreFromGame(int gameId, int genreId) {
        String sql = "DELETE FROM game_genres WHERE game_id = ? AND genre_id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            ps.setInt(2, genreId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось убрать жанр у игры id=" + gameId, e);
        }
    }

    // --- общие операции на переданном соединении (используются и JdbcGameRepository) ---

    static Optional<Integer> findId(Connection c, String name) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM genres WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getInt(1)) : Optional.empty();
            }
        }
    }

    /** Находит жанр или создаёт его. Если параллельный поток создал его раньше — читает повторно. */
    static int getOrCreateId(Connection c, String name) throws SQLException {
        Optional<Integer> existing = findId(c, name);
        if (existing.isPresent()) return existing.get();
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO genres (name) VALUES (?)", new String[]{"ID"})) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            Optional<Integer> concurrent = findId(c, name);
            if (concurrent.isPresent()) return concurrent.get();
            throw e;
        }
        throw new SQLException("Не удалось получить id жанра " + name);
    }

    static List<String> namesOfGame(Connection c, int gameId) throws SQLException {
        String sql = "SELECT g.name FROM genres g JOIN game_genres gg ON gg.genre_id = g.id "
                + "WHERE gg.game_id = ? ORDER BY g.name";
        List<String> names = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) names.add(rs.getString(1));
            }
        }
        return names;
    }
}
