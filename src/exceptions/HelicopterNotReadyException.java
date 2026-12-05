package exceptions;

public class HelicopterNotReadyException extends Exception {

    // Default constructor with premade aircraft readiness message
    public HelicopterNotReadyException() {
        super("Helicopter failed pre-flight readiness requirements.");
    }

    // Parameterized constructor for specific failure details
    public HelicopterNotReadyException(String message) {
        super(message);
    }
}