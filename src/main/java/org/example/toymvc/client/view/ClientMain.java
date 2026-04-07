package org.example.toymvc.client.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.toymvc.client.controller.ControllerGui;
import org.example.toymvc.client.virtualserver.GuiCallBack;
import org.example.toymvc.client.virtualserver.VirtualServer;

import java.io.IOException;
//This code is runned by the main thread , here we start the JavaFx thread and then it terminates
//All the modification needed on the gui MUST be made thorugh the thread handling the gui, otherwise it'll crash


public class ClientMain extends Application {
    private final VirtualServer virtualServer = new VirtualServer();

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                ClientMain.class.getResource("/org/example/toymvc/client/view/gui.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load(), 600, 300);
        ControllerGui controller = fxmlLoader.getController();
        controller.setVirtualServer(virtualServer);
        GuiCallBack guiCallBack = controller::safeUpdateVerb;
        virtualServer.setGuiCallBack(guiCallBack);
        stage.setTitle("Graphical Interface");
        stage.setScene(scene);
        stage.show();
        virtualServer.start();
    }
}
