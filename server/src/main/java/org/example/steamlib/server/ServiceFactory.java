package org.example.steamlib.server;

import org.example.steamlib.common.service.GameService;
import org.example.steamlib.database.db.Database;
import org.example.steamlib.database.repository.GameRepository;
import org.example.steamlib.database.repository.LibraryRepository;
import org.example.steamlib.database.repository.UserRepository;
import org.example.steamlib.database.repository.jdbc.JdbcGameRepository;
import org.example.steamlib.database.repository.jdbc.JdbcLibraryRepository;
import org.example.steamlib.database.repository.jdbc.JdbcUserRepository;
import org.example.steamlib.server.api.RawgCatalog;
import org.example.steamlib.server.api.SteamApi;
import org.example.steamlib.server.api.impl.HttpRawgCatalog;
import org.example.steamlib.server.api.impl.HttpSteamApi;
import org.example.steamlib.server.matching.GameMatcher;
import org.example.steamlib.server.matching.impl.StrictTitleMatcher;
import org.example.steamlib.server.service.LibraryService;
import org.example.steamlib.server.service.impl.GameServiceImpl;
import org.example.steamlib.server.service.impl.LibraryServiceImpl;

public class ServiceFactory {
    public static GameService createGameService(String rawgApiKey, String steamApiKey, Database database) {
        // --- внешние API ---
        RawgCatalog rawg = new HttpRawgCatalog(rawgApiKey);
        SteamApi steamApi = new HttpSteamApi(steamApiKey);

        // --- матчинг ---
        GameMatcher matcher = new StrictTitleMatcher(rawg);

        // --- хранилище (JDBC + H2) ---
        GameRepository games = new JdbcGameRepository(database);
        UserRepository users = new JdbcUserRepository(database);
        LibraryRepository libraryRepo = new JdbcLibraryRepository(database);

        // --- сервисы ---
        LibraryService library = new LibraryServiceImpl(users, libraryRepo);

        return new GameServiceImpl(steamApi, matcher, library, games);
    }

    private ServiceFactory() {}
}
