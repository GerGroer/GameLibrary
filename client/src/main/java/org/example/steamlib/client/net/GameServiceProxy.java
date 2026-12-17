package org.example.steamlib.client.net;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import org.example.steamlib.common.dto.*;
import org.example.steamlib.common.protocol.RequestTypes;
import org.example.steamlib.common.service.GameService;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Клиентская реализация GameService: каждый вызов превращается в JSON-запрос по сокету.
 * Соединение одно на клиента, поэтому обмен «запрос → ответ» синхронизирован
 * (вызовы из фоновых потоков интерфейса не перемешиваются).
 */
public class GameServiceProxy implements GameService, AutoCloseable {

    private static final Gson gson = new Gson();

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public GameServiceProxy(String host, int port) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    @Override
    public List<GameDto> searchGames(String query) {
        ResponseDto response = roundTrip(RequestTypes.SEARCH_GAMES, new SearchPayload(query));
        return toList(response.getData(), GameDto[].class);
    }

    @Override
    public List<LibraryEntryDto> getLibrary(int userId) {
        ResponseDto response = roundTrip(RequestTypes.GET_LIBRARY, new UserIdPayload(userId));
        return toList(response.getData(), LibraryEntryDto[].class);
    }

    @Override
    public LibraryEntryDto addToLibrary(int userId, int gameId, LibraryStatus status) {
        ResponseDto r = roundTrip(RequestTypes.ADD_TO_LIBRARY,
                new LibraryOpPayload(userId, gameId, status));
        return gson.fromJson(r.getData(), LibraryEntryDto.class);
    }

    @Override
    public void updateEntryStatus(int userId, int gameId, LibraryStatus status) {
        roundTrip(RequestTypes.UPDATE_STATUS, new LibraryOpPayload(userId, gameId, status));
    }

    @Override
    public void rateGame(int userId, int gameId, int rating) {
        roundTrip(RequestTypes.RATE_GAME, new RatePayload(userId, gameId, rating));
    }

    @Override
    public UserDto ensureUser(String steamId) {
        return userCall(RequestTypes.ENSURE_USER, new SteamIdPayload(steamId));
    }

    @Override
    public UserDto importSteamLibrary(String steamId) {
        return userCall(RequestTypes.IMPORT_STEAM, new SteamIdPayload(steamId));
    }

    // --- служебное ---

    private UserDto userCall(String type, SteamIdPayload payload) {
        ResponseDto r = roundTrip(type, payload);
        return r.getData() == null || r.getData().isJsonNull()
                ? null : gson.fromJson(r.getData(), UserDto.class);
    }

    private synchronized ResponseDto roundTrip(String type, Object payload) {
        RequestDto request = new RequestDto(type, gson.toJsonTree(payload));
        out.println(gson.toJson(request));

        try {
            String line = in.readLine();
            if (line == null) throw new IOException("Сервер закрыл соединение");

            ResponseDto response = gson.fromJson(line, ResponseDto.class);
            if (response == null) throw new IllegalStateException("Пустой ответ от сервера");
            if (!response.isOk()) throw new IllegalStateException(response.getErrorMessage());

            return response;
        } catch (IOException e) {
            throw new UncheckedIOException("Связь с сервером потеряна", e);
        }
    }

    private <T> List<T> toList(JsonElement data, Class<T[]> type) {
        if (data == null || data.isJsonNull()) {
            return List.of();
        }
        T[] array = gson.fromJson(data, type);
        return (array != null) ? List.of(array) : List.of();
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
