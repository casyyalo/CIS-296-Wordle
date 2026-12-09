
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



        System.out.println("CAPTURE is a secret word: "
                + WordBank.isSecretWord("CAPTURE"));

        System.out.println("TEACHER is a secret word: "
                + WordBank.isSecretWord("TEACHER"));

        System.out.println("capture is a secret word: "
                + WordBank.isSecretWord("capture"));

        System.out.println("ABCDEFG is a secret word: "
                + WordBank.isSecretWord("ABCDEFG"));



        // Test that additional valid guesses cannot become secret words.
        try {
            WordleGame invalidSecret = new WordleGame("TEACHER");
            System.out.println("Secret word restriction test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Non-secret word correctly rejected.");
        }

        // Verify that TEACHER is still an accepted guess.
        System.out.println("TEACHER is a valid guess: "
                + WordBank.isValidWord("TEACHER"));

        // Verify that CAPTURE can still be used as the answer.
        WordleGame validSecret = new WordleGame("CAPTURE");
        System.out.println("CAPTURE accepted as secret word.");



        // Test invalid feedback length.
        try {
            new GuessResults("CAPTURE", new Status[]{Status.GREEN});
            System.out.println("Invalid feedback test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid feedback length correctly rejected.");
        }

        // Test null feedback.
        try {
            new GuessResults("CAPTURE", null);
            System.out.println("Null feedback test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Null feedback correctly rejected.");
        }

        // Test valid feedback.
        Status[] feedback = {
                Status.GREEN, Status.GREEN, Status.GREEN,
                Status.GREEN, Status.GREEN, Status.GREEN,
                Status.GREEN
        };

        GuessResults validResult = new GuessResults("CAPTURE", feedback);

        System.out.println("Valid result created: " + validResult);
        System.out.println("Correct guess: " + validResult.isCorrectGuess());





    }
}
