package org.example.steamlib.common.dto;

/**
 * Запись библиотеки пользователя. {@code game} содержит полные данные игры
 * (описание, жанры, обложка), чтобы клиенту не нужен был отдельный запрос.
 */
public record LibraryEntryDto(
        int gameId,
        String gameTitle,
        LibraryStatus status,
        Integer rating,
        String notes,
        GameDto game
) {
    /** Удобный конструктор без данных игры (используется в клиенте при локальных изменениях). */
    public LibraryEntryDto(int gameId, String gameTitle, LibraryStatus status, Integer rating, String notes) {
        this(gameId, gameTitle, status, rating, notes, null);
    }
}
