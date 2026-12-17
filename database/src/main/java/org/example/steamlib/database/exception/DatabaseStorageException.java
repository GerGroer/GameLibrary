package org.example.steamlib.database.exception;

/** Ошибка работы с хранилищем (оборачивает SQLException). */
public class DatabaseStorageException extends RuntimeException {
    public DatabaseStorageException(String message) {
        super(message);
    }

    public DatabaseStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
