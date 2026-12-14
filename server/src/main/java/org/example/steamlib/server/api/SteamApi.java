package org.example.steamlib.server.api;

import java.util.List;

/** Порт к Steam Web API. */
public interface SteamApi {
    /** Список игр пользователя по его steamId. */
    List<SteamGameSummary> fetchOwnedGames(String steamId);
}
