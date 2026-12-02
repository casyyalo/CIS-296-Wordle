package com.example.project.game;

import java.util.*;

public class GuessResults {

    private final String guess;

    private final Status[] statuses;

    public GuessResults(String guess, Status[] statuses) {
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
