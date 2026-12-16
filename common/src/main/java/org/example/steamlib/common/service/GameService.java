package org.example.steamlib.common.service;

import org.example.steamlib.common.dto.GameDto;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.common.dto.UserDto;

import java.util.List;

/**
 * Фасад бизнес-логики. Реализуется на сервере (реальные сервисы)
 * и на клиенте (сетевой прокси, который сериализует вызовы в протокол).
 */
public interface GameService {

    /** Найти или создать пользователя по SteamID. Первый вызов в любой сессии. */
    UserDto ensureUser(String steamId);

    /** Поиск игр в каталоге по названию. */
    List<GameDto> searchGames(String query);

    /** Библиотека пользователя. */
    List<LibraryEntryDto> getLibrary(int userId);

    /** Добавить игру в библиотеку. Возвращает запись в актуальном виде. */
    LibraryEntryDto addToLibrary(int userId, int gameId, LibraryStatus status);

    /** Изменить статус записи библиотеки. */
    void updateEntryStatus(int userId, int gameId, LibraryStatus newStatus);

    /** Поставить/изменить оценку игре. */
    void rateGame(int userId, int gameId, int rating);

    /** Импорт библиотеки Steam. Возвращает пользователя — клиенту не нужен отдельный ENSURE_USER. */
    UserDto importSteamLibrary(String steamId);
}
