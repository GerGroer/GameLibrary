package org.example.steamlib.database.repository;

import org.example.steamlib.database.model.User;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    User update(User user);

    Optional<User> findById(int id);

    Optional<User> findBySteamId(String steamId);

    Optional<User> findByUsername(String username);

    void delete(int id);
}