package org.example.steamlib.common.dto;

public record LibraryEntryDto(
        int gameId,
        String gameTitle,
        LibraryStatus status,
        Integer rating,
        String notes
) {}
