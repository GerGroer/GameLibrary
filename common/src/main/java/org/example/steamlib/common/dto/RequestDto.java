package org.example.steamlib.common.dto;

import com.google.gson.JsonElement;

/**
 * Запрос клиента серверу. payload — JSON, который
 * сервер разбирает в конкретный тип в зависимости от type.
 */
public record RequestDto(String type, JsonElement payload) {}