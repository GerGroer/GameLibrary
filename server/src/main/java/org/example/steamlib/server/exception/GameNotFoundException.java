package org.example.steamlib.server.exception;

/** Запрошенной игры (или записи библиотеки) нет. */
public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(String message) {
        super(message);
    }
}
