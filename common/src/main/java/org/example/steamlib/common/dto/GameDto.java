package org.example.steamlib.common.dto;

import java.util.List;

/**
 * Транспортное представление игры. Жанры приходят строкой
 * (склейка выполняется на сервере при маппинге из RAWG).
 */
public record GameDto(
        int id,
        String title,
        String description,
        List<String> genres,
        String coverUrl
) {}
