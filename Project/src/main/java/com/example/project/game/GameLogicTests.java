
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {


        WordleGame feedbackGame = new WordleGame("CAPTURE");

        // Create a new match with two players.
        PlayerProgression matchPlayer1 = new PlayerProgression();
        PlayerProgression matchPlayer2 = new PlayerProgression();

        MultiplayerMatch match =
                new MultiplayerMatch(matchPlayer1, matchPlayer2);

        // Both players are still guessing.
        System.out.println("Initial match result: "
                + match.determineMatchResults());

        // Player 1 solves the word on their first guess.
        GuessResults winningResult =
                feedbackGame.checkGuess("CAPTURE");

        matchPlayer1.recordGuesses(winningResult);

        // Player 2 hasn't finished yet.
        System.out.println("Result after Player 1 wins: "
                + match.determineMatchResults());


        // Player 2 makes three incorrect guesses.
        GuessResults incorrectResult =
                feedbackGame.checkGuess("PICTURE");

        for (int i = 0; i < 3; i++) {
            matchPlayer2.recordGuesses(incorrectResult);
        }

        // Player 2 solves the word on the fourth guess.
        matchPlayer2.recordGuesses(winningResult);

        // Compare the results of both players.
        System.out.println("Player 1 guesses: "
                + matchPlayer1.getGuesses());

        System.out.println("Player 2 guesses: "
                + matchPlayer2.getGuesses());

        System.out.println("Final match result: "
                + match.determineMatchResults());


        // Create a new match to test Player 2 winning.
        PlayerProgression secondMatchPlayer1 = new PlayerProgression();
        PlayerProgression secondMatchPlayer2 = new PlayerProgression();

        MultiplayerMatch secondMatch =
                new MultiplayerMatch(secondMatchPlayer1, secondMatchPlayer2);

        // Player 1 makes four incorrect guesses.
        for (int i = 0; i < 4; i++) {
            secondMatchPlayer1.recordGuesses(incorrectResult);
        }

        // Player 1 solves the word on the fifth guess.
        secondMatchPlayer1.recordGuesses(winningResult);

        // Player 2 makes one incorrect guess.
        secondMatchPlayer2.recordGuesses(incorrectResult);

        // Player 2 solves the word on the second guess.
        secondMatchPlayer2.recordGuesses(winningResult);

        // Display the results.
        System.out.println("Player 1 guesses: "
                + secondMatchPlayer1.getGuesses());

        System.out.println("Player 2 guesses: "
                + secondMatchPlayer2.getGuesses());

        System.out.println("Second match result: "
                + secondMatch.determineMatchResults());


        // Create a new match to test a tie.
        PlayerProgression tiePlayer1 = new PlayerProgression();
        PlayerProgression tiePlayer2 = new PlayerProgression();

        MultiplayerMatch tieMatch =
                new MultiplayerMatch(tiePlayer1, tiePlayer2);

        // Both players make two incorrect guesses.
        for (int i = 0; i < 2; i++) {
            tiePlayer1.recordGuesses(incorrectResult);
            tiePlayer2.recordGuesses(incorrectResult);
        }

        // Both players solve the word on their third guess.
        tiePlayer1.recordGuesses(winningResult);
        tiePlayer2.recordGuesses(winningResult);

        // Display the results.
        System.out.println("Tie Player 1 guesses: "
                + tiePlayer1.getGuesses());

        System.out.println("Tie Player 2 guesses: "
                + tiePlayer2.getGuesses());

        System.out.println("Tie match result: "
                + tieMatch.determineMatchResults());

        // Create a match where neither player solves the word.
        PlayerProgression failedPlayer1 = new PlayerProgression();
        PlayerProgression failedPlayer2 = new PlayerProgression();

        MultiplayerMatch failedMatch =
                new MultiplayerMatch(failedPlayer1, failedPlayer2);

        // Both players use all six attempts without solving.
        for (int i = 0; i < WordleGame.MAX_ATTEMPTS; i++) {
            failedPlayer1.recordGuesses(incorrectResult);
            failedPlayer2.recordGuesses(incorrectResult);
        }

        // Display both players' results.
        System.out.println("Failed Player 1 guesses: "
                + failedPlayer1.getGuesses());

        System.out.println("Failed Player 2 guesses: "
                + failedPlayer2.getGuesses());

        System.out.println("Both players finished: "
                + (failedPlayer1.finished() && failedPlayer2.finished()));

        System.out.println("Failed match result: "
                + failedMatch.determineMatchResults());



        // Create a match where only Player 1 solves the word.
        PlayerProgression soloPlayer1 = new PlayerProgression();
        PlayerProgression soloPlayer2 = new PlayerProgression();

        MultiplayerMatch soloMatch =
                new MultiplayerMatch(soloPlayer1, soloPlayer2);

        // Player 1 solves the word on their third guess.
        soloPlayer1.recordGuesses(incorrectResult);
        soloPlayer1.recordGuesses(incorrectResult);
        soloPlayer1.recordGuesses(winningResult);

        // Player 2 uses all six guesses without solving.
        for (int i = 0; i < WordleGame.MAX_ATTEMPTS; i++) {
            soloPlayer2.recordGuesses(incorrectResult);
        }

        // Display the results.
        System.out.println("Solo Player 1 solved: "
                + soloPlayer1.isCorrectAnswer());

        System.out.println("Solo Player 2 solved: "
                + soloPlayer2.isCorrectAnswer());

        System.out.println("Solo match result: "
                + soloMatch.determineMatchResults());




    }
}
