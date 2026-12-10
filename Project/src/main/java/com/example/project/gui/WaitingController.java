package com.example.project.gui;

import com.example.project.client.ServerConnection;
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

    private ServerConnection connection;

    // Called by HelloController right after connecting, sets up the message listener FIRST, then starts reading, then sends JOIN, so no server reply can be missed.
    public void setConnection(ServerConnection connection, String username) {
        this.connection = connection;
        connection.setMessageListener(this::handleServerMessage);
        connection.startListening();
        connection.send("JOIN|" + username);
        statusLabel.setText("Joining...");
    }

    private void handleServerMessage(String message) {
        String[] parts = message.split("\\|", 2);
        String command = parts[0];
        String data = parts.length > 1 ? parts[1] : "";

        switch (command) {
            case "WAITING":
                statusLabel.setText(data);
                break;
            case "START":
                // TODO: open the game screen once it exists, passing the connection along
                statusLabel.setText("Match starting!");
                break;
            case "DISCONNECT":
                statusLabel.setText(data + " left the match.");
                break;
            case "ERROR":
                statusLabel.setText("Error: " + data);
                break;
            case ServerConnection.CONNECTION_LOST:
                statusLabel.setText("Lost connection to the server.");
                break;
            default:
                LOGGER.warning("Unknown message from server: " + message);
        }
    }

    @FXML
    protected void onBackButtonClick() {
        if (connection != null) {
            connection.close();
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
            LOGGER.log(Level.SEVERE, "Could not return to the main menu.", e);
        }
    }

    public void setUsername(String username) {
        usernameLabel.setText("Player: " + username);
    }
}
