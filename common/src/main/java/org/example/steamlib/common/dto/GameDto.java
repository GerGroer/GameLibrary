package org.example.steamlib.common.dto;

/**
 * Транспортное представление игры. Жанры приходят строкой
 * (склейка выполняется на сервере при маппинге из RAWG).
 */
public record GameDto(
        int id,
        String title,
        String description,
        String genres,
        String coverUrl
) {}
