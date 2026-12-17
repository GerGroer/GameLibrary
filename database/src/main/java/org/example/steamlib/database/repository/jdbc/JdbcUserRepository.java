package org.example.steamlib.database.repository.jdbc;

import org.example.steamlib.database.db.Database;
import org.example.steamlib.database.exception.DatabaseStorageException;
import org.example.steamlib.database.model.User;
import org.example.steamlib.database.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {
    private static final String COLUMNS = "id, username, steam_id, created_at";
    private final Database db;

    public JdbcUserRepository(Database db) {
        this.db = db;
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (username, steam_id) VALUES (?, ?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"ID"})) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getSteamId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new DatabaseStorageException("БД не вернула id пользователя");
                user.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось сохранить пользователя " + user.getUsername(), e);
        }
        return findById(user.getId()).orElse(user);
    }

    @Override
    public User update(User user) {
        String sql = "UPDATE users SET username = ?, steam_id = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getSteamId());
            ps.setInt(3, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось обновить пользователя id=" + user.getId(), e);
        }
        return findById(user.getId()).orElse(user);
    }

    @Override
    public Optional<User> findById(int id) {
        return findOne("id = ?", ps -> ps.setInt(1, id));
    }

    @Override
    public Optional<User> findBySteamId(String steamId) {
        return findOne("steam_id = ?", ps -> ps.setString(1, steamId));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findOne("username = ?", ps -> ps.setString(1, username));
    }

    @Override
    public void delete(int id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseStorageException("Не удалось удалить пользователя id=" + id, e);
        }
    }

    private Optional<User> findOne(String where, JdbcUtil.Binder binder) {
        String sql = "SELECT " + COLUMNS + " FROM users WHERE " + where;
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseStorageException("Ошибка чтения пользователя", e);
        }
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("steam_id"),
                JdbcUtil.getDateTime(rs, "created_at"));
    }
}
