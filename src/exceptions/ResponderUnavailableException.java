package exceptions;

public class ResponderUnavailableException extends Exception {

    // Default constructor with premade crew readiness message
    public ResponderUnavailableException() {
        super("Responder is currently unavailable, off-duty, or over shift limit.");
    }

    // Parameterized constructor for specific failure details
    public ResponderUnavailableException(String message) {
        super(message);
    }
}