package org.example.steamlib.server.matching;

import org.example.steamlib.server.api.RawgGameDetails;
import org.example.steamlib.server.api.SteamGameSummary;

import java.util.Optional;

/** Соотнесение игры из Steam с игрой в каталоге RAWG */
public interface GameMatcher {
    Optional<RawgGameDetails> match(SteamGameSummary summary);
}