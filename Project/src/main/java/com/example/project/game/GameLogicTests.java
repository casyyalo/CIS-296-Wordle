
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {


        // Create a game with a known secret word.
        WordleGame feedbackGame = new WordleGame("CAPTURE");

        // Test a guess containing green, yellow, and gray letters.
        GuessResults feedback = feedbackGame.checkGuess("PICTURE");

        System.out.println("Calculated feedback: " + feedback);

        // Test the correct answer.
        GuessResults correctGuess = feedbackGame.checkGuess("CAPTURE");

        System.out.println("Correct answer feedback: " + correctGuess);
        System.out.println("Player solved word: " + correctGuess.isCorrectGuess());

        // Test whether an invalid word is rejected.
        try {
            feedbackGame.checkGuess("ABCDEFG");
            System.out.println("Invalid guess test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid guess test passed.");
        }


    }
}
