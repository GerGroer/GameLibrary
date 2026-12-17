package org.example.steamlib.server;

import org.example.steamlib.common.service.GameService;
import org.example.steamlib.database.db.Database;
import org.example.steamlib.database.db.DatabaseInitializer;
import org.example.steamlib.server.config.AppConfig;
import org.example.steamlib.server.net.ConnectionHandler;
import org.example.steamlib.server.net.ServerApp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        try {
            Path configPath = Path.of(args.length > 0 ? args[0] : "application.properties");
            AppConfig config = AppConfig.load(configPath);

            Database database = new Database(
                    config.get("db.url", "jdbc:h2:./data/steamlib"),
                    config.get("db.user", "sa"),
                    config.get("db.password", ""));
            new DatabaseInitializer(database).init();
            log.info("База данных готова: {}", database.getUrl());

            GameService gameService = ServiceFactory.createGameService(
                    config.required("rawg.api-key"),
                    config.required("steam.api-key"),
                    database);

            int port = config.getInt("server.port", 5555);
            ServerApp server = new ServerApp(port, socket -> new ConnectionHandler(socket, gameService));
            server.start();
        } catch (Exception e) {
            log.error("Сервер не удалось запустить", e);
            throw e;
        }
    }
}
