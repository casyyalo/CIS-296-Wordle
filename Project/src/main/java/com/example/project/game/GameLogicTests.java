
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {


        // Test two players sharing the same Wordle game.
        WordleGame multiplayerGame = new WordleGame("CAPTURE");

        // Each player has independent progress.
        PlayerProgression playerOne = new PlayerProgression();
        PlayerProgression playerTwo = new PlayerProgression();

        // Create a match using both players.
        MultiplayerMatch multiplayerMatch =
                new MultiplayerMatch(playerOne, playerTwo);

        // Player 1 makes an incorrect guess.
        multiplayerGame.sendGuess(playerOne, "PICTURE");

        // Player 2 guesses the correct word immediately.
        multiplayerGame.sendGuess(playerTwo, "CAPTURE");

        // Display each player's progress.
        System.out.println("Player 1 attempts: "
                + playerOne.getGuesses());

        System.out.println("Player 2 attempts: "
                + playerTwo.getGuesses());

        System.out.println("Player 1 finished: "
                + playerOne.finished());

        System.out.println("Player 2 finished: "
                + playerTwo.finished());

        // The match should still be in progress.
        System.out.println("Match result: "
                + multiplayerMatch.determineMatchResults());


        // Player 1 guesses the correct word on their second attempt.
        multiplayerGame.sendGuess(playerOne, "CAPTURE");

        // Display both players' final progress.
        System.out.println("Player 1 final attempts: "
                + playerOne.getGuesses());

        System.out.println("Player 2 final attempts: "
                + playerTwo.getGuesses());

        // Both players should now be finished.
        System.out.println("Player 1 finished: "
                + playerOne.finished());

        System.out.println("Player 2 finished: "
                + playerTwo.finished());

        // Player 2 should win because they used fewer attempts.
        System.out.println("Final match result: "
                + multiplayerMatch.determineMatchResults());


        // Test a multiplayer match where both players tie.
        WordleGame tieGame = new WordleGame("CAPTURE");

        // Create two new players with separate progress.
        PlayerProgression tiePlayerOne = new PlayerProgression();
        PlayerProgression tiePlayerTwo = new PlayerProgression();

        MultiplayerMatch tieMatch =
                new MultiplayerMatch(tiePlayerOne, tiePlayerTwo);

        // Player 1 solves the word in two attempts.
        tieGame.sendGuess(tiePlayerOne, "PICTURE");
        tieGame.sendGuess(tiePlayerOne, "CAPTURE");

        // Player 2 also solves the word in two attempts.
        tieGame.sendGuess(tiePlayerTwo, "CHICKEN");
        tieGame.sendGuess(tiePlayerTwo, "CAPTURE");

        // Display the results.
        System.out.println("Tie Player 1 attempts: "
                + tiePlayerOne.getGuesses());

        System.out.println("Tie Player 2 attempts: "
                + tiePlayerTwo.getGuesses());

        System.out.println("Tie match result: "
                + tieMatch.determineMatchResults());


    }
}
