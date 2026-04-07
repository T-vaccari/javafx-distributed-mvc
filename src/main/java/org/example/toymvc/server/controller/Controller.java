package org.example.toymvc.server.controller;

import org.example.toymvc.server.listeners.ModelListener;
import org.example.toymvc.server.model.Model;

//This is the controller, as prescribed by the MVC pattern the vv does not call directly the model but instead it passes before
//through the controller that makes the call on the model.
public class Controller {
    private final Model model;

    public Controller(Model model) {
        this.model = model;
    }

    public String handleCommand(String command) {
        if ("NEXT".equals(command)) {
            model.next();
        }

        return model.getCurrentVerb().name();
    }
    public void setModelListener(ModelListener modelListener){
        this.model.setModelListener(modelListener);
    }

    public String currentVerb() {
        return this.model.getCurrentVerb().toString();
    }
}
