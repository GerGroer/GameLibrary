package org.example.steamlib.database.repository.jdbc;

import org.example.steamlib.database.db.Database;
import org.example.steamlib.database.exception.DatabaseStorageException;
import org.example.steamlib.database.model.GameStatus;
import org.example.steamlib.database.model.LibraryEntry;
import org.example.steamlib.database.repository.LibraryRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcLibraryRepository implements LibraryRepository {
    private static final String COLUMNS =
            "id, user_id, game_id, status, playtime_minutes, personal_rating, notes, added_at";
    private final Database db;

    public JdbcLibraryRepository(Database db) {
        this.db = db;
    }

    @Override
    public LibraryEntry addToLibrary(LibraryEntry entry) {
        String sql = "INSERT INTO user_library (user_id, game_id, status, playtime_minutes, personal_rating, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        int id;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"ID"})) {
            ps.setInt(1, entry.getUserId());
            ps.setInt(2, entry.getGameId());
            ps.setString(3, (entry.getStatus() == null ? GameStatus.BACKLOG : entry.getStatus()).name());
            ps.setInt(4, entry.getPlaytimeMinutes());
            JdbcUtil.setInteger(ps, 5, entry.getPersonalRating());
            ps.setString(6, entry.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new DatabaseStorageException("БД не вернула id записи библиотеки");
                id = keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось добавить игру в библиотеку", e);
        }
        return query("id = ?", ps -> ps.setInt(1, id)).stream().findFirst().orElse(entry);
    }

    @Override
    public void updateStatus(int entryId, GameStatus status) {
        execute("UPDATE user_library SET status = ? WHERE id = ?",
                ps -> { ps.setString(1, status.name()); ps.setInt(2, entryId); },
                "Не удалось изменить статус записи id=" + entryId);
    }

    @Override
    public void updatePlaytime(int entryId, int minutes) {
        execute("UPDATE user_library SET playtime_minutes = ? WHERE id = ?",
                ps -> { ps.setInt(1, minutes); ps.setInt(2, entryId); },
                "Не удалось обновить время игры записи id=" + entryId);
    }

    @Override
    public void updateRatingAndNotes(int entryId, Integer rating, String notes) {
        execute("UPDATE user_library SET personal_rating = ?, notes = ? WHERE id = ?",
                ps -> { JdbcUtil.setInteger(ps, 1, rating); ps.setString(2, notes); ps.setInt(3, entryId); },
                "Не удалось обновить оценку/заметку записи id=" + entryId);
    }

    @Override
    public void removeFromLibrary(int entryId) {
        execute("DELETE FROM user_library WHERE id = ?",
                ps -> ps.setInt(1, entryId),
                "Не удалось удалить запись id=" + entryId);
    }

    @Override
    public List<LibraryEntry> findAllByUserId(int userId) {
        return query("user_id = ? ORDER BY added_at, id", ps -> ps.setInt(1, userId));
    }

    @Override
    public Optional<LibraryEntry> findByUserIdAndGameId(int userId, int gameId) {
        return query("user_id = ? AND game_id = ?", ps -> { ps.setInt(1, userId); ps.setInt(2, gameId); })
                .stream().findFirst();
    }

    private void execute(String sql, JdbcUtil.Binder binder, String errorMessage) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseStorageException(errorMessage, e);
        }
    }

    private List<LibraryEntry> query(String where, JdbcUtil.Binder binder) {
        String sql = "SELECT " + COLUMNS + " FROM user_library WHERE " + where;
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            List<LibraryEntry> result = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DatabaseStorageException("Ошибка чтения библиотеки", e);
        }
    }

    private static LibraryEntry map(ResultSet rs) throws SQLException {
        return new LibraryEntry(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("game_id"),
                GameStatus.valueOf(rs.getString("status")),
                rs.getInt("playtime_minutes"),
                JdbcUtil.getInteger(rs, "personal_rating"),
                rs.getString("notes"),
                JdbcUtil.getDateTime(rs, "added_at"));
    }
}
