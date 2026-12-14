package org.example.steamlib.server.matching.impl;

import org.example.steamlib.server.api.RawgCatalog;
import org.example.steamlib.server.api.RawgGameDetails;
import org.example.steamlib.server.api.SteamGameSummary;
import org.example.steamlib.server.matching.GameMatcher;

import java.util.Locale;
import java.util.Optional;

public class StrictTitleMatcher implements GameMatcher {
    private final RawgCatalog rawg;

    public StrictTitleMatcher(RawgCatalog rawg) {
        this.rawg = rawg;
    }

    @Override
    public Optional<RawgGameDetails> match(SteamGameSummary summary) {
        return rawg.findByName(summary.title())
                .filter(d -> normalize(d.title()).equals(normalize(summary.title())));
    }

    private static String normalize(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{Nd}]+", "");
    }
}
