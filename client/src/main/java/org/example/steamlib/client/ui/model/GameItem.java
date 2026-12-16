package org.example.steamlib.client.ui.model;

import org.example.steamlib.common.dto.GameDto;
import org.example.steamlib.common.dto.LibraryEntryDto;

public record GameItem(GameDto game, LibraryEntryDto entry) {
    public String title() {
        return game != null ? game.title() : entry.gameTitle();
    }

    public int gameId() {
        return entry != null ? entry.gameId() : game.id();
    }
}
