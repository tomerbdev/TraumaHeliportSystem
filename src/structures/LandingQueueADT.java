package structures;

import model.EmergencyHelicopter;

public interface LandingQueueADT {
    public boolean isEmpty();
    public int getSize();
    public void enqueue(EmergencyHelicopter helicopter);
    public EmergencyHelicopter dequeue();
    public EmergencyHelicopter peek();
    public boolean containsTailNumber(String tailNumber);
    public void printQueue();
}