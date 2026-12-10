package com.example.project.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import com.example.project.game.Status;
import java.util.ArrayList;
import java.util.List;
import com.example.project.client.WordleClient;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class GameController {

    @FXML
    private GridPane gameBoard;

    private String clientUsername;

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

    @FXML
    private GridPane opponentBoard;

    private final List<Label[]> boardRows = new ArrayList<>();
    private final List<Label[]> opponentBoardRows = new ArrayList<>();

    private WordleClient client;
    private int currentRow = 0;
    private int opponentCurrentRow = 0;

    public void setUsername(String username) {
        this.clientUsername = username;
    }

    public void setClient(WordleClient client) {
        this.client = client;

        client.setMessageListener(message ->
                javafx.application.Platform.runLater(
                        () -> handleServerMessage(message)
                )
        );
    }

    private void handleServerMessage(String message) {
        String[] parts = message.split("\\|");

        switch (parts[0]) {
            case "RESULT":
                if (parts.length == 5) {
                    displayServerResult(parts);
                }
                break;

            case "OPPONENT_RESULT":
                if (parts.length == 6) {
                    displayOpponentResult(parts);
                }
                break;

            case "WINNER":
                if (parts.length >= 2) {
                    if (parts[1].equals(clientUsername)) {
                        statusLabel.setText("Congratulations! You won the match!");
                    } else {
                        statusLabel.setText(parts[1] + " won the match. Better luck next time!");
                    }
                    guessField.setDisable(true);

                    if (parts.length >= 3) {
                        answerLabel.setText("The correct word was: " + parts[2]);
                    }
                }
                break;

            case "FINISHED":
                statusLabel.setText("You used all 6 guesses. Waiting for the other player...");
                finalScoreLabel.setText("You did not solve the word.");
                guessField.setDisable(true);
                break;

            case "DRAW":
                statusLabel.setText("It's a draw!");
                guessField.setDisable(true);
                answerLabel.setText("The correct word was: " + parts[1]);
                break;

            case "ERROR":
                statusLabel.setText(parts.length > 1 ? parts[1] : "Server error.");
                guessField.setDisable(false);
                break;

            case "DISCONNECT":
                statusLabel.setText("The other player disconnected.");
                guessField.setDisable(true);
                break;

            case "CONNECTION_LOST":
                statusLabel.setText("Connection to server lost.");
                guessField.setDisable(true);
                break;
        }
    }


    private void displayServerResult(String[] parts) {
        String guess = parts[1];
        String[] feedback = parts[2].split(",");

        int guessesUsed = Integer.parseInt(parts[3]);
        int guessesRemaining = Integer.parseInt(parts[4]);

        if (currentRow >= 6 || feedback.length != 7) {
            return;
        }

        for (int col = 0; col < 7; col++) {
            Label cell = boardRows.get(currentRow)[col];

            cell.setText(String.valueOf(guess.charAt(col)));

            Status status = Status.valueOf(feedback[col]);

            if (status == Status.GREEN) {
                cell.setStyle("-fx-background-color: #538d4e;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #538d4e;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: center;");
            } else if (status == Status.YELLOW) {
                cell.setStyle("-fx-background-color: #b59f3b;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #b59f3b;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: center;");
            } else {
                cell.setStyle("-fx-background-color: #787c7e;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #787c7e;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: center;");
            }
        }

        currentRow++;

        guessesRemainingLabel.setText(
                "Guesses remaining: " + guessesRemaining
        );

        statusLabel.setText("Guess submitted! " + guessesUsed + " guesses used.");
        guessField.setDisable(false);
    }

    private void displayOpponentResult(String[] parts) {
        String guess = parts[2];
        String[] feedback = parts[3].split(",");

        if (opponentCurrentRow >= 6 || feedback.length != 7) {
            return;
        }

        for (int col = 0; col < 7; col++) {
            Label cell = opponentBoardRows.get(opponentCurrentRow)[col];

            cell.setText(String.valueOf(guess.charAt(col)));

            Status status = Status.valueOf(feedback[col]);

            if (status == Status.GREEN) {
                cell.setStyle("-fx-background-color: #538d4e;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #538d4e;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: center;");
            } else if (status == Status.YELLOW) {
                cell.setStyle("-fx-background-color: #b59f3b;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #b59f3b;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: center;");
            } else {
                cell.setStyle("-fx-background-color: #787c7e;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #787c7e;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: center;");
            }
        }

        opponentCurrentRow++;
    }

@FXML
public void initialize() {
    // Create the local player's board.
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

    // Create the opponent's board separately.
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

            opponentBoard.add(square, col, row);
            cells[col] = cell;
        }

        opponentBoardRows.add(cells);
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

        if (client == null) {
            statusLabel.setText("Not connected to the server.");
            return;
        }

        client.sendMessage("GUESS|" + guess);

        guessField.clear();
        guessField.setDisable(true);
        statusLabel.setText("Guess sent! Waiting for server...");
    }

    @FXML
    protected void onPlayAgainClick() {
        statusLabel.setText("Please return to the main menu to start a new match.");
    }

    @FXML
    protected void onBackToMenuClick() {
        try {
            // Close the connection to the server
            if (client != null) {
                client.close();
            }

            // Load the main menu
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("hello-view.fxml")
            );

            Parent root = loader.load();

            // Switch the current window to the main menu
            Stage stage = (Stage) gameBoard.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Wordle");

        } catch (IOException e) {
            statusLabel.setText("Could not return to the main menu.");
            e.printStackTrace();
        }
    }
}
