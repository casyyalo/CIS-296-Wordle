package com.example.project.client;

// how a match ended from a RESULT message
public enum MatchOutcome {
    WIN, // winnerName solved it in fewer guesses
    TIE, // both solved it in the same number of guesses (winnerName is null)
    NO_WINNER, // nobody solved it in 6 guesses (winnerName is null)
    FORFEIT // the other player left mid-match, so winnerName wins
}
