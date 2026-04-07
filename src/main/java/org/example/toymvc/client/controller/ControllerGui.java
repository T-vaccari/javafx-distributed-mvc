package org.example.toymvc.client.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.example.toymvc.client.virtualserver.VirtualServer;

public class ControllerGui {
    private VirtualServer virtualServer;

    public void setVirtualServer(VirtualServer virtualServer) {
        this.virtualServer = virtualServer;
    }

    @FXML
    private Label welcomeText;

    @FXML
    public void initialize() {
        welcomeText.setText("Waiting for server...");
    }

    @FXML
    public void onActionButton(ActionEvent actionEvent) {
        if (virtualServer != null) {
            virtualServer.sendCommand("NEXT");
        }
    }

    public void safeUpdateVerb(String verb) {
        //I need to perform the update using the thread that update the gui
        Platform.runLater(() -> updateVerb(verb));
    }

    public void updateVerb(String verb) {
        welcomeText.setText(verb);
    }
}
