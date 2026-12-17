package org.example.steamlib.server.service.impl;

import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.common.protocol.RatingScale;
import org.example.steamlib.database.exception.DatabaseStorageException;
import org.example.steamlib.database.model.GameStatus;
import org.example.steamlib.database.model.LibraryEntry;
import org.example.steamlib.database.model.User;
import org.example.steamlib.database.repository.LibraryRepository;
import org.example.steamlib.database.repository.UserRepository;
import org.example.steamlib.server.exception.GameNotFoundException;
import org.example.steamlib.server.mapper.GameMapper;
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
        Optional<User> existing = users.findBySteamId(steamId);
        if (existing.isPresent()) return existing.get();
        try {
            return users.save(new User(0, generateUsername(steamId), steamId, null));
        } catch (DatabaseStorageException e) {
            // два клиента с одним SteamID вошли одновременно: второй увидит уже созданного пользователя
            return users.findBySteamId(steamId).orElseThrow(() -> e);
        }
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
        if (!RatingScale.isValid(rating)) {
            throw new IllegalArgumentException(
                    "Оценка должна быть от " + RatingScale.MIN + " до " + RatingScale.MAX);
        }
        LibraryEntry e = findEntry(userId, gameId);
        library.updateRatingAndNotes(e.getId(), rating, e.getNotes());
    }

    private LibraryEntry findEntry(int userId, int gameId) {
        return library.findByUserIdAndGameId(userId, gameId)
                .orElseThrow(() -> new GameNotFoundException("Игра не найдена в библиотеке"));
    }
}
