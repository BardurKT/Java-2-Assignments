package server;

import java.io.IOException;

public class ServerApp {
    public static void main(String[] args) {
        int port = 8888;
        try {
            if (args.length > 0) {
                port = Integer.parseInt(args[0]);
            }
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port must be between 1 and 65535.");
            }
            Server server = new Server();
            server.start(port);
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Server could not start: " + exception.getMessage());
        }
    }
}
