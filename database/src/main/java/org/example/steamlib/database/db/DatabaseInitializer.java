package org.example.steamlib.database.db;

import org.example.steamlib.database.exception.DatabaseStorageException;
import org.h2.tools.RunScript;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

/** Создаёт таблицы при старте, выполняя schema.sql через org.h2.tools.RunScript. Скрипт идемпотентен. */
public class DatabaseInitializer {
    private static final String SCHEMA_RESOURCE = "/schema.sql";

    private final Database database;

    public DatabaseInitializer(Database database) {
        this.database = database;
    }

    public void init() {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (in == null) {
                throw new DatabaseStorageException("Не найден ресурс " + SCHEMA_RESOURCE);
            }
            try (Connection c = database.getConnection();
                 Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                RunScript.execute(c, reader);
            }
        } catch (SQLException | IOException e) {
            throw new DatabaseStorageException("Не удалось выполнить schema.sql", e);
        }
    }
}
