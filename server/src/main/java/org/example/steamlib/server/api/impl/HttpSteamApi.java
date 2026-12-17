package org.example.steamlib.server.api.impl;

import org.example.steamlib.server.api.SteamApi;
import org.example.steamlib.server.exception.ApiConnectionException;
import org.example.steamlib.server.api.SteamGameSummary;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class HttpSteamApi implements SteamApi {
    private static final String BASE =
            "https://api.steampowered.com/IPlayerService/GetOwnedGames/v1/";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final Gson gson = new Gson();
    private final String apiKey;

    public HttpSteamApi(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public List<SteamGameSummary> fetchOwnedGames(String steamId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE
                            + "?key=" + apiKey
                            + "&steamid=" + steamId
                            + "&include_appinfo=true"
                            + "&include_played_free_games=true"))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> httpResponse =
                    http.send(request, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() != 200) {
                throw new ApiConnectionException(
                        "Steam вернул статус " + httpResponse.statusCode());
            }

            JsonObject root = gson.fromJson(httpResponse.body(), JsonObject.class);
            JsonObject response = root == null ? null : root.getAsJsonObject("response");

            // Нет блока response или поля games — приватный профиль либо игр нет.
            if (response == null || !response.has("games")) {
                return List.of();
            }

            List<SteamGameSummary> result = new ArrayList<>();
            for (var element : response.getAsJsonArray("games")) {
                JsonObject item = element.getAsJsonObject();

                // Steam иногда отдаёт игры без названия (удалённые из стора) — пропускаем
                if (!item.has("name") || item.get("name").isJsonNull()) continue;

                result.add(new SteamGameSummary(
                        item.get("appid").getAsInt(),
                        item.get("name").getAsString()));
            }
            return result;

        } catch (java.io.IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            // Здесь ошибка — не «игру не нашли», а «библиотеку не получили».
            // Импорт без этого списка бессмыслен, поэтому пробрасываем:
            throw new ApiConnectionException("Не удалось получить библиотеку Steam", e);
        }
    }
}
