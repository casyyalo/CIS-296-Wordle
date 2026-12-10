package com.example.project.gui;

import com.example.project.client.ServerConnection;
import javafx.application.Platform;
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

public class HelloController {

    private static final Logger LOGGER =
            Logger.getLogger(HelloController.class.getName());

    @FXML
    private TextField usernameField;

    @FXML
    private TextField serverField;

    @FXML
    private Label statusLabel;

    private boolean connecting = false;

    @FXML
    protected void onConnectButtonClick() {

        String username = usernameField.getText().trim();
        String serverAddress = serverField.getText().trim();

        if (connecting) {
            return; // already trying, ignore extra clicks
        }

        if (username.isEmpty()) {
            statusLabel.setText("Please enter a username.");
        } else if (username.contains("|")) {
            statusLabel.setText("Username can't contain '|'.");
        } else if (serverAddress.isEmpty()) {
            statusLabel.setText("Please enter a server address.");
        } else {
            connectToServer(username, serverAddress);
        }
    }

    // Connecting can take a few seconds, so it runs on a background thread.
    // Otherwise the window would freeze until the server answered.
    private void connectToServer(String username, String serverAddress) {
        String host = serverAddress;
        int port = ServerConnection.DEFAULT_PORT;

        // Allow "192.168.1.5:12900" as well as just "192.168.1.5"
        int colon = serverAddress.lastIndexOf(':');
        if (colon > 0) {
            host = serverAddress.substring(0, colon);
            try {
                port = Integer.parseInt(serverAddress.substring(colon + 1));
            } catch (NumberFormatException e) {
                statusLabel.setText("Port must be a number, like localhost:12900.");
                return;
            }
        }

        connecting = true;
        statusLabel.setText("Connecting to " + host + ":" + port + "...");

        String finalHost = host;
        int finalPort = port;
        Thread connectThread = new Thread(() -> {
            ServerConnection connection = new ServerConnection();
            try {
                connection.connect(finalHost, finalPort);
                // Back to the FX thread to change screens
                Platform.runLater(() -> openWaitingScreen(connection, username));
            } catch (IOException e) {
                connection.close();
                Platform.runLater(() -> {
                    connecting = false;
                    statusLabel.setText("Could not connect to " + finalHost + ":" + finalPort
                            + ". Is the server running?");
                });
            }
        }, "connect-thread");
        connectThread.setDaemon(true);
        connectThread.start();
    }

    private void openWaitingScreen(ServerConnection connection, String username) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("waiting-view.fxml")
            );

            Parent root = loader.load();

            WaitingController waitingController = loader.getController();
            waitingController.setUsername(username);
            waitingController.setConnection(connection, username);

            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 420, 500));
            stage.setTitle("Wordle - Waiting for Player");

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not open waiting screen.", e);
            connection.close();
            connecting = false;
            statusLabel.setText("Could not open waiting screen.");
        }
    }
}
