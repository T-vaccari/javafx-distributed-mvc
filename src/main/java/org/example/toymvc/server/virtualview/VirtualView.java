package org.example.toymvc.server.virtualview;

import org.example.toymvc.server.controller.Controller;
import org.example.toymvc.server.listeners.CallBack;
import org.example.toymvc.server.listeners.ModelListener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

//This is the virtual view associated within a view
public class VirtualView {
    private final Socket socket;
    private final Controller controller;
    private final BufferedReader in;
    private final PrintWriter out;
    private ModelListener modelListener;

    public VirtualView(Socket socket, Controller controller) throws IOException {
        this.socket = socket;
        this.controller = controller;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.modelListener = null;
    }


    public void start() throws IOException {
        String command;
        //How to handle the update from the model
        CallBack callBack = new CallBack() {
            @Override
            public void handleUpdate() {
                out.println(controller.currentVerb());
            }
        };
        this.modelListener = new ModelListener(callBack) ;
        this.controller.setModelListener((ModelListener) modelListener);

        while ((command = in.readLine()) != null) {
            System.out.println("Received command: " + command);
            //The controller knows how to handle the command
            controller.handleCommand(command);
            //System.out.println(response); For debugging I can plot in the cmd line
        }
    }
}
