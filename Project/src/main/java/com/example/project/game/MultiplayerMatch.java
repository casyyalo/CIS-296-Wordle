package com.example.project.game;



public class MultiplayerMatch {
    private final PlayerProgression player1;
    private final PlayerProgression player2;

    public MultiplayerMatch(PlayerProgression player1, PlayerProgression player2) {

        if (player1 == null || player2 == null)
        {
            throw new IllegalArgumentException("players cannot be null");
        }

        if (player1 == player2)
        {
            throw new IllegalArgumentException("players cannot be the same");
        }

        this.player1 = player1;
        this.player2 = player2;
    }

    public GameResults determineMatchResults()
    {
        //both players must finish before deciding the winner
        if (!player1.finished() || !player2.finished())
        {
            return GameResults.IN_PROGRESS;

        }

        //if no players solved the word
        if(!player1.isCorrectAnswer() && !player2.isCorrectAnswer())
        {
            return GameResults.NO_WINNER;
        }

        //only if player 1 solved the word
        if(player1.isCorrectAnswer() && !player2.isCorrectAnswer())
        {
            return GameResults.PLAYER_ONE_WINS;
        }

        //only if player 2 solved the word
        if (!player1.isCorrectAnswer() && player2.isCorrectAnswer())
        {
            return GameResults.PLAYER_TWO_WINS;
        }

        //if both players solved the word. then we compare the attempts
        if(player1.getGuesses() < player2.getGuesses())
        {
            return GameResults.PLAYER_ONE_WINS;
        }

        if(player2.getGuesses() < player1.getGuesses())
        {
            return GameResults.PLAYER_TWO_WINS;
        }

        //only if both players solved the word in the same amount od attempts
        return GameResults.TIE;
    }
}
