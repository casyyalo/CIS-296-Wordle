package com.example.project.game;

import java.util.*;

public class GuessResults {

    private final String guess;

    private final Status[] statuses;

    public GuessResults(String guess, Status[] statuses) {

        // Make sure the guess contains exactly 7 letters.
        if (guess == null || !guess.matches("[a-zA-Z]{7}")) {
            throw new IllegalArgumentException("Guess must contain 7 letters.");
        }

        // Make sure there are exactly 7 feedback statuses.
        if (statuses == null || statuses.length != 7) {
            throw new IllegalArgumentException("Must provide 7 letter statuses.");
        }

        // Make sure no feedback position is null.
        for (Status status : statuses) {
            if (status == null) {
                throw new IllegalArgumentException("Letter status cannot be null.");
            }
        }

        this.guess = guess;
        this.statuses = statuses.clone(); //we use clone to create a copy that will protect the results
    }

    public String getGuess() {
        return guess;
    }

    public Status[] getStatus() {
        return statuses.clone();
    }

    //checks if the letters are in the right positions
    public boolean isCorrectGuess() {

        for (Status status : statuses) {
            if (status != Status.GREEN)
            {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return guess + " " + Arrays.toString(statuses);
    }


}
