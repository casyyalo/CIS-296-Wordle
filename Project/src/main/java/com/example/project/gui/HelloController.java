
package com.example.project.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class HelloController {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField serverField;

    @FXML
    private Label statusLabel;

    @FXML
    protected void onConnectButtonClick() {

        String username = usernameField.getText();
        String serverAddress = serverField.getText();

        if (username.isEmpty()) {
            statusLabel.setText("Please enter a username.");
        } else if (serverAddress.isEmpty()) {
            statusLabel.setText("Please enter a server address.");
        } else {
            statusLabel.setText("Menu ready! Networking will be added next.");
        }
    }
}
