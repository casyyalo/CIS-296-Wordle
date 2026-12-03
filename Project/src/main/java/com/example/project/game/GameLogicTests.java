
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {

        WordleGame feedbackGame = new WordleGame("CAPTURE");

        // Create progress for two separate players.
        PlayerProgression player1 = new PlayerProgression();
        PlayerProgression player2 = new PlayerProgression();

        // Both players start with zero attempts.
        System.out.println("Player 1 attempts: " + player1.getGuesses());
        System.out.println("Player 2 attempts: " + player2.getGuesses());

        // Player 1 makes an incorrect guess.
        GuessResults wrongGuess = feedbackGame.checkGuess("PICTURE");
        player1.recordGuesses(wrongGuess);

        System.out.println("Player 1 attempts after guess: "
                + player1.getGuesses());
        System.out.println("Player 1 solved: " + player1.finished());

        // Player 1 then guesses the correct word.
        GuessResults winningGuess = feedbackGame.checkGuess("CAPTURE");
        player1.recordGuesses(winningGuess);

        System.out.println("Player 1 attempts after winning: "
                + player1.getGuesses());
        System.out.println("Player 1 solved: " + player1.isCorrectAnswer());
        System.out.println("Player 1 finished: " + player1.finished());

        // Player 2's progress remains independent.
        System.out.println("Player 2 attempts: " + player2.getGuesses());
        System.out.println("Player 2 finished: " + player2.finished());


        // Test a player who uses all six guesses.
        PlayerProgression player3 = new PlayerProgression();

        // Create an incorrect guess using our existing game.
        GuessResults incorrectGuess = feedbackGame.checkGuess("PICTURE");

        // Record six incorrect guesses.
        for (int i = 0; i < WordleGame.MAX_ATTEMPTS; i++) {
            player3.recordGuesses(incorrectGuess);
        }

        // Check whether the player is finished.
        System.out.println("Player 3 attempts: " + player3.getGuesses());
        System.out.println("Player 3 solved: " + player3.isCorrectAnswer());
        System.out.println("Player 3 finished: " + player3.finished());

        // Try submitting a seventh guess.
        try {
            player3.recordGuesses(incorrectGuess);
            System.out.println("Extra guess test failed.");
        } catch (IllegalStateException e) {
            System.out.println("Extra guess correctly rejected.");
        }

        // Verify that the rejected guess did not increase the count.
        System.out.println("Player 3 final attempts: " + player3.getGuesses());


        // Test that a player cannot guess again after winning.
        try {
            player1.recordGuesses(wrongGuess);
            System.out.println("Post-win guess test failed.");
        } catch (IllegalStateException e) {
            System.out.println("Post-win guess correctly rejected.");
        }

        // Verify that the winning player's attempt count stays at 2.
        System.out.println("Player 1 final attempts: "
                + player1.getGuesses());





    }
}
