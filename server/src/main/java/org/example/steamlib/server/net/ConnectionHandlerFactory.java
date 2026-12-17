package org.example.steamlib.server.net;

import java.net.Socket;

public interface ConnectionHandlerFactory {
    ConnectionHandler create(Socket socket);
}
