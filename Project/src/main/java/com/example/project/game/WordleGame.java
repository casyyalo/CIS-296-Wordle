
package com.example.project.game;

import java.util.Locale;

public class WordleGame {

    // Every secret word in our Wordle game contains 7 letters.
    public static final int WORD_LENGTH = 7;

    // Each player is allowed up to 6 guesses.
    public static final int MAX_ATTEMPTS = 6;

    // Stores the secret word that all players must guess.
    private final String secretWord;

    // Constructor: creates a game using the given secret word.
    public WordleGame(String secretWord) {

        // Reject null words or words that are not exactly 7 letters.
        if (secretWord == null ||
                !secretWord.matches("[a-zA-Z]{7}")) {
            throw new IllegalArgumentException(
                    "Secret word must contain exactly 7 letters."
            );
        }

        // Convert the word to uppercase for consistent comparisons.
        this.secretWord = secretWord.toUpperCase(Locale.ROOT);
    }

    // Returns the required length of a Wordle word.
    public int getWordLength() {
        return WORD_LENGTH;
    }

    // Returns the maximum guesses allowed for each player.
    public int getMaxAttempts() {
        return MAX_ATTEMPTS;
    }
}
