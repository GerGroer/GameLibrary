package org.example.steamlib.server.api.impl;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.example.steamlib.server.api.RawgCatalog;
import org.example.steamlib.server.api.RawgGameDetails;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class HttpRawgCatalog implements RawgCatalog {
    private static final String BASE = "https://api.rawg.io/api";
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private final Gson gson = new Gson();
    private final String apiKey;

    public HttpRawgCatalog(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public Optional<RawgGameDetails> findByName(String title) {
        try {
            String query = URLEncoder.encode(title, StandardCharsets.UTF_8);
            HttpRequest search = HttpRequest.newBuilder()
                    .uri(URI.create(BASE + "/games?key=" + apiKey + "&search=" + query + "&page_size=5"))
                    .timeout(Duration.ofSeconds(15))
                    .GET().build();
            JsonObject root = gson.fromJson(http.send(search, HttpResponse.BodyHandlers.ofString()).body(),
                    JsonObject.class);
            JsonArray results = root.getAsJsonArray("results");

            String target = normalize(title);
            for (var element : results) {                       // строгое сравнение: точное совпадение названия
                JsonObject item = element.getAsJsonObject();
                if (!target.equals(normalize(item.get("name").getAsString()))) continue;

                int rawgId = item.get("id").getAsInt();
                HttpRequest detail = HttpRequest.newBuilder()
                        .uri(URI.create(BASE + "/games/" + rawgId + "?key=" + apiKey))
                        .timeout(Duration.ofSeconds(15))
                        .GET().build();
                JsonObject body = gson.fromJson(http.send(detail, HttpResponse.BodyHandlers.ofString()).body(),
                        JsonObject.class);

                List<String> genres = new ArrayList<>();
                for (var g : body.getAsJsonArray("genres")) {
                    genres.add(g.getAsJsonObject().get("name").getAsString());
                }
                return Optional.of(new RawgGameDetails(
                        rawgId,
                        body.get("name").getAsString(),
                        body.has("description_raw") ? body.get("description_raw").getAsString() : "",
                        body.has("background_image") && !body.get("background_image").isJsonNull()
                                ? body.get("background_image").getAsString() : "",
                        genres));
            }
            return Optional.empty();    // совпадений не нашлось — это не ошибка, а нормальный исход
        } catch (Exception e) {
            return Optional.empty();    // сеть недоступна — тоже не роняем импорт
        }
    }

    private static String normalize(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{Nd}]+", "");
    }
}
