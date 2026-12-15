package org.example.steamlib.server.service.impl;

import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.server.mapper.GameMapper;
import org.example.steamlib.server.model.GameStatus;
import org.example.steamlib.server.model.LibraryEntry;
import org.example.steamlib.server.model.User;
import org.example.steamlib.server.repository.LibraryRepository;
import org.example.steamlib.server.repository.UserRepository;
import org.example.steamlib.server.service.LibraryService;

import java.util.List;
import java.util.Optional;

public class LibraryServiceImpl implements LibraryService {
    private final UserRepository users;
    private final LibraryRepository library;

    public LibraryServiceImpl(UserRepository users, LibraryRepository library) {
        this.users = users;
        this.library = library;
    }

    @Override
    public User ensureUser(String steamId) {
        return users.findBySteamId(steamId)
                .orElseGet(() -> users.save(new User(
                        0, generateUsername(steamId), steamId, null)));
    }

    /** Логин из Steam недоступен без второго запроса — пока плейсхолдер, уникальный по steamId. */
    private static String generateUsername(String steamId) {
        return "user_" + steamId;
    }

    @Override
    public List<LibraryEntry> getLibrary(int userId) {
        return library.findAllByUserId(userId);
    }

    @Override
    public LibraryEntry addToLibrary(int userId, int gameId, LibraryStatus status) {
        GameStatus domainStatus = GameMapper.fromProtocolStatus(status);
        Optional<LibraryEntry> existing = library.findByUserIdAndGameId(userId, gameId);
        if (existing.isPresent()) return existing.get();

        LibraryEntry entry = new LibraryEntry(
                0, userId, gameId, domainStatus, 0, null, null, null);
        return library.addToLibrary(entry);
    }

    @Override
    public void updateStatus(int userId, int gameId, LibraryStatus newStatus) {
        GameStatus status = GameMapper.fromProtocolStatus(newStatus);
        LibraryEntry e = findEntry(userId, gameId);
        library.updateStatus(e.getId(), status);
    }

    @Override
    public void rate(int userId, int gameId, int rating) {
        if (rating < 1 || rating > 10) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 10");
        }
        LibraryEntry e = findEntry(userId, gameId);
        library.updateRatingAndNotes(e.getId(), rating, e.getNotes());
    }

    private LibraryEntry findEntry(int userId, int gameId) {
        return library.findByUserIdAndGameId(userId, gameId)
                .orElseThrow(() -> new IllegalArgumentException("Игра не найдена в библиотеке"));
    }
}
