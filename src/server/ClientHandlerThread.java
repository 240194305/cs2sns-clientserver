package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Set;
import java.util.regex.Pattern;

public class ClientHandlerThread extends Thread {
    private static final int JOIN_TIMEOUT_MS = 30_000;
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Set<String> NAME_BLACKLIST = Set.of(
            "admin", "system", "root", "moderator", "server"
    );

    private final Socket socket;
    private final ChatServer server;
    private BufferedReader in;
    private PrintWriter out;
    public String name;

    public ClientHandlerThread(ChatServer server, Socket socket) {
        this.server = server;
        this.socket = socket;
    }

    @Override
    public void run() {
        boolean hasJoined = false;
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            socket.setSoTimeout(JOIN_TIMEOUT_MS);
            hasJoined = waitForJoinMessage();
            if (!hasJoined) {
                return;
            }
            socket.setSoTimeout(0);

            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith("MESSAGE ")) {
                    String message = line.substring(8).trim();
                    if (message.isEmpty()) continue;

                    server.sendToAll(name + ": " + message);
                } else if (line.equals("QUIT")) {
                    break;
                } else {
                    sendMessage("ERROR Invalid command from client");
                }
            }
        } catch (SocketTimeoutException e) {
            sendMessage("ERROR Timed out waiting for JOIN.");
        } catch (IOException exception) {
            System.err.println("Connection lost with " + (name != null ? name : "unknown client"));
        } finally {
            if (hasJoined) {
                server.removeClient(this);
                server.sendToAll(name + " has left the chat.");
            }
            closeConnection();
        }
    }

    //if message sent unsuccessfully then it returns false
    public synchronized boolean sendMessage(String message) {
        if (out == null) {
            return false;
        }
        out.println(message);

        if (out.checkError())
            return false;

        return true;
    }

    public void closeConnection() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    private boolean waitForJoinMessage() throws IOException {
        String line = in.readLine();
        if (line == null) return false;

        if (!line.startsWith("JOIN ")) {
            sendMessage("ERROR First command must be: JOIN <name>");
            return false;
        }

        String name = line.substring(5).trim();
        if (!NAME_PATTERN.matcher(name).matches()) {
            out.println("ERROR Name must be between 3 and 20 alphanumeric characters or underscores.");
            return false;
        }

        if(NAME_BLACKLIST.contains(name.toLowerCase())) {
            out.println("ERROR Name is not allowed.");
            return false;
        }

        this.name = name;
        server.addClient(this);
        out.println("JOINED as " + name);
        server.sendToAll(name + " has joined the chat.");

        return true;
    }
}