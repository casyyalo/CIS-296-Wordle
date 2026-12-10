package com.example.project.server;

import java.util.ArrayList;
import java.util.List;

/** Keeps track of the players in the match, both ClientHandler threads call into this class, so the methods are "synchronized" to stop the two threads from changing the list at the same time. */

public class GameManager {

    private final List<ClientHandler> players = new ArrayList<>();

    /** Called by a ClientHandler after it receives JOIN|username. */
    public synchronized void playerJoined(ClientHandler player) {
        players.add(player);
        System.out.println(player.getUsername() + " joined as player " + player.getPlayerNumber() + " (" + players.size() + "/" + Server.MAX_PLAYERS + ")");

        if (players.size() < Server.MAX_PLAYERS) {
            player.sendMessage("WAITING|Waiting for another player...");
        } else {
            startMatch();
        }
    }

    /** Runs once both players have joined. */
    private void startMatch() {
        System.out.println("Both players joined: " + players.get(0).getUsername() + " vs " + players.get(1).getUsername());
        // Placeholder word for now. Later this comes from a word list.
        broadcast("START|HELLO");
    }

    /** Called by a ClientHandler when its client disconnects. */
    public synchronized void playerDisconnected(ClientHandler player) {
        System.out.println("Player " + player.getPlayerNumber() + " (" + player.getUsername() + ") disconnected.");
        players.remove(player);
        broadcast("DISCONNECT|" + player.getUsername());
    }

    /** Sends the same message to every joined player. */
    private void broadcast(String message) {
        for (ClientHandler player : players) {
            player.sendMessage(message);
        }
    }
}
