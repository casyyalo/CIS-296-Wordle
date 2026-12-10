package com.example.project.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// For the server to talk to one client, Runs on its own thread.Reads lines like "JOIN|Carl" from the client and passes them to the GameManager.

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final int playerNumber;
    private final GameManager gameManager;

    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket, int playerNumber, GameManager gameManager) {
        this.socket = socket;
        this.playerNumber = playerNumber;
        this.gameManager = gameManager;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            // true = auto-flush, so every println is sent right away
            out = new PrintWriter(socket.getOutputStream(), true);

            String line;
            // readLine() returns null when the client disconnects
            while ((line = in.readLine()) != null) {
                System.out.println("Received from player " + playerNumber + ": " + line);
                handleMessage(line);
            }
        } catch (IOException e) {
            System.out.println("Connection problem with player " + playerNumber + ": " + e.getMessage());
        } finally {
            gameManager.playerDisconnected(this);
            try {
                socket.close();
            } catch (IOException ignored) {
                // nothing else we can do here
            }
        }
    }

    // Splits a message like "JOIN|Carl" into its parts and reacts to it.
    private void handleMessage(String line) {
        String[] parts = line.split("\\|");
        String command = parts[0];

        switch (command) {
            case "JOIN":
                if (username != null) {
                    sendMessage("ERROR|You already joined");
                } else if (parts.length < 2 || parts[1].isBlank()) {
                    sendMessage("ERROR|JOIN needs a username");
                } else {
                    username = parts[1].trim();
                    gameManager.playerJoined(this);
                }
                break;
            case "GUESS":
                // A message like "GUESS|CHICKEN". GameManager checks it against the secret word.
                if (username == null) {
                    sendMessage("ERROR|Send JOIN before guessing");
                } else if (parts.length < 2 || parts[1].isBlank()) {
                    sendMessage("ERROR|GUESS needs a word");
                } else {
                    gameManager.handleGuess(this, parts[1].trim());
                }
                break;
            default:
                sendMessage("ERROR|Unknown command: " + command);
        }
    }

    // Sends one line to this client.
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
            System.out.println("Sent to player " + playerNumber + ": " + message);
        }
    }

    public String getUsername() {
        return username;
    }

    public int getPlayerNumber() {
        return playerNumber;
    }
}
