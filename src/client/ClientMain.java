
package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClientMain {
// hi
    public static void main(String[] args) {

        String serverAddress = "localhost";
        int port = 5000;

        try (
            Socket socket = new Socket(serverAddress, port);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
            );

            Scanner keyboard = new Scanner(System.in)
        ) {

            System.out.println("Welcome! You're connected!");

            System.out.print("Let's begin by taking your name: ");
            String username = keyboard.nextLine().trim();

            if (username.length() < 3 || username.length() > 20) {
                System.out.println(
                    "Sorry, your username must be between 3 and 20 characters."
                );
                return;
            }
            out.println("JOIN " + username);

            Thread receiver = new Thread(() -> {

                try {
                    String message;

                    while ((message = in.readLine()) != null) {
                        System.out.println(message);
                    }

                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            });

            receiver.setDaemon(true);
			
            receiver.start();

            System.out.println("Feel free to send a message!");
			
            System.out.println("Type /quit to leave this chat.");

            while (true) {

                String message = keyboard.nextLine();

                if (message.equalsIgnoreCase("/quit")) {
                    out.println("QUIT");
                    break;
                }

                if (!message.trim().isEmpty()) {
                    out.println("MESSAGE " + message);
                }
            }

            System.out.println("You have now left this chat.");

        } catch (IOException e) {

            System.out.println(
                "Error! Could not connect to chat server, please try again."
            );

            System.out.println("Error: " + e.getMessage());
        }
    }
}
