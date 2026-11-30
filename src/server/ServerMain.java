package server;

public class ServerMain {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("A port must be specified: Usage java ServerMain <port>");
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

        new ChatServer(port);
    }
}
