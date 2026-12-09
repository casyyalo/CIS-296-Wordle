
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {




        // Test remaining attempts for a player.
        WordleGame remainingGame = new WordleGame("CAPTURE");
        PlayerProgression remainingPlayer = new PlayerProgression();

        // A new player should have six attempts available.
        System.out.println("Starting remaining attempts: "
                + remainingPlayer.getRemainingGuesses());

        // Submit one incorrect guess.
        remainingGame.sendGuess(remainingPlayer, "PICTURE");

        System.out.println("Remaining after one guess: "
                + remainingPlayer.getRemainingGuesses());

        // Solve the word on the second attempt.
        remainingGame.sendGuess(remainingPlayer, "CAPTURE");

        System.out.println("Remaining after winning: "
                + remainingPlayer.getRemainingGuesses());

        // Test remaining attempts after six incorrect guesses.
        WordleGame failedGame = new WordleGame("CAPTURE");
        PlayerProgression failedPlayer = new PlayerProgression();

        // Submit six incorrect but valid guesses.
        for (int i = 0; i < WordleGame.MAX_ATTEMPTS; i++) {
            failedGame.sendGuess(failedPlayer, "PICTURE");
        }

        // Check the player's final progress.
        System.out.println("Failed player attempts: "
                + failedPlayer.getGuesses());

        System.out.println("Failed player solved: "
                + failedPlayer.isCorrectAnswer());

        System.out.println("Failed player finished: "
                + failedPlayer.finished());

        System.out.println("Failed player remaining attempts: "
                + failedPlayer.getRemainingGuesses());


        // Test that an invalid secret word cannot start a game.
        try {
            WordleGame invalidGame = new WordleGame("ABCDEFG");
            System.out.println("Invalid secret word test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid secret word correctly rejected.");
        }

        // Test that a valid secret word still works.
        WordleGame validGame = new WordleGame("CAPTURE");
        System.out.println("Valid secret word accepted.");





    }
}
