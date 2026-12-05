package exceptions;

public class PadUnsafeOrOverweightException extends Exception {

    // Default constructor with premade domain safety message
    public PadUnsafeOrOverweightException() {
        super("Landing pad is unsafe, occupied, or structurally exceeded.");
    }

    // Parameterized constructor for specific failure details
    public PadUnsafeOrOverweightException(String message) {
        super(message);
    }
}