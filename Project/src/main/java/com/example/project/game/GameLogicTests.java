
package com.example.project.game;

public class GameLogicTests {

    public static void main(String[] args) {

        // Create a game using the secret word CAPTURE.
        WordleGame game = new WordleGame("CAPTURE");

        // Print the game's basic settings.
        System.out.println("Word length: " + game.getWordLength());
        System.out.println("Max attempts: " + game.getMaxAttempts());

        // Test whether an invalid secret word is rejected.
        try {
            new WordleGame("CAT");
            System.out.println("Invalid word test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid word test passed.");
        }
    }
}
