
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {




        // Final integration test: simulate a complete multiplayer match.
        System.out.println("\n=== Multiplayer Integration Test ===");

        // Both players will guess the same secret word.
        WordleGame game = new WordleGame("CAPTURE");

        // Create separate progress trackers for each player.
        PlayerProgression player1 = new PlayerProgression();
        PlayerProgression player2 = new PlayerProgression();

        // Create the multiplayer match.
        MultiplayerMatch match = new MultiplayerMatch(player1, player2);

        // Check the match before anyone guesses.
        System.out.println("Starting result: "
                + match.determineMatchResults());

        // Player 1 makes an incorrect guess.
        GuessResults firstGuess = game.sendGuess(player1, "TEACHER");
        System.out.println("Player 1: " + firstGuess);

        // Player 2 guesses correctly on the first attempt.
        GuessResults secondGuess = game.sendGuess(player2, "CAPTURE");
        System.out.println("Player 2: " + secondGuess);

        // The match should still be in progress.
        System.out.println("Result after Player 2 wins: "
                + match.determineMatchResults());

        // Player 1 solves the word on the second attempt.
        GuessResults thirdGuess = game.sendGuess(player1, "CAPTURE");
        System.out.println("Player 1: " + thirdGuess);

        // Both players have finished, so determine the winner.
        System.out.println("Player 1 attempts: " + player1.getGuesses());
        System.out.println("Player 2 attempts: " + player2.getGuesses());

        System.out.println("Final match result: "
                + match.determineMatchResults());


        // Test when both players solve the word in 2 attempts.
        System.out.println("\n=== Multiplayer Tie Test ===");

        WordleGame tieGame = new WordleGame("CAPTURE");

        PlayerProgression tiePlayer1 = new PlayerProgression();
        PlayerProgression tiePlayer2 = new PlayerProgression();

        MultiplayerMatch tieMatch =
                new MultiplayerMatch(tiePlayer1, tiePlayer2);

        // Both players guess incorrectly first.
        tieGame.sendGuess(tiePlayer1, "TEACHER");
        tieGame.sendGuess(tiePlayer2, "PICTURE");

        // Both players solve the word on their second attempt.
        tieGame.sendGuess(tiePlayer1, "CAPTURE");
        tieGame.sendGuess(tiePlayer2, "CAPTURE");

        System.out.println("Player 1 attempts: " + tiePlayer1.getGuesses());
        System.out.println("Player 2 attempts: " + tiePlayer2.getGuesses());
        System.out.println("Final result: " + tieMatch.determineMatchResults());


        // Test when neither player solves the secret word.
        System.out.println("\n=== Multiplayer No Winner Test ===");

        WordleGame noWinnerGame = new WordleGame("CAPTURE");

        PlayerProgression failedPlayer1 = new PlayerProgression();
        PlayerProgression failedPlayer2 = new PlayerProgression();

        MultiplayerMatch noWinnerMatch =
                new MultiplayerMatch(failedPlayer1, failedPlayer2);

        // Both players use all 6 attempts without solving the word.
        for (int i = 0; i < WordleGame.MAX_ATTEMPTS; i++) {
            noWinnerGame.sendGuess(failedPlayer1, "TEACHER");
            noWinnerGame.sendGuess(failedPlayer2, "PICTURE");
        }

        // Display each player's final progress.
        System.out.println("Player 1 attempts: "
                + failedPlayer1.getGuesses());

        System.out.println("Player 2 attempts: "
                + failedPlayer2.getGuesses());

        System.out.println("Player 1 finished: "
                + failedPlayer1.finished());

        System.out.println("Player 2 finished: "
                + failedPlayer2.finished());

        System.out.println("Final match result: "
                + noWinnerMatch.determineMatchResults());


    }
}
