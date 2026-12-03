package server;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private final int port;
    private final List<ClientHandlerThread> clients = new CopyOnWriteArrayList<>();

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        ServerSocketFactory factory = SSLServerSocketFactory.getDefault();
        try (ServerSocket serverSocket = factory.createServerSocket(this.port)) {
            SSLServerSocket sslServerSocket = (SSLServerSocket) serverSocket;
            sslServerSocket.setEnabledProtocols(new String[]{"TLSv1.3", "TLSv1.2"});

            System.out.println("Chat server listening on port " + port);
            while (true) {
                try {
                    Socket inbound = serverSocket.accept();
                    new ClientHandlerThread(this, inbound).start();
                } catch (IOException e) {
                    if (serverSocket.isClosed()) {
                        throw e;
                    }
                    System.err.println("Failed to accept a connection: " + e.getMessage());
                }
            }
        }
    }

    public void addClient(ClientHandlerThread client) {
        clients.add(client);
    }

    public synchronized void removeClient(ClientHandlerThread client) {
        clients.remove(client);
    }

    public void sendToAll(String line) {
        for (ClientHandlerThread client : clients) {
            client.sendMessage(line);
        }
    }
}
