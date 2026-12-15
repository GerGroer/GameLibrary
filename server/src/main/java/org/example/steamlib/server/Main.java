package org.example.steamlib.server;

import org.example.steamlib.server.config.AppConfig;
import org.example.steamlib.server.net.ConnectionHandler;
import org.example.steamlib.server.net.ServerApp;
import org.example.steamlib.common.service.GameService;
import org.example.steamlib.server.repository.GameRepository;
import org.example.steamlib.server.repository.LibraryRepository;
import org.example.steamlib.server.repository.UserRepository;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        Path configPath = Path.of(args.length > 0 ? args[0] : "application.properties");
        AppConfig config = AppConfig.load(configPath);

        GameRepository games = null;
        LibraryRepository library = null;
        UserRepository users = null;

        GameService gameService = ServiceFactory.createGameService(
                config.required("rawg.api-key"),
                config.required("steam.api-key")
        );

        int port = config.getInt("server.port", 5555);
        ServerApp server = new ServerApp(port, socket -> new ConnectionHandler(socket, gameService));
        server.start();
    }
}