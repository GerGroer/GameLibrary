package org.example.steamlib.server.api;

import java.util.List;

public record RawgGameDetails(Integer rawgId, String title, String description,
                              String coverUrl, List<String> genres) {}
