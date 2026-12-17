package org.example.steamlib.server.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class AppConfig {
    private final Properties props = new Properties();

    public static AppConfig load(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IllegalStateException("Не найден файл настроек " + path.toAbsolutePath()
                    + " (скопируйте application.properties.example в application.properties и заполните ключи)");
        }
        AppConfig config = new AppConfig();
        try (InputStream in = Files.newInputStream(path)) {
            config.props.load(in);
        }
        return config;
    }

    public String required(String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "В application.properties не задан обязательный ключ: " + key
                            + " (скопируй application.properties.example и заполни)");
        }
        return value.trim();
    }

    public String get(String key, String defaultValue) {
        String value = props.getProperty(key);
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Ключ " + key + " должен быть числом");
        }
    }
}
