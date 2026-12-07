
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {


        WordleGame feedbackGame = new WordleGame("CAPTURE");



        // Test when a guess contains more copies of a letter
        // than the secret word actually contains.
        WordleGame extraDuplicateGame = new WordleGame("CAPTURE");

        GuessResults extraDuplicateResult =
                extraDuplicateGame.checkGuess("PUPPETS");

        System.out.println("Extra duplicate feedback: "
                + extraDuplicateResult);

        System.out.println("Extra duplicate guess correct: "
                + extraDuplicateResult.isCorrectGuess());

        // Test a repeated-letter secret word with a misplaced letter.
        WordleGame yellowDuplicateGame = new WordleGame("BALLOON");

        GuessResults yellowDuplicateResult =
                yellowDuplicateGame.checkGuess("LETTERS");

        System.out.println("Yellow duplicate feedback: "
                + yellowDuplicateResult);




    }
}
