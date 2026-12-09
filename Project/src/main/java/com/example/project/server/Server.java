package com.example.project.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/** Starts the Wordle server. Waits for exactly two players to connect, gives each one its own ClientHandler thread, and then stops accepting new connections. */
public class Server {

    public static final int PORT = 12900;
    public static final int MAX_PLAYERS = 2;

    public static void main(String[] args) {
        GameManager gameManager = new GameManager();

        // try-with-resources closes the ServerSocket for us when we are done
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);

            for (int playerNumber = 1; playerNumber <= MAX_PLAYERS; playerNumber++) {
                System.out.println("Waiting for player " + playerNumber + " to connect...");

                // accept() blocks (waits) until a client connects
                Socket socket = serverSocket.accept();
                System.out.println("Player " + playerNumber + " connected from " + socket.getInetAddress());

                // Each client gets its own thread so both can talk at the same time
                ClientHandler handler = new ClientHandler(socket, playerNumber, gameManager);
                new Thread(handler).start();
            }

            System.out.println("Both players connected. No longer accepting connections.");

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
