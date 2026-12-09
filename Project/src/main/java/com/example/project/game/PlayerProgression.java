package com.example.project.game;

public class PlayerProgression {
    private int guesses;
    private boolean correctAnswer;

    //creates a new player with no guesses
    public PlayerProgression()
    {
        this.guesses = 0;
        this.correctAnswer = false;
    }

    public int getGuesses()
    {
        return guesses;
    }

    public int getRemainingGuesses()
    {
        if (finished())
        {
            return 0;
        }

        return WordleGame.MAX_ATTEMPTS - guesses;
    }

    public boolean isCorrectAnswer()
    {
        return correctAnswer;
    }

    //A player finishes their turn if they solved the word or used up all guess attempts
    public boolean finished()
    {
        return correctAnswer || guesses >= WordleGame.MAX_ATTEMPTS;
    }

    //Records the results of a valid guess
    public void recordGuesses(GuessResults guessResults)
    {
        //prevents any more guesses after finishing
        if(finished())
        {
            throw new IllegalStateException("Player has already finished their game");
        }

        if (guessResults == null)
        {
            throw new IllegalArgumentException("guessResults cannot be null");
        }
        //increments for each valid guess
        guesses++;

        //Check if the player solved the word
        if (guessResults.isCorrectGuess())
        {
            correctAnswer = true;
        }
    }
}
