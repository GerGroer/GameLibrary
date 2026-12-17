package org.example.steamlib.server.service;

import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.database.model.LibraryEntry;
import org.example.steamlib.database.model.User;

import java.util.List;

public interface LibraryService {
    List<LibraryEntry> getLibrary(int userId);
    LibraryEntry addToLibrary(int userId, int gameId, LibraryStatus status);
    void updateStatus(int userId, int gameId, LibraryStatus newStatus);
    void rate(int userId, int gameId, int rating);
    User ensureUser(String steamId);
}
