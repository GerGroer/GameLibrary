package org.example.steamlib.server.net;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.example.steamlib.common.dto.*;
import org.example.steamlib.common.service.GameService;

import java.io.*;
import java.net.Socket;

public class ConnectionHandler implements Runnable {

    private static final Gson gson = new Gson();

    private final Socket socket;
    private final GameService gameService;

    public ConnectionHandler(Socket socket, GameService gameService) {
        this.socket = socket;
        this.gameService = gameService;
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream()), true)) {

            String line;
            while ((line = in.readLine()) != null) {   // несколько запросов за сессию
                ResponseDto response;
                try {
                    response = dispatch(gson.fromJson(line, RequestDto.class));
                } catch (Exception e) {
                    response = ResponseDto.error(safeMessage(e));
                }
                out.println(gson.toJson(response));
            }
        } catch (IOException e) {
            System.err.println("Соединение разорвано: " + e.getMessage());
        }
    }

    private ResponseDto dispatch(RequestDto request) {
        if (request == null || request.type() == null) {
            return ResponseDto.error("Пустой или некорректный запрос");
        }
        JsonElement payload = request.payload() != null
                ? request.payload()
                : new JsonObject();

        switch (request.type()) {
            case "SEARCH_GAMES": {
                SearchPayload p = gson.fromJson(payload, SearchPayload.class);
                return ResponseDto.ok(gson.toJsonTree(gameService.searchGames(p.query())));
            }
            case "GET_LIBRARY": {
                UserIdPayload p = gson.fromJson(payload, UserIdPayload.class);
                return ResponseDto.ok(gson.toJsonTree(gameService.getLibrary(p.userId())));
            }
            case "ADD_TO_LIBRARY": {
                LibraryOpPayload p = gson.fromJson(payload, LibraryOpPayload.class);
                return ResponseDto.ok(gson.toJsonTree(
                        gameService.addToLibrary(p.userId(), p.gameId(), p.status())));
            }
            case "UPDATE_STATUS": {
                LibraryOpPayload p = gson.fromJson(payload, LibraryOpPayload.class);
                gameService.updateEntryStatus(p.userId(), p.gameId(), p.status());
                return ResponseDto.ok(null);
            }
            case "RATE_GAME": {
                RatePayload p = gson.fromJson(payload, RatePayload.class);
                gameService.rateGame(p.userId(), p.gameId(), p.rating());
                return ResponseDto.ok(null);
            }
            case "IMPORT_STEAM": {
                SteamIdPayload p = gson.fromJson(payload, SteamIdPayload.class);
                return ResponseDto.ok(gson.toJsonTree(gameService.importSteamLibrary(p.steamId())));
            }
            case "ENSURE_USER": {
                SteamIdPayload p = gson.fromJson(payload, SteamIdPayload.class);
                return ResponseDto.ok(gson.toJsonTree(gameService.ensureUser(p.steamId())));
            }
            default:
                return ResponseDto.error("Неизвестный тип запроса: " + request.type());
        }
    }

    private static String safeMessage(Exception e) {
        String msg = e.getMessage();
        return msg == null || msg.isBlank()
                ? "Внутренняя ошибка сервера: " + e.getClass().getSimpleName()
                : msg;
    }
}
