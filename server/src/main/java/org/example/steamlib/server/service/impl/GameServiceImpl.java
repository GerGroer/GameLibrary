package org.example.steamlib.server.service.impl;

import org.example.steamlib.common.dto.GameDto;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.common.service.GameService;
import org.example.steamlib.server.api.RawgGameDetails;
import org.example.steamlib.server.api.SteamApi;
import org.example.steamlib.server.api.SteamGameSummary;
import org.example.steamlib.server.mapper.GameMapper;
import org.example.steamlib.server.matching.GameMatcher;
import org.example.steamlib.server.model.Game;
import org.example.steamlib.server.model.User;
import org.example.steamlib.server.repository.GameRepository;
import org.example.steamlib.server.service.LibraryService;

import java.util.List;
import java.util.Optional;

public class GameServiceImpl implements GameService {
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
    public List<GameDto> searchGames(String query) {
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
        return GameMapper.toDto(library.addToLibrary(userId, gameId, status),
                games.findById(gameId).orElse(null));
    }

    @Override
    public void updateEntryStatus(int userId, int gameId, LibraryStatus newStatus) {
        library.updateStatus(userId, gameId, newStatus);
    }

    @Override
    public void rateGame(int userId, int gameId, int rating) {
        library.rate(userId, gameId, rating);
    }

    @Override
    public void importSteamLibrary(String steamId) {
        User user = library.ensureUser(steamId);
        List<SteamGameSummary> owned = steamApi.fetchOwnedGames(steamId);

        // Шаг 1: быстро фиксируем факт «игра есть у юзера» — без сетевых запросов
        for (SteamGameSummary s : owned) {
            Game game = games.findBySteamAppId(s.steamAppId()).orElseGet(() -> {
                Game g = new Game();
                g.setTitle(s.title());
                g.setSteamAppId(s.steamAppId());
                return games.save(g);
            });
            library.addToLibrary(user.getId(), game.getId(), LibraryStatus.BACKLOG);
        }

        // Шаг 2: дозаполнение деталей — по каждой игре отдельно, сбой одной не роняет остальные
        for (SteamGameSummary s : owned) {
            games.findBySteamAppId(s.steamAppId()).ifPresent(this::ensureEnriched);
        }
    }

    /** Игра без rawgId — детали ещё не подтянуты; пытаемся заматчить и долить. */
    private void ensureEnriched(Game game) {
        if (game.getRawgId() != null) return;
        Optional<RawgGameDetails> details = matcher.match(
                new SteamGameSummary(game.getSteamAppId(), game.getTitle()));
        details.ifPresent(d -> {
            GameMapper.applyDetails(game, d);
            games.update(game);
        });
    }
}
