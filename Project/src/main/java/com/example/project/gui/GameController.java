package com.example.project.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import com.example.project.game.WordleGame;
import com.example.project.game.GuessResults;
import com.example.project.game.Status;
import java.util.ArrayList;
import java.util.List;
import com.example.project.game.WordBank;

public class GameController {

    @FXML
    private GridPane gameBoard;

    @FXML
    private TextField guessField;

    @FXML
    private Label guessesRemainingLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label answerLabel;

    @FXML
    private Label finalScoreLabel;

    private final List<Label[]> boardRows = new ArrayList<>();

    private int currentRow = 0;
    private WordleGame game;

    @FXML
    public void initialize() {

        game = new WordleGame(WordBank.getRandomWord());

        for (int row = 0; row < 6; row++) {

            Label[] cells = new Label[7];

            for (int col = 0; col < 7; col++) {

                Label cell = new Label("");
                cell.setPrefSize(45, 45);

                cell.setStyle(
                        "-fx-border-color: gray;" +
                                "-fx-border-width: 2;" +
                                "-fx-font-size: 20px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-alignment: center;"
                );

                StackPane square = new StackPane(cell);
                square.setPrefSize(45, 45);

                gameBoard.add(square, col, row);

                cells[col] = cell;
            }

            boardRows.add(cells);
        }
    }

    @FXML
    protected void onSubmitGuessClick() {

        String guess = guessField.getText().trim().toUpperCase();

        if (guess.length() != 7) {
            statusLabel.setText("Your guess must be 7 letters.");
            return;
        }

        if (!guess.matches("[A-Z]{7}")) {
            statusLabel.setText("Only letters are allowed.");
            return;
        }

        if (currentRow >= 6) {
            statusLabel.setText("No guesses remaining!");
            return;
        }

        GuessResults results;

        try {
            results = game.checkGuess(guess);
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
            return;
        }

        Status[] statuses = results.getStatus();

        for (int col = 0; col < 7; col++) {

            Label cell = boardRows.get(currentRow)[col];

            cell.setText(String.valueOf(guess.charAt(col)));

            if (statuses[col] == Status.GREEN) {
                cell.setStyle(
                        "-fx-background-color: #538d4e;" +
                                "-fx-text-fill: white;" +
                                "-fx-border-color: #538d4e;" +
                                "-fx-font-size: 20px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-alignment: center;"
                );

            } else if (statuses[col] == Status.YELLOW) {
                cell.setStyle(
                        "-fx-background-color: #b59f3b;" +
                                "-fx-text-fill: white;" +
                                "-fx-border-color: #b59f3b;" +
                                "-fx-font-size: 20px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-alignment: center;"
                );

            } else {
                cell.setStyle(
                        "-fx-background-color: #787c7e;" +
                                "-fx-text-fill: white;" +
                                "-fx-border-color: #787c7e;" +
                                "-fx-font-size: 20px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-alignment: center;"
                );
            }
        }

        currentRow++;

        guessesRemainingLabel.setText(
                "Guesses remaining: " + (6 - currentRow)
        );

        guessField.clear();

        if (results.isCorrectGuess()) {
            statusLabel.setText("Congratulations! You guessed the word!");
            finalScoreLabel.setText("You solved it in " + currentRow + " guesses!");
            guessField.setDisable(true);
        }
        else if (currentRow >= 6) {
            finalScoreLabel.setText("You used all 6 guesses.");
            statusLabel.setText("Game over! No guesses remaining.");
            answerLabel.setText("The correct word was: " + game.getSecretWord());
            guessField.setDisable(true);
        }
        else {
            statusLabel.setText("Guess submitted! " + (6 - currentRow) + " guesses remaining.");
        }
    }
    @FXML
    protected void onPlayAgainClick() {

        // Start a new game with a new random word
        game = new WordleGame(WordBank.getRandomWord());

        // Reset the board
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 7; col++) {

                Label cell = boardRows.get(row)[col];

                cell.setText("");

                cell.setStyle(
                        "-fx-border-color: gray;" +
                                "-fx-border-width: 2;" +
                                "-fx-font-size: 20px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-alignment: center;"
                );
            }
        }

        // Reset the game state
        currentRow = 0;
        guessesRemainingLabel.setText("Guesses remaining: 6");
        guessField.clear();
        guessField.setDisable(false);
        statusLabel.setText("Enter your first guess.");
        answerLabel.setText("");
        finalScoreLabel.setText("");
    }
}
