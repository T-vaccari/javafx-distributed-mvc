package org.example.toymvc.client.virtualserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class VirtualServer {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 1234;

    private PrintWriter out;
    private BufferedReader in;
    private GuiCallBack guiCallBack;
    private Thread clientThread;

    public void start() {
        try {
            Socket socket = new Socket(HOST, PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            //Now i need a thread running to receive the input from the server , given that it's blocking i need
            //another thread
            ClientHandler clientHandler = new ClientHandler(in, guiCallBack);
            clientThread = new Thread(clientHandler, "client-handler");
            clientThread.start();

        } catch (IOException e) {
            throw new RuntimeException("Could not connect to server " + HOST + ":" + PORT, e);
        }
    }
    //The controller use the virtual server to send command update to the model
    public void sendCommand(String command) {
        if (out == null) {
            throw new IllegalStateException("Connection not started yet");
        }
        out.println(command);
    }

    public void setGuiCallBack(GuiCallBack guiCallBack) {
        this.guiCallBack = guiCallBack;
    }
}
