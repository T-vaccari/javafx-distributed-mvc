package org.example.toymvc.client.virtualserver;

import java.io.BufferedReader;
import java.io.IOException;

public class ClientHandler implements Runnable {
    private final BufferedReader in;
    private final GuiCallBack guiCallBack;

    public ClientHandler(BufferedReader in, GuiCallBack guiCallBack) {
        this.in = in;
        this.guiCallBack = guiCallBack;
    }

    @Override
    public void run() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                if (guiCallBack != null) {
                    guiCallBack.process(message);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error while reading messages from server", e);
        }
    }
}
