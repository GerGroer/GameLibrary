package org.example.steamlib.server.exception;

/** Не удалось получить данные от внешнего API (Steam / RAWG). */
public class ApiConnectionException extends RuntimeException {
    public ApiConnectionException(String message) {
        super(message);
    }

    public ApiConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
