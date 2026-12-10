package com.example.project.game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class WordBank {

    //This stores the 7-letter words to which the system will use for the game

    private static final String[] SECRET_WORDS = {
            "JACUZZI", "BUZZCUT", "DIAMOND", "JOURNEY", "MYSTERY",
            "JUKEBOX", "PUZZLED", "GRIZZLY", "JUJUBES", "PUZZLES",
            "JUJUTSU", "KICKBOX", "COUNTRY", "CHICKEN", "HISTORY", "CAPTURE"
    };

    // decided to put all words in a txt file instead of an array
    private static final String WORD_FILE = "words7.txt";

    private static final Set<String> VALID_WORDS = loadWords(WORD_FILE);

    private static final Random rand = new Random();

    private static Set<String> loadWords(String fileName) {
        Set<String> words = new HashSet<>();

        // getResourceAsStream finds the file inside the project (or the built jar), not on the desktop
        InputStream stream = WordBank.class.getResourceAsStream(fileName);
        if (stream == null) {
            System.out.println("WordBank: could not find " + fileName + ", only secret words will be accepted.");
            return words;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim().toUpperCase(Locale.ROOT);
                if (word.matches("[A-Z]{7}")) {
                    words.add(word);
                }
            }
        } catch (IOException e) {
            System.out.println("WordBank: error reading " + fileName + ": " + e.getMessage());
        }

        System.out.println("WordBank: loaded " + words.size() + " words from " + fileName);
        return words;
    }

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
        if (isSecretWord(word))
        {
            return true;
        }

        //check the words loaded from the text file
        return VALID_WORDS.contains(word);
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
