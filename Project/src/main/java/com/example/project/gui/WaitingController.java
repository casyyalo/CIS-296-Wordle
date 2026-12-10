package com.example.project.gui;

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
    protected void onBackButtonClick() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("hello-view.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) usernameLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 420, 500));
            stage.setTitle("Wordle");

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not return to the main menu.", e);
        }
    }

    @FXML
    protected void onStartGameClick() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("game-view.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) usernameLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 500, 600));
            stage.setTitle("Wordle - Game");

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not open game screen.", e);
        }
    }

    public void setUsername(String username) {
        usernameLabel.setText("Player: " + username);
    }
}
