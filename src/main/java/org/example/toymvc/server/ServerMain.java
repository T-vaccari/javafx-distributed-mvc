package org.example.toymvc.server;

import org.example.toymvc.server.controller.Controller;
import org.example.toymvc.server.model.Model;
import org.example.toymvc.server.virtualview.VirtualView;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

//Bootstrap class for the server in which we accept only the first connection and then we setup the socket in the
//virtual view
public class ServerMain {
    private static final int PORT = 1234;

    public static void main(String[] args) {
        new ServerMain().start();
    }

    //Here i need to accept the first connection and to create the input output flow, and to assign the input
    //flow to the virtual view
    //Then i need to instatiate the model and give a copy of the model to the controller
    public void start() {
        Model model = new Model();
        Controller controller = new Controller(model);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server listening on port " + PORT);

            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected: " + clientSocket.getInetAddress());


            VirtualView virtualView = new VirtualView(clientSocket, controller);
            virtualView.start();
        } catch (IOException e) {
            throw new RuntimeException("Error while running the server", e);
        }
    }
}
