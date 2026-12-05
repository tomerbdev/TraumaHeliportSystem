package structures;

import exceptions.ResponderUnavailableException;
import model.Responder;

public interface ResponderTreeADT {
    public boolean isEmpty();
    public void insert(Responder responder) throws ResponderUnavailableException;
    public Responder search(String responderId);
    public void printInOrder();
}