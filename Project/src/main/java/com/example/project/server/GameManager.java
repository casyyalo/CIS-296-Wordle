package com.example.project.server;

import com.example.project.game.GameResults;
import com.example.project.game.GuessResults;
import com.example.project.game.MultiplayerMatch;
import com.example.project.game.PlayerProgression;
import com.example.project.game.Status;
import com.example.project.game.WordBank;
import com.example.project.game.WordleGame;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// keeps track of the players in the match, both ClientHandler threads call into this class, so the methods are "synchronized" to stop the two threads from changing the list at the same time.
// the game classes (WordleGame, PlayerProgression, MultiplayerMatch) are not thread-safe on their own, so they are only ever touched inside these synchronized methods.

public class GameManager {

    private final List<ClientHandler> players = new ArrayList<>();

    // set up in startMatch()
    private String secretWord;
    private WordleGame game;
    private MultiplayerMatch match;
    private ClientHandler player1;
    private ClientHandler player2;
    private final Map<ClientHandler, PlayerProgression> progress = new HashMap<>();
    private boolean matchStarted = false;
    private boolean matchOver = false;

    // Called by a ClientHandler after it receives JOIN|username.
    public synchronized void playerJoined(ClientHandler player) {
        players.add(player);
        System.out.println(player.getUsername() + " joined as player " + player.getPlayerNumber() + " (" + players.size() + "/" + Server.MAX_PLAYERS + ")");

        if (players.size() < Server.MAX_PLAYERS) {
            player.sendMessage("WAITING|Waiting for another player...");
        } else {
            startMatch();
        }
    }

    // run once both join
    private void startMatch() {
        player1 = players.get(0);
        player2 = players.get(1);
        System.out.println("Both players joined: " + player1.getUsername() + " vs " + player2.getUsername());

        // Pick the shared secret word and set up each player's progress
        secretWord = WordBank.getRandomWord();
        game = new WordleGame(secretWord);
        PlayerProgression progress1 = new PlayerProgression();
        PlayerProgression progress2 = new PlayerProgression();
        progress.put(player1, progress1);
        progress.put(player2, progress2);
        match = new MultiplayerMatch(progress1, progress2);
        matchStarted = true;

        System.out.println("Secret word: " + secretWord);
        broadcast("START|" + secretWord);
    }

    // ClientHandler calls this for every GUESS|WORD message.
    public synchronized void handleGuess(ClientHandler player, String guess) {
        if (!matchStarted) {
            player.sendMessage("ERROR|The match hasn't started yet");
            return;
        }
        if (matchOver) {
            player.sendMessage("ERROR|The match is already over");
            return;
        }

        PlayerProgression playerProgress = progress.get(player);
        if (playerProgress.finished()) {
            player.sendMessage("ERROR|You have no guesses left");
            return;
        }

        // invalid guesses don't use up an attempt
        if (!guess.matches("[a-zA-Z]{" + WordleGame.WORD_LENGTH + "}")) {
            player.sendMessage("ERROR|Guess must be a " + WordleGame.WORD_LENGTH + "-letter word (letters only). Try again, this didn't use a guess.");
            return;
        }
        if (!WordBank.isValidWord(guess)) {
            player.sendMessage("ERROR|" + guess.toUpperCase() + " isn't in the word list. Try again, this didn't use a guess.");
            return;
        }

        GuessResults results;
        try {
            results = game.sendGuess(playerProgress, guess);
        } catch (IllegalArgumentException | IllegalStateException e) {
            // invalid (wrong length, not a real word) don't use up an attempt (add more words later so this is harder to get)
            player.sendMessage("ERROR|" + e.getMessage());
            return;
        }

        // Tell this player which letters were green, yellow or gray
        String codes = toLetterCodes(results.getStatus());
        player.sendMessage("FEEDBACK|" + results.getGuess() + "|" + codes);

        // Tell the opponent how this player is doing, colors only, no letters, so they can't copy
        ClientHandler opponent = (player == player1) ? player2 : player1;
        if (players.contains(opponent)) {
            opponent.sendMessage("OPPONENT|" + player.getUsername() + "|" + playerProgress.getGuesses() + "|" + codes);
            if (playerProgress.isCorrectAnswer()) {
                opponent.sendMessage("OPPONENT_DONE|" + player.getUsername() + "|SOLVED");
            } else if (playerProgress.finished()) {
                opponent.sendMessage("OPPONENT_DONE|" + player.getUsername() + "|OUT_OF_GUESSES");
            }
        }

        GameResults result = match.determineMatchResults();
        if (result == GameResults.IN_PROGRESS) {
            if (playerProgress.finished()) {
                player.sendMessage("WAITING|Waiting for the other player to finish...");
            }
        } else {
            endMatch(result);
        }
    }

    // Turns [GREEN, YELLOW, GRAY, ...] into "GYX..."
    private String toLetterCodes(Status[] statuses) {
        StringBuilder codes = new StringBuilder();
        for (Status status : statuses) {
            switch (status) {
                case GREEN:
                    codes.append('G');
                    break;
                case YELLOW:
                    codes.append('Y');
                    break;
                default:
                    codes.append('X');
            }
        }
        return codes.toString();
    }

    private void endMatch(GameResults result) {
        matchOver = true;
        ClientHandler winner = null;

        switch (result) {
            case PLAYER_ONE_WINS:
                winner = player1;
                broadcast("RESULT|" + player1.getUsername() + "|WIN");
                break;
            case PLAYER_TWO_WINS:
                winner = player2;
                broadcast("RESULT|" + player2.getUsername() + "|WIN");
                break;
            case TIE:
                broadcast("RESULT|TIE");
                break;
            default:
                broadcast("RESULT|NO_WINNER");
        }

        System.out.println("Match over: " + result);
        recordMatch(winner, result.name());
    }

    // get match details and hands them to the database hook (saveMatchResult)
    private void recordMatch(ClientHandler winner, String outcome) {
        String winnerName = (winner == null) ? null : winner.getUsername();
        saveMatchResult(
                player1.getUsername(),
                player2.getUsername(),
                secretWord,
                winnerName,
                outcome,
                progress.get(player1).getGuesses(),
                progress.get(player2).getGuesses()
        );
    }

    // hook this to the database later
    private void saveMatchResult(String player1Name, String player2Name, String secretWord, String winnerName, String outcome, int player1Guesses, int player2Guesses) {
        System.out.println("Saving match: " + player1Name + " (" + player1Guesses + " guesses) vs "
                + player2Name + " (" + player2Guesses + " guesses), word " + secretWord
                + ", winner " + (winnerName == null ? "none" : winnerName) + ", outcome " + outcome);
    }

    // ClientHandler calls this when someone disconnects.
    public synchronized void playerDisconnected(ClientHandler player) {
        if (!players.remove(player)) {
            return;
        }
        System.out.println("Player " + player.getPlayerNumber() + " (" + player.getUsername() + ") disconnected.");
        broadcast("DISCONNECT|" + player.getUsername());

        if (matchStarted && !matchOver && !players.isEmpty()) {
            matchOver = true;
            ClientHandler winner = players.get(0);
            broadcast("RESULT|" + winner.getUsername() + "|FORFEIT");
            System.out.println("Match over: " + winner.getUsername() + " wins by forfeit");
            recordMatch(winner, "FORFEIT");
        }
    }

    // Sends the same message to every joined player.
    private void broadcast(String message) {
        for (ClientHandler player : players) {
            player.sendMessage(message);
        }
    }
}
