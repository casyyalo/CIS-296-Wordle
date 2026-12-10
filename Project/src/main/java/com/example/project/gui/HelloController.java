
package com.example.project.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.example.project.client.WordleClient;

public class HelloController {

    private static final Logger LOGGER =
            Logger.getLogger(HelloController.class.getName());

    @FXML
    private TextField usernameField;

    @FXML
    private TextField serverField;

    @FXML
    private Label statusLabel;


    @FXML
    protected void onConnectButtonClick() {
        String username = usernameField.getText().trim();
        String serverAddress = serverField.getText().trim();

        if (username.isEmpty()) {
            statusLabel.setText("Please enter a username.");
            return;
        }

        if (serverAddress.isEmpty()) {
            statusLabel.setText("Please enter a server address.");
            return;
        }

        WordleClient client = new WordleClient();

        try {
            // Connect to the server and register the player
            client.connect(serverAddress, username);

            // Load the waiting screen
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("waiting-view.fxml")
            );

            Parent root = loader.load();

            WaitingController waitingController = loader.getController();
            waitingController.setUsername(username);
            waitingController.setClient(client);

            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 420, 500));
            stage.setTitle("Wordle - Waiting for Player");

        } catch (IOException e) {
            client.close();
            LOGGER.log(Level.SEVERE, "Could not connect to server.", e);
            statusLabel.setText("Could not connect to server. Check the address.");
        }
    }

}
