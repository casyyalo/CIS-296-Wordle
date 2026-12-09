
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {



        // Test submitting a null guess.
        WordleGame validationGame = new WordleGame("CAPTURE");
        PlayerProgression validationPlayer = new PlayerProgression();

        try {
            validationGame.sendGuess(validationPlayer, null);

            // This should not execute if validation works.
            System.out.println("Null guess test failed.");

        } catch (IllegalArgumentException e) {
            System.out.println("Null guess correctly rejected.");
        }

        // A rejected guess should not use an attempt.
        System.out.println("Attempts after null guess: "
                + validationPlayer.getGuesses());



        // Test a guess containing numbers.
        try {
            validationGame.sendGuess(validationPlayer, "ABC1234");

            // This should not execute if validation works.
            System.out.println("Number guess test failed.");

        } catch (IllegalArgumentException e) {
            System.out.println("Number guess correctly rejected.");
        }

        // Invalid guesses should not increase the attempt count.
        System.out.println("Attempts after number guess: "
                + validationPlayer.getGuesses());


        // Test a guess that is too short.
        try {
            validationGame.sendGuess(validationPlayer, "APPLE");
            System.out.println("Short word test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Short word correctly rejected.");
        }

        // Test a guess that is too long.
        try {
            validationGame.sendGuess(validationPlayer, "ELEPHANTS");
            System.out.println("Long word test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Long word correctly rejected.");
        }

        // Neither invalid guess should consume an attempt.
        System.out.println("Attempts after length tests: "
                + validationPlayer.getGuesses());


        // Test submitting a guess without a valid player.
        try {
            validationGame.sendGuess(null, "CAPTURE");
            System.out.println("Null player test failed.");

        } catch (IllegalArgumentException e) {
            System.out.println("Null player correctly rejected.");
        }

        // Verify the original player's progress is unchanged.
        System.out.println("Player attempts after null player test: "
                + validationPlayer.getGuesses());


    }
}
