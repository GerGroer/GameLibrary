package org.example.steamlib.server;

import org.example.steamlib.common.service.GameService;
import org.example.steamlib.server.api.SteamApi;
import org.example.steamlib.server.api.impl.HttpRawgCatalog;
import org.example.steamlib.server.api.impl.HttpSteamApi;
import org.example.steamlib.server.matching.GameMatcher;
import org.example.steamlib.server.matching.impl.StrictTitleMatcher;
import org.example.steamlib.server.repository.GameRepository;
import org.example.steamlib.server.repository.UserRepository;
import org.example.steamlib.server.repository.LibraryRepository;
import org.example.steamlib.server.service.LibraryService;
import org.example.steamlib.server.service.impl.GameServiceImpl;
import org.example.steamlib.server.service.impl.LibraryServiceImpl;

public class ServiceFactory {
    public static GameService createGameService() {
        // --- внешние API ---
        SteamApi steamApi = new HttpSteamApi("Steam_API_KEY");
        HttpRawgCatalog rawg = new HttpRawgCatalog("RAWG_API_KEY");

        // --- матчинг ---
        GameMatcher matcher = new StrictTitleMatcher(rawg);

        // --- хранилище ---
        GameRepository games = null;
        UserRepository users = null;
        LibraryRepository libraryRepo = null;

        // --- сервисы ---
        LibraryService library = new LibraryServiceImpl(users, libraryRepo);

        return new GameServiceImpl(steamApi, matcher, library, games);
    }

    private ServiceFactory() {}
}
