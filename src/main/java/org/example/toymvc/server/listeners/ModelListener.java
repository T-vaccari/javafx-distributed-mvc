package org.example.toymvc.server.listeners;

//This should implement the observer pattern on the model, so when something changes on the model
//I can call a common interface to handle the update on the view
public class ModelListener {
    CallBack callBack;
    public ModelListener(CallBack callBack) {
        this.callBack = callBack; //This is how the listener should handle the request
    }

    public void modelUpdated(){
        this.callBack.handleUpdate();
    }
}
