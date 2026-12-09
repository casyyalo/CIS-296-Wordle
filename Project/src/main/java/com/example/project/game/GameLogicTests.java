
package com.example.project.game;

import java.util.*;

public class GameLogicTests {

    public static void main(String[] args) {



        // Test that null players are rejected.
        try {
            new MultiplayerMatch(null, new PlayerProgression());
            System.out.println("Null player test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Null player correctly rejected.");
        }

        // Test that the same player cannot occupy both positions.
        PlayerProgression samePlayer = new PlayerProgression();

        try {
            new MultiplayerMatch(samePlayer, samePlayer);
            System.out.println("Duplicate player test failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Duplicate player correctly rejected.");
        }

        // Test that two different players can start a match.
        MultiplayerMatch validMatch = new MultiplayerMatch(
                new PlayerProgression(),
                new PlayerProgression()
        );

        System.out.println("Valid match result: "
                + validMatch.determineMatchResults());





    }
}
