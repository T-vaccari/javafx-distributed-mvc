package org.example.toymvc.server.model;


import org.example.toymvc.server.listeners.ModelListener;
//This is the model, it's just a stupid exampl
// I have all the verbs used in claude code and I want to show them and change them in the gui as requested
public class Model {
    private verbs current_verb;
    private ModelListener modelListener;

    public void setModelListener(ModelListener modelListener) {
        this.modelListener = modelListener;
    }

    public Model() {
        current_verb = verbs.values()[0];
    }

    public void next() {
        verbs[] allVerbs = verbs.values();
        int currentIndex = current_verb.ordinal();
        int nextIndex = (currentIndex + 1) % allVerbs.length;
        current_verb = allVerbs[nextIndex];
        this.modelListener.modelUpdated(); //Conceptually here I could have a list fo listener
    }

    public verbs getCurrentVerb() {
        return current_verb;
    }
}
