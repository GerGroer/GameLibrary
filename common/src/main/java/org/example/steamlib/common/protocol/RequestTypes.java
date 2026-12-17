package org.example.steamlib.common.protocol;

/** Единый список типов запросов клиент → сервер. Используется и клиентом, и сервером. */
public final class RequestTypes {
    public static final String ENSURE_USER = "ENSURE_USER";
    public static final String SEARCH_GAMES = "SEARCH_GAMES";
    public static final String GET_LIBRARY = "GET_LIBRARY";
    public static final String ADD_TO_LIBRARY = "ADD_TO_LIBRARY";
    public static final String UPDATE_STATUS = "UPDATE_STATUS";
    public static final String RATE_GAME = "RATE_GAME";
    public static final String IMPORT_STEAM = "IMPORT_STEAM";

    private RequestTypes() {
        // утилитарный класс, экземпляры не создаются
    }
}
