
package com.example.project.server;

import com.example.project.game.PlayerProgression;
import com.example.project.game.WordBank;
import com.example.project.game.WordleGame;
import com.example.project.game.GuessResults;
import com.example.project.game.Status;

import java.util.ArrayList;
import java.util.List;

public class GameManager {

    private final List<ClientHandler> players = new ArrayList<>();
    private final List<PlayerProgression> progressions = new ArrayList<>();

    private WordleGame game;
    private boolean matchFinished = false;

    // Called when a player successfully joins.
    public synchronized void playerJoined(ClientHandler player) {

        players.add(player);
        progressions.add(new PlayerProgression());

        System.out.println(player.getUsername() + " joined as player "
                + player.getPlayerNumber() + " (" + players.size()
                + "/" + Server.MAX_PLAYERS + ")");

        if (players.size() < Server.MAX_PLAYERS) {
            player.sendMessage("WAITING|Waiting for another player...");
        } else {
            startMatch();
        }
    }

    // Starts the match with one shared secret word.
    private void startMatch() {

        String secretWord = WordBank.getRandomWord();
        game = new WordleGame(secretWord);

        System.out.println("Both players joined: "
                + players.get(0).getUsername() + " vs "
                + players.get(1).getUsername());

        broadcast("START|7|6");
    }

    // Processes a guess submitted by a player.
    public synchronized void handleGuess(ClientHandler player, String guess) {

        if (matchFinished) {
            player.sendMessage("ERROR|The match has already ended.");
            return;
        }

        int playerIndex = players.indexOf(player);

        if (playerIndex == -1) {
            player.sendMessage("ERROR|You are not in the match.");
            return;
        }

        PlayerProgression progression = progressions.get(playerIndex);

        try {
            GuessResults results = game.sendGuess(progression, guess);

            StringBuilder feedback = new StringBuilder();

            for (Status status : results.getStatus()) {
                feedback.append(status.name()).append(",");
            }

            if (feedback.length() > 0) {
                feedback.setLength(feedback.length() - 1);
            }

            player.sendMessage("RESULT|" + results.getGuess()
                    + "|" + feedback
                    + "|" + progression.getGuesses()
                    + "|" + progression.getRemainingGuesses());

            // Send this player's guess and feedback to the opponent.
            for (ClientHandler otherPlayer : players) {
                if (otherPlayer != player) {
                    otherPlayer.sendMessage("OPPONENT_RESULT|"
                            + player.getUsername()
                            + "|" + results.getGuess()
                            + "|" + feedback
                            + "|" + progression.getGuesses()
                            + "|" + progression.getRemainingGuesses());
                }
            }
            // The first player to solve the word wins immediately.
            if (results.isCorrectGuess()) {

                matchFinished = true;

                broadcast("WINNER|" + player.getUsername()
                        + "|" + game.getSecretWord());

            } else if (progression.finished()) {

                player.sendMessage("FINISHED|No guesses remaining.");

                // Check whether both players have finished without solving.
                if (allPlayersFinished()) {
                    matchFinished = true;
                    broadcast("DRAW|" + game.getSecretWord());
                }
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            player.sendMessage("ERROR|" + e.getMessage());
        }
    }

    // Checks whether both players have finished their attempts.
    private boolean allPlayersFinished() {

        for (PlayerProgression progression : progressions) {
            if (!progression.finished()) {
                return false;
            }
        }

        return true;
    }

    // Called when a client disconnects.
    public synchronized void playerDisconnected(ClientHandler player) {

        System.out.println("Player " + player.getPlayerNumber()
                + " (" + player.getUsername() + ") disconnected.");

        int playerIndex = players.indexOf(player);

        if (playerIndex != -1) {
            players.remove(playerIndex);
            progressions.remove(playerIndex);
        }

        broadcast("DISCONNECT|" + player.getUsername());
    }

    // Sends a message to both connected players.
    private void broadcast(String message) {

        for (ClientHandler player : players) {
            player.sendMessage(message);
        }
    }
}
