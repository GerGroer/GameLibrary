package org.example.steamlib.database.repository;

import org.example.steamlib.database.model.GameStatus;
import org.example.steamlib.database.model.LibraryEntry;

import java.util.List;
import java.util.Optional;

public interface LibraryRepository {

    LibraryEntry addToLibrary(LibraryEntry entry);

    void updateStatus(int entryId, GameStatus status);

    void updatePlaytime(int entryId, int minutes);

    void updateRatingAndNotes(
            int entryId,
            Integer rating,
            String notes
    );

    void removeFromLibrary(int entryId);

    List<LibraryEntry> findAllByUserId(int userId);

    Optional<LibraryEntry> findByUserIdAndGameId(
            int userId,
            int gameId
    );
}