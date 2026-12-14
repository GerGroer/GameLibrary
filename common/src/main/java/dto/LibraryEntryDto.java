package dto;

public record LibraryEntryDto(
        int gameId,
        String gameTitle,
        String status,
        Integer rating,
        String notes
) {}
