package org.example.steamlib.server.net;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerApp {
    private static final Logger log = LoggerFactory.getLogger(ServerApp.class);

    private final int port;
    private final ConnectionHandlerFactory handlerFactory;
    private final ExecutorService threadPool = Executors.newFixedThreadPool(10);

    public ServerApp(int port, ConnectionHandlerFactory handlerFactory) {
        this.port = port;
        this.handlerFactory = handlerFactory;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket()) {
            serverSocket.bind(new InetSocketAddress(port));
            log.info("Сервер слушает порт {}", port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                log.info("Подключился клиент {}", clientSocket.getRemoteSocketAddress());
                threadPool.submit(handlerFactory.create(clientSocket));
            }
        } catch (IOException e) {
            throw new IOException("Не удалось занять порт " + port
                    + " (уже занят другим процессом?)", e);
        }
    }
}
