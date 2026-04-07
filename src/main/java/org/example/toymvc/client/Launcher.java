package org.example.toymvc.client;

import javafx.application.Application;
import org.example.toymvc.client.view.ClientMain;

//BootStrap class to start the application
public class Launcher {
    public static void main(String[] args) {
        Application.launch(ClientMain.class, args);
    }
}
