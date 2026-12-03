package server;

import java.io.IOException;

public class ServerMain {
    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Invalid argument count: Usage java ServerMain <port> <keystore-password> <keystore-location>");
            System.exit(1);
        }

        int port = 0;
        try {
            port = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.err.println("Port must be a number between 1 and 65535.");
            System.exit(1);
        }
        if (port < 1 || port > 65535) {
            System.err.println("Port must be a number between 1 and 65535.");
            System.exit(1);
        }

        System.setProperty("javax.net.ssl.keyStore", args[2]);
        System.setProperty("javax.net.ssl.keyStorePassword", args[1]);

        try {
            new ChatServer(port).start();
        } catch (IOException e) {
            System.err.println("Could not listen on port " + port + ": " + e.getMessage());
            System.exit(1);
        }
    }
}
