package org.example.steamlib.database.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Источник соединений с H2. Каждая операция репозитория берёт своё соединение (безопасно для потоков сервера). */
public class Database {
    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }
}
