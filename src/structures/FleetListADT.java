package structures;

import model.EmergencyHelicopter;

public interface FleetListADT {
    public boolean isEmpty();
    public int getSize();
    public void add(EmergencyHelicopter helicopter);
    public EmergencyHelicopter searchByTailNumber(String tailNumber);
    public EmergencyHelicopter removeByTailNumber(String tailNumber);
    public void printAllHelicopters();
}