package com.example.project.game;
import java.util.*;
public class WordBank {

    //This stores the 7-letter words to which the system will use for the game

    private static final String[] SECRET_WORDS = {
            "JACUZZI", "BUZZCUT", "DIAMOND", "JOURNEY", "MYSTERY",
            "JUKEBOX", "PUZZLED", "GRIZZLY", "JUJUBES", "PUZZLES",
            "JUJUTSU", "KICKBOX", "COUNTRY", "CHICKEN", "HISTORY", "CAPTURE"
    };
    private static final String[] VALID_WORDS = {

            "TEACHER", "ANIMALS", "MONSTER", "FLOWERS",
            "KITCHEN", "BEDROOM", "PRESENT", "FANTASY",
            "FOREVER", "NETWORK", "PROGRAM", "COMPUTE",
            "EXAMPLE", "GENERAL", "SILENCE", "PERFECT",
            "ORANGES", "GARDENS", "FASHION", "MILLION",
            "PICTURE", "PUPPETS", "LETTERS"
    };

    private static final Random rand = new Random();

    //Will generate a random word from the array
    public static String getRandomWord() {

        return SECRET_WORDS[rand.nextInt(SECRET_WORDS.length)];
    }
    //Check to see if a guess is a valid word
    public static boolean isValidWord(String word) {
        // Rejects null, numbers, symbols, and wrong lengths
        if (word == null || !word.matches("[a-zA-Z]{7}"))
        {
            return false;
        }

        //COnverts everything to uppercase so capitalization will not matter
        word = word.toUpperCase(java.util.Locale.ROOT);

        //The secret words count as valid guesses
        for (String secretWord : SECRET_WORDS)
        {
            if(secretWord.equals(word))
            {
                return true;
            }
        }

        //check the other additional accepted English words.
        for (String validWord : VALID_WORDS)
        {
            if(validWord.equals(word))
            {
                return true;
            }
        }

        //Will reject the words that are not in either array collections
        return false;
    }


    // Checks if a word can be selected as the secret answer.
    public static boolean isSecretWord(String word) {

        // Reject invalid words.
        if (word == null || !word.matches("[a-zA-Z]{7}")) {
            return false;
        }

        // Convert to uppercase.
        word = word.toUpperCase(Locale.ROOT);

        // Search only the secret word list.
        for (String secretWord : SECRET_WORDS) {
            if (secretWord.equals(word)) {
                return true;
            }
        }

        return false;
    }


}
