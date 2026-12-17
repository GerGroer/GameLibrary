package org.example.steamlib.server.service.impl;

import org.example.steamlib.common.dto.GameDto;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.common.dto.UserDto;
import org.example.steamlib.common.service.GameService;
import org.example.steamlib.database.exception.DatabaseStorageException;
import org.example.steamlib.database.model.Game;
import org.example.steamlib.database.model.LibraryEntry;
import org.example.steamlib.database.model.User;
import org.example.steamlib.database.repository.GameRepository;
import org.example.steamlib.server.api.RawgGameDetails;
import org.example.steamlib.server.api.SteamApi;
import org.example.steamlib.server.api.SteamGameSummary;
import org.example.steamlib.server.mapper.GameMapper;
import org.example.steamlib.server.matching.GameMatcher;
import org.example.steamlib.server.service.LibraryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class GameServiceImpl implements GameService {
    private static final Logger log = LoggerFactory.getLogger(GameServiceImpl.class);
    private static final String STEAM_ID64_PATTERN = "\\d{17}";

    private final SteamApi steamApi;
    private final GameMatcher matcher;
    private final LibraryService library;
    private final GameRepository games;

    public GameServiceImpl(SteamApi steamApi, GameMatcher matcher,
                           LibraryService library, GameRepository games) {
        this.steamApi = steamApi;
        this.matcher = matcher;
        this.library = library;
        this.games = games;
    }

    @Override
    public UserDto ensureUser(String steamId) {
        User user = library.ensureUser(validateSteamId(steamId));
        log.info("Вход пользователя id={} (steamId={})", user.getId(), steamId);
        return new UserDto(user.getId(), user.getUsername());
    }

    @Override
    public List<GameDto> searchGames(String query) {
        log.info("Поиск игр: «{}»", query);
        return games.findByTitle(query).stream()
                .map(GameMapper::toDto)
                .toList();
    }

    @Override
    public List<LibraryEntryDto> getLibrary(int userId) {
        return library.getLibrary(userId).stream()
                .map(e -> GameMapper.toDto(e, games.findById(e.getGameId()).orElse(null)))
                .toList();
    }

    @Override
    public LibraryEntryDto addToLibrary(int userId, int gameId, LibraryStatus status) {
        LibraryEntry entry = library.addToLibrary(userId, gameId, status);
        log.info("Пользователь {} добавил игру {} в библиотеку", userId, gameId);
        return GameMapper.toDto(entry, games.findById(gameId).orElse(null));
    }

    @Override
    public void updateEntryStatus(int userId, int gameId, LibraryStatus newStatus) {
        library.updateStatus(userId, gameId, newStatus);
        log.info("Пользователь {}: игра {} → статус {}", userId, gameId, newStatus);
    }

    @Override
    public void rateGame(int userId, int gameId, int rating) {
        library.rate(userId, gameId, rating);
        log.info("Пользователь {}: игра {} → оценка {}", userId, gameId, rating);
    }

    @Override
    public UserDto importSteamLibrary(String steamId) {
        User user = library.ensureUser(validateSteamId(steamId));
        List<SteamGameSummary> owned = steamApi.fetchOwnedGames(steamId);
        log.info("Импорт для steamId={}: в Steam найдено {} игр", steamId, owned.size());

        int processed = 0;
        for (SteamGameSummary summary : owned) {
            Game game = findOrCreate(summary);
            library.addToLibrary(user.getId(), game.getId(), LibraryStatus.BACKLOG);
            processed++;
        }
        log.info("Импорт для steamId={} завершён: обработано {} игр", steamId, processed);
        return new UserDto(user.getId(), user.getUsername());
    }

    /**
     * Игра уже в базе (по appId) — берём её, нет — создаём и обогащаем деталями RAWG.
     * Импорт идемпотентен: повторный вызов не дублирует записи.
     */
    private Game findOrCreate(SteamGameSummary summary) {
        Optional<Game> bySteam = games.findBySteamAppId(summary.steamAppId());
        if (bySteam.isPresent()) return bySteam.get();

        Optional<RawgGameDetails> details = matcher.match(summary);

        // Эта игра уже могла попасть в базу из RAWG-поиска или с другого аккаунта без steamAppId.
        if (details.isPresent() && details.get().rawgId() != null) {
            Optional<Game> byRawg = games.findByRawgId(details.get().rawgId());
            if (byRawg.isPresent()) {
                Game existing = byRawg.get();
                if (existing.getSteamAppId() == null) {
                    existing.setSteamAppId(summary.steamAppId());
                    games.update(existing);
                }
                return existing;
            }
        }

        Game game = new Game(summary.title());
        game.setSteamAppId(summary.steamAppId());
        details.ifPresent(d -> GameMapper.applyDetails(game, d));
        try {
            return games.save(game);
        } catch (DatabaseStorageException e) {
            // параллельный импорт другого пользователя успел сохранить ту же игру
            return games.findBySteamAppId(summary.steamAppId()).orElseThrow(() -> e);
        }
    }

    private static String validateSteamId(String steamId) {
        if (steamId == null || !steamId.matches(STEAM_ID64_PATTERN)) {
            throw new IllegalArgumentException(
                    "SteamID должен быть 17-значным числом (SteamID64), например 76561198000000000");
        }
        return steamId;
    }
}
