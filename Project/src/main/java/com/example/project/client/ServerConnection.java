package com.example.project.client;

import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.function.Consumer;

// gui's one connection to the Wordle server. Reading from the socket blocks/waits, so it happens on a separate background thread.
// messages are handed to the screen with Platform.runLater, because JavaFX only lets the FX thread touch the GUI.
public class ServerConnection {

    public static final int DEFAULT_PORT = 12900;
    private static final int CONNECT_TIMEOUT_MS = 5000;

    // Sent to the listener when the connection drops. Not a real server message.
    public static final String CONNECTION_LOST = "CONNECTION_LOST";

    private final Socket socket = new Socket();
    private BufferedReader in;
    private PrintWriter out;

    // volatile, written on the FX thread, read on the reader thread
    private volatile Consumer<String> listener = message -> { };
    private volatile boolean closedOnPurpose = false;

    // Connects to the server. This BLOCKS for up to 5 seconds, so never call it on the FX thread (it would freeze the window).
    public void connect(String host, int port) throws IOException {
        socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true); // true = send each line right away
    }

    // which code should receive server messages. Runs on the FX thread.
    public void setMessageListener(Consumer<String> listener) {
        this.listener = listener;
    }

    // Starts the background thread that reads lines from the server.
    public void startListening() {
        Thread reader = new Thread(this::readLoop, "server-reader");
        reader.setDaemon(true); // don't keep the app alive after the window closes
        reader.start();
    }

    private void readLoop() {
        try {
            String line;
            // readLine() returns null when the server closes the connection
            while ((line = in.readLine()) != null) {
                String message = line;
                Platform.runLater(() -> listener.accept(message));
            }
        } catch (IOException e) {
            // socket closed or network dropped; handled below
        }
        if (!closedOnPurpose) {
            Platform.runLater(() -> listener.accept(CONNECTION_LOST));
        }
    }

    // join match with this username, after startListening()
    public void join(String username) {
        send("JOIN|" + username);
    }

    // sends a guess, the answer comes back as a "FEEDBACK|..." line (or "ERROR|..." if the word isn't allowed)
    public void sendGuess(String word) {
        send("GUESS|" + word.trim());
    }

    // sends one line, ex: "JOIN|user"
    public void send(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void close() {
        closedOnPurpose = true;
        try {
            socket.close();
        } catch (IOException ignored) {
            // already closed
        }
    }
}
