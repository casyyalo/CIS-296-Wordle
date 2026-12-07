
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {





        // Test the new guess submission method.
        WordleGame submissionGame = new WordleGame("CAPTURE");
        PlayerProgression submissionPlayer = new PlayerProgression();

        // Submit one valid but incorrect guess.
        GuessResults submissionResult =
                submissionGame.sendGuess(submissionPlayer, "PICTURE");

        System.out.println("Submitted guess: " + submissionResult);
        System.out.println("Attempts after valid guess: "
                + submissionPlayer.getGuesses());

        // Try submitting an invalid word.
        try {
            submissionGame.sendGuess(submissionPlayer, "ABCDEFG");
            System.out.println("Invalid submission test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid submission correctly rejected.");
        }

        // Invalid guesses should not increase the attempt count.
        System.out.println("Attempts after invalid guess: "
                + submissionPlayer.getGuesses());

        // Submit the correct word on the second attempt.
        GuessResults winningSubmission =
                submissionGame.sendGuess(submissionPlayer, "CAPTURE");

        // Display the result and updated player progress.
        System.out.println("Winning submission: " + winningSubmission);

        System.out.println("Attempts after winning: "
                + submissionPlayer.getGuesses());

        System.out.println("Player solved: "
                + submissionPlayer.isCorrectAnswer());

        System.out.println("Player finished: "
                + submissionPlayer.finished());

        // Verify that the player cannot guess after winning.
        try {
            submissionGame.sendGuess(submissionPlayer, "PICTURE");
            System.out.println("Post-win submission test failed.");
        } catch (IllegalStateException e) {
            System.out.println("Post-win submission correctly rejected.");
        }

        // Verify the attempt count remains unchanged.
        System.out.println("Final attempts: "
                + submissionPlayer.getGuesses());


        // Test the maximum number of allowed guesses.
        WordleGame limitGame = new WordleGame("CAPTURE");
        PlayerProgression limitPlayer = new PlayerProgression();

        // Submit six valid but incorrect guesses.
        for (int i = 0; i < WordleGame.MAX_ATTEMPTS; i++) {
            limitGame.sendGuess(limitPlayer, "PICTURE");
        }

        // Check the player's progress after six guesses.
        System.out.println("Attempts after six guesses: "
                + limitPlayer.getGuesses());

        System.out.println("Player finished after six guesses: "
                + limitPlayer.finished());

        // Attempt a seventh guess.
        try {
            limitGame.sendGuess(limitPlayer, "CAPTURE");
            System.out.println("Seventh guess test failed.");
        } catch (IllegalStateException e) {
            System.out.println("Seventh guess correctly rejected.");
        }

        // Confirm the attempt count remains six.
        System.out.println("Final attempt count: "
                + limitPlayer.getGuesses());


    }
}
