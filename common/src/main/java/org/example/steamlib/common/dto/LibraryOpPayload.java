package org.example.steamlib.common.dto;

public record LibraryOpPayload(int userId, int gameId, LibraryStatus status) {}
