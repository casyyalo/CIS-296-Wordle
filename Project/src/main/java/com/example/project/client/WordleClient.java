
package com.example.project.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

public class WordleClient {

    private static final int PORT = 12900;

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    // The controller that currently receives server messages
    private volatile Consumer<String> messageListener;

    private Thread listenerThread;

    // Connect to the server and register the player's username
    public void connect(String serverAddress, String username) throws IOException {
        socket = new Socket(serverAddress, PORT);

        input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        output = new PrintWriter(socket.getOutputStream(), true);

        sendMessage("JOIN|" + username);
    }

    // Send a message to the server
    public void sendMessage(String message) {
        if (output != null) {
            output.println(message);
        }
    }

    // Choose which controller receives server messages
    public void setMessageListener(Consumer<String> listener) {
        messageListener = listener;
    }

    // Start one background thread to read server messages
    public synchronized void startListening() {
        if (listenerThread != null && listenerThread.isAlive()) {
            return;
        }

        listenerThread = new Thread(() -> {
            try {
                String message;

                while ((message = input.readLine()) != null) {
                    if (messageListener != null) {
                        messageListener.accept(message);
                    }
                }

                if (messageListener != null) {
                    messageListener.accept("CONNECTION_LOST");
                }

            } catch (IOException e) {
                if (messageListener != null) {
                    messageListener.accept("CONNECTION_LOST");
                }
            }
        });

        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    // Close the connection
    public void close() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
}
