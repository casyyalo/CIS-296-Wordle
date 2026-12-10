package com.example.project.gui;

import com.example.project.client.WordleClient;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WaitingController {

    private static final Logger LOGGER =
            Logger.getLogger(WaitingController.class.getName());

    @FXML
    private Label usernameLabel;

    @FXML
    private Label statusLabel;

    private WordleClient client;

    public void setUsername(String username) {
        usernameLabel.setText("Player: " + username);
    }


    public void setClient(WordleClient client) {
        this.client = client;

        client.setMessageListener(message ->
                Platform.runLater(() -> handleServerMessage(message))
        );

        client.startListening();
    }


    private void handleServerMessage(String message) {

        String[] parts = message.split("\\|", 2);

        switch (parts[0]) {

            case "WAITING":
                statusLabel.setText("Waiting for another player...");
                break;

            case "START":
                openGameScreen();
                break;

            case "ERROR":
                statusLabel.setText("Server error: " +
                        (parts.length > 1 ? parts[1] : "Unknown error"));
                break;

            case "DISCONNECT":
                statusLabel.setText("The other player disconnected.");
                break;

            case "CONNECTION_LOST":
                statusLabel.setText("Connection to server lost.");
                break;

            default:
                statusLabel.setText("Server: " + message);
                break;
        }
    }

    private void openGameScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("game-view.fxml")
            );

            Parent root = loader.load();

            GameController gameController = loader.getController();
            gameController.setClient(client);
            gameController.setUsername(usernameLabel.getText().replace("Player: ", ""));;

            Stage stage = (Stage) usernameLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 500, 600));
            stage.setTitle("Wordle - Game");

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not open game screen.", e);
        }
    }

    @FXML
    protected void onBackButtonClick() {
        if (client != null) {
            client.close();
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("hello-view.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) usernameLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 420, 500));
            stage.setTitle("Wordle");

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE,
                    "Could not return to the main menu.", e);
        }
    }


    @FXML
    protected void onStartGameClick() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("game-view.fxml")
            );

            Parent root = loader.load();

            GameController gameController = loader.getController();
            gameController.setClient(client);

            Stage stage = (Stage) usernameLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 500, 600));
            stage.setTitle("Wordle - Game");

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE,
                    "Could not open game screen.", e);
        }
    }

}
