module org.example.toymvc {
    requires javafx.controls;
    requires javafx.fxml;



    exports org.example.toymvc.client;
    opens org.example.toymvc.client to javafx.fxml;
    exports org.example.toymvc.client.controller;
    opens org.example.toymvc.client.controller to javafx.fxml;
    exports org.example.toymvc.client.virtualserver;
    opens org.example.toymvc.client.virtualserver to javafx.fxml;
    exports org.example.toymvc.client.view;
    opens org.example.toymvc.client.view to javafx.fxml;
}