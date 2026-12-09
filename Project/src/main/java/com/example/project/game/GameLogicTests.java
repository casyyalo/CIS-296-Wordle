
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {





        // Test that null results do not increase the guess count.
        PlayerProgression testPlayer = new PlayerProgression();

        try {
            testPlayer.recordGuesses(null);
            System.out.println("Null guess results test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Null guess results correctly rejected.");
        }

        System.out.println("Guesses after rejected result: "
                + testPlayer.getGuesses());

        System.out.println("Remaining guesses: "
                + testPlayer.getRemainingGuesses());





    }
}
