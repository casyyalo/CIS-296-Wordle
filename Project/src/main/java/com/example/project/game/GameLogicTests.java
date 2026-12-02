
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

        // Select a random secret word for testing.
        String randomWord = WordBank.getRandomWord();

        System.out.println("Random word: " + randomWord);

        // Check that the selected word is 7 letters.
        System.out.println("Random word length valid: " +
                (randomWord.length() == 7));

        // Check a word from the secret word array.
        System.out.println("CAPTURE valid: " +
                WordBank.isValidWord("CAPTURE"));

        // Check a real English word outside the secret word array.
        System.out.println("TEACHER valid: " +
                WordBank.isValidWord("TEACHER"));

        // Check lowercase input.
        System.out.println("teacher valid: " +
                WordBank.isValidWord("teacher"));

        // Check invalid letters.
        System.out.println("ABCDEFG valid: " +
                WordBank.isValidWord("ABCDEFG"));

        // Check an incorrectly sized word.
        System.out.println("CAT valid: " +
                WordBank.isValidWord("CAT"));

    }
}
