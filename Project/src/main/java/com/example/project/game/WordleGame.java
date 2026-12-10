
package com.example.project.game;

import java.util.Locale;

public class WordleGame {

    // Every secret word in our Wordle game contains 7 letters.
    public static final int WORD_LENGTH = 7;

    // Each player is allowed up to 6 guesses.
    public static final int MAX_ATTEMPTS = 6;

    // Stores the secret word that all players must guess.
    private final String secretWord;

    //compares the player's guess to the secret word and returns feedback with color status
    public GuessResults checkGuess(String guess)
    {
        //Reject guesses that are not 7 letters
        if (guess == null || !guess.matches("[a-zA-Z]{7}"))
        {
            throw new IllegalArgumentException("Invalid guess");
        }

        //Check that the guess is in one of the collection of englis words
        if (!WordBank.isValidWord(guess))
        {
            throw new IllegalArgumentException("This word is not in the accepted word lists");
        }

        guess = guess.toUpperCase(java.util.Locale.ROOT);

        //stores result for each letter
        Status[] statuses = new Status[WORD_LENGTH];

        //Tracks which secret word letters have already been matched
        boolean[] used = new boolean[WORD_LENGTH];

        //identify letters in the right positions
        for (int i = 0; i < WORD_LENGTH; i++)
        {
            if (guess.charAt(i) == secretWord.charAt(i))
            {
                statuses[i] = Status.GREEN;
                used[i] = true;
            }
        }

        //check for letters that weren't green
        for (int i = 0; i < WORD_LENGTH; i++)
        {
            if (statuses[i] == Status.GREEN)
            {
                continue;
            }

            //Will assume the letter is absent until a match is found.
            statuses[i] = Status.GRAY;

            //Searches for an unmatched situation in the secret word
            for (int x = 0; x < WORD_LENGTH; x++)
            {
                if (!used[x] &&  guess.charAt(i) == secretWord.charAt(x))
                {
                    statuses[i] = Status.YELLOW;
                    used[x] = true;
                    break;
                }
            }
        }

        //returns the guess with feedback of each letter
        return new GuessResults(guess, statuses);
    }

    //Should process a player's guess and update their progress, while invalid guesses do not use an attempt
    public GuessResults sendGuess (PlayerProgression player, String guess)
    {
        if (player == null)
        {
            throw new IllegalArgumentException("Player is null");
        }

        if (player.finished())
        {
            throw new IllegalStateException("Player is finished playing the game.");

        }
        //Will validate the word and calculate the letter feedback
        GuessResults results = checkGuess(guess);

        player.recordGuesses(results);

        return results;
    }

    // Constructor: creates a game using the given secret word.
    public WordleGame(String secretWord) {

        // Reject null words or words that are not exactly 7 letters.
        if (secretWord == null ||
                !secretWord.matches("[a-zA-Z]{7}")) {
            throw new IllegalArgumentException(
                    "Secret word must contain exactly 7 letters."
            );
        }
        if (!WordBank.isSecretWord(secretWord)) {
            throw new IllegalArgumentException("Word is not in the list of secret words");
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

    public String getSecretWord() {
        return secretWord;
    }
}
